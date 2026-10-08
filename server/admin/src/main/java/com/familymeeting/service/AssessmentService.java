package com.familymeeting.service;

import com.familymeeting.common.constant.CacheConstants;
import com.familymeeting.common.core.redis.RedisCache;
import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.FmAssessmentResult;
import com.familymeeting.web.mapper.FmAssessmentResultMapper;
import com.familymeeting.web.model.AssessmentSubmitRequest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 用户自助测评服务（育儿风格探索）
 *
 * 职责：
 * 1. 校验并聚合计分（选项→风格映射由前端题库携带，后端只做聚合判型）
 * 2. 测评结果落库（每次提交一行，保留历史）
 * 3. 构造 parentingStyle 画像片段，同步深合并写入 AI 用户画像
 *
 * @author familymeeting
 */
@Service
@Transactional
public class AssessmentService {

    public static final String TYPE_PARENTING_STYLE = "parenting_style";

    private static final Set<String> STYLE_CODES = Set.of(
            "authoritative", "authoritarian", "permissive", "uninvolved");

    /** 并列裁决优先级：向温暖正向解读倾斜 */
    private static final List<String> TIE_BREAK_ORDER = List.of(
            "authoritative", "permissive", "authoritarian", "uninvolved");

    private static final Map<String, String> STYLE_LABELS = Map.of(
            "authoritative", "温暖引路型",
            "authoritarian", "规则掌舵型",
            "permissive", "自由暖阳型",
            "uninvolved", "从容放手型",
            "mixed", "灵活切换型");

    private static final Map<String, String> BASE_TRAITS = Map.of(
            "authoritative", "规则与共情并行",
            "authoritarian", "重视规则与执行",
            "permissive", "重视情感联结与自由",
            "uninvolved", "给孩子较大自主空间",
            "mixed", "根据场景灵活调整方式");

    /** 信号题特质映射：questionId → (style → 特质短语)，忽视型不产出负面短语 */
    private static final Map<Integer, Map<String, String>> SIGNAL_TRAITS = Map.of(
            5, Map.of(
                    "authoritative", "屏幕时间管理温和而坚定",
                    "authoritarian", "屏幕时间管理偏严格",
                    "permissive", "屏幕时间管理较宽松"),
            6, Map.of(
                    "authoritative", "重视学习方法与沟通",
                    "authoritarian", "对学业要求较高",
                    "permissive", "学业上以鼓励为主"),
            12, Map.of(
                    "authoritative", "支持渐进式放手",
                    "authoritarian", "安全边界优先",
                    "permissive", "鼓励孩子大胆尝试",
                    "uninvolved", "鼓励孩子大胆尝试"));

    /** 均衡特判阈值：最高分 ≤ 此值且前两名并列时判为灵活切换型 */
    private static final int BALANCED_MAX_SCORE = 4;

    /** 副型判定：第二名与第一名差距 ≤ 此值时写入副型 */
    private static final int SECONDARY_MAX_GAP = 1;

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Logger log = LoggerFactory.getLogger(AssessmentService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private FmAssessmentResultMapper assessmentResultMapper;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private ServerEventRecorder serverEventRecorder;

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysConfigService sysConfigService;

    /**
     * 提交测评：计分判型 → 落库 → 画像合并 → 返回结果
     */
    public Map<String, Object> submit(Long userId, AssessmentSubmitRequest request) {
        List<AssessmentSubmitRequest.AnswerItem> answers = request.getAnswers();
        if (answers.size() < 8 || answers.size() > 20) {
            throw new RuntimeException("答案数量异常，请重新完成测评");
        }
        for (AssessmentSubmitRequest.AnswerItem item : answers) {
            if (!STYLE_CODES.contains(item.getStyle())) {
                throw new RuntimeException("包含无效的风格选项，请更新后重试");
            }
        }

        Map<String, Integer> scores = new LinkedHashMap<>();
        for (String code : TIE_BREAK_ORDER) {
            scores.put(code, 0);
        }
        for (AssessmentSubmitRequest.AnswerItem item : answers) {
            scores.merge(item.getStyle(), 1, Integer::sum);
        }

        // 北极星埋点兜底：落库前判复测（此后每次提交都算新事件），props 口径与前端一致
        boolean isRetest = getLatest(userId, TYPE_PARENTING_STYLE) != null;

        String[] styles = judgeStyles(scores);
        String primary = styles[0];
        String secondary = styles[1];

        FmAssessmentResult result = new FmAssessmentResult();
        result.setUserId(userId);
        result.setAssessmentType(TYPE_PARENTING_STYLE);
        result.setAssessmentVersion(request.getAssessmentVersion());
        result.setAnswersJson(objectMapper.writeValueAsString(answers));
        result.setScoresJson(objectMapper.writeValueAsString(scores));
        result.setPrimaryStyle(primary);
        result.setSecondaryStyle(secondary.isEmpty() ? null : secondary);
        assessmentResultMapper.insert(result);

        List<String> traits = buildTraits(primary, answers);
        String fragmentJson = buildProfileFragment(primary, secondary, scores, traits,
                request.getAssessmentVersion());
        userProfileService.mergeExternalProfile(userId, fragmentJson);

        // assessment_complete 服务端落库（前端 result 页上报已移除，避免重复计数）
        serverEventRecorder.record(userId, "assessment_complete",
                Map.of("primary_style", primary, "is_retest", isRetest));

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", result.getId());
        resp.put("assessmentType", TYPE_PARENTING_STYLE);
        resp.put("assessmentVersion", request.getAssessmentVersion());
        resp.put("primaryStyle", primary);
        resp.put("primaryLabel", STYLE_LABELS.get(primary));
        resp.put("secondaryStyle", secondary);
        resp.put("secondaryLabel", secondary.isEmpty() ? "" : STYLE_LABELS.get(secondary));
        resp.put("scores", scores);
        resp.put("completedAt", LocalDateTime.now().format(DATETIME_FORMAT));
        return resp;
    }

    /**
     * 查询用户最新测评结果，未测过返回 null
     */
    public Map<String, Object> getLatest(Long userId, String type) {
        FmAssessmentResult row = assessmentResultMapper.findLatestByUserAndType(userId, type);
        if (row == null) return null;

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("id", row.getId());
        resp.put("assessmentType", row.getAssessmentType());
        resp.put("assessmentVersion", row.getAssessmentVersion());
        resp.put("primaryStyle", row.getPrimaryStyle());
        resp.put("primaryLabel", STYLE_LABELS.getOrDefault(row.getPrimaryStyle(), row.getPrimaryStyle()));
        String secondary = row.getSecondaryStyle() == null ? "" : row.getSecondaryStyle();
        resp.put("secondaryStyle", secondary);
        resp.put("secondaryLabel", secondary.isEmpty() ? ""
                : STYLE_LABELS.getOrDefault(secondary, secondary));
        resp.put("scores", parseScores(row.getScoresJson()));
        resp.put("completedAt", row.getCreatedAt() == null ? ""
                : row.getCreatedAt().format(DATETIME_FORMAT));
        return resp;
    }

    /**
     * 管理端：用户最新结果 + 累计测评次数
     */
    public Map<String, Object> getLatestForAdmin(Long userId) {
        Map<String, Object> latest = getLatest(userId, TYPE_PARENTING_STYLE);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("latest", latest);
        resp.put("totalCount", assessmentResultMapper.countByUserAndType(userId, TYPE_PARENTING_STYLE));
        return resp;
    }

    /**
     * 管理端：批量查询多用户最新主导风格（用户列表页风格列）
     */
    public List<Map<String, Object>> getStylesByUserIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> rows =
                assessmentResultMapper.findLatestStylesByUserIds(userIds, TYPE_PARENTING_STYLE);
        for (Map<String, Object> row : rows) {
            Object style = row.get("primary_style");
            row.put("primary_label", style == null ? ""
                    : STYLE_LABELS.getOrDefault(style.toString(), style.toString()));
        }
        return rows;
    }

    /**
     * 管理端：测评总览列表（每用户最新一条，含用户信息，支持风格/来源筛选）
     */
    public Map<String, Object> listAllForAdmin(String style, String appSource, int page, int pageSize) {
        int offset = Math.max(0, (page - 1) * pageSize);
        List<Map<String, Object>> rows =
                assessmentResultMapper.findLatestForAdmin(TYPE_PARENTING_STYLE, style, appSource, offset, pageSize);
        for (Map<String, Object> row : rows) {
            Object primary = row.get("primary_style");
            row.put("primary_label", primary == null ? ""
                    : STYLE_LABELS.getOrDefault(primary.toString(), primary.toString()));
            Object secondary = row.get("secondary_style");
            if (secondary != null && !secondary.toString().isEmpty()) {
                row.put("secondary_label",
                        STYLE_LABELS.getOrDefault(secondary.toString(), secondary.toString()));
            }
            // Parse scores_json
            String scoresJson = (String) row.get("scores_json");
            if (scoresJson != null) {
                row.put("scores", parseScores(scoresJson));
            }
        }
        long total = assessmentResultMapper.countLatestForAdmin(TYPE_PARENTING_STYLE, style, appSource);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("total", total);
        return result;
    }

    /**
     * 管理端：风格分布统计
     */
    public Map<String, Object> getAdminStats() {
        List<Map<String, Object>> distribution =
                assessmentResultMapper.countByStyle(TYPE_PARENTING_STYLE);
        int totalUsers = assessmentResultMapper.countDistinctUsers(TYPE_PARENTING_STYLE);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", totalUsers);
        // Build style distribution with labels
        Map<String, Object> styleMap = new LinkedHashMap<>();
        for (Map<String, Object> row : distribution) {
            Object style = row.get("style");
            String code = style == null ? "unknown" : style.toString();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("code", code);
            item.put("label", STYLE_LABELS.getOrDefault(code, code));
            item.put("count", row.get("cnt"));
            styleMap.put(code, item);
        }
        stats.put("distribution", styleMap);
        return stats;
    }

    // ── Private helpers ──

    /**
     * 判型：返回 [primary, secondary]，无副型时 secondary 为空串
     */
    private String[] judgeStyles(Map<String, Integer> scores) {
        int max = scores.values().stream().max(Integer::compareTo).orElse(0);
        List<String> topStyles = new ArrayList<>();
        for (String code : TIE_BREAK_ORDER) {
            if (scores.get(code) == max) topStyles.add(code);
        }

        // 均衡特判：最高分不突出且前两名并列 → 灵活切换型
        if (max <= BALANCED_MAX_SCORE && topStyles.size() >= 2) {
            return new String[]{"mixed", topStyles.get(0)};
        }

        String primary = topStyles.get(0);
        String secondary = "";
        int secondScore = -1;
        for (String code : TIE_BREAK_ORDER) {
            if (code.equals(primary)) continue;
            if (scores.get(code) > secondScore) {
                secondScore = scores.get(code);
                secondary = code;
            }
        }
        if (secondScore <= 0 || max - secondScore > SECONDARY_MAX_GAP) {
            secondary = "";
        }
        return new String[]{primary, secondary};
    }

    private List<String> buildTraits(String primary, List<AssessmentSubmitRequest.AnswerItem> answers) {
        Set<String> traits = new LinkedHashSet<>();
        traits.add(BASE_TRAITS.get(primary));
        for (AssessmentSubmitRequest.AnswerItem item : answers) {
            Map<String, String> mapping = SIGNAL_TRAITS.get(item.getQuestionId());
            if (mapping == null) continue;
            String trait = mapping.get(item.getStyle());
            if (trait != null) traits.add(trait);
        }
        return new ArrayList<>(traits);
    }

    /**
     * 构造 parentingStyle 画像片段。
     * 注意：deepMerge 对缺失键保留旧值，因此所有键必须显式赋值（无副型用空串覆盖）。
     */
    private String buildProfileFragment(String primary, String secondary,
                                        Map<String, Integer> scores, List<String> traits, int version) {
        ObjectNode style = objectMapper.createObjectNode();
        style.put("primary", primary);
        style.put("primaryLabel", STYLE_LABELS.get(primary));
        style.put("secondary", secondary);
        style.put("secondaryLabel", secondary.isEmpty() ? "" : STYLE_LABELS.get(secondary));

        ObjectNode scoresNode = objectMapper.createObjectNode();
        scores.forEach(scoresNode::put);
        style.set("scores", scoresNode);

        ArrayNode traitsNode = objectMapper.createArrayNode();
        traits.forEach(traitsNode::add);
        style.set("traits", traitsNode);

        style.put("assessedAt", LocalDate.now().toString());
        style.put("source", "self_assessment_v" + version);

        ObjectNode fragment = objectMapper.createObjectNode();
        fragment.set("parentingStyle", style);
        return objectMapper.writeValueAsString(fragment);
    }

    private Map<String, Object> parseScores(String scoresJson) {
        try {
            return objectMapper.convertValue(objectMapper.readTree(scoresJson), Map.class);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    // ── 风格预言家 ──

    /**
     * 基于用户四型得分 + 孩子年龄，AI 预测未来育儿挑战。
     * 调用 AI 生成，失败时使用模板回退。
     */
    public Map<String, Object> getStyleOracle(Long userId, Integer childAge, String childName, String childGender) {
        // 获取用户评估结果
        FmAssessmentResult latest = assessmentResultMapper.findLatestByUserAndType(userId, TYPE_PARENTING_STYLE);
        if (latest == null) {
            throw new RuntimeException("请先完成育儿风格探索");
        }

        Map<String, Object> scores = parseScores(latest.getScoresJson());
        String primaryStyle = (String) scores.getOrDefault("primary", "mixed");
        String primaryLabel = STYLE_LABELS.getOrDefault(primaryStyle, "灵活切换型");

        int effectiveAge = childAge != null ? childAge : 5;
        String nextStage = effectiveAge < 6 ? "小学预备期" : (effectiveAge < 9 ? "小学中高年级" : "青春期前期");

        // 缓存 key：风格 + 年龄，风格变化或孩子年龄不同都会走不同缓存
        String cacheKey = CacheConstants.STYLE_ORACLE_KEY + userId + ":" + primaryStyle + ":" + effectiveAge;

        // 1. 命中缓存直接返回
        Map<String, Object> cached = readOracleCache(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. 调用 AI 生成
        Map<String, Object> aiResult = callAiForOracle(primaryLabel, childName, childGender, effectiveAge, nextStage);
        if (aiResult != null) {
            writeOracleCache(cacheKey, aiResult);
            return aiResult;
        }

        // 3. 模板回退（不缓存）
        return buildOracleFallback(primaryStyle, effectiveAge, nextStage);
    }

    /**
     * 调用 AI 生成风格预言，失败返回 null
     */
    private Map<String, Object> callAiForOracle(String primaryLabel, String childName, String childGender,
                                                int effectiveAge, String nextStage) {
        String childDesc = buildChildDesc(childName, childGender);
        String systemPrompt = "你是一位儿童发展心理学家。根据用户的育儿风格评估结果和孩子所处的发展阶段，预测这个孩子在下一个发展阶段可能遇到的优势和挑战。\n\n" +
                "孩子的年龄阶段是预测的核心变量：小学预备期、小学中高年级、青春期前期的发展任务和挑战截然不同，请务必针对该阶段给出明显不同、具体可感的建议，避免泛泛而谈。\n\n" +
                "输出一个严格的 JSON 对象：\n" +
                "{\n" +
                "  \"context\": \"孩子当前年龄描述\",\n" +
                "  \"advantage\": \"用户风格在下个阶段的优势（120字内）\",\n" +
                "  \"challenge\": \"用户风格在下个阶段可能遇到的新挑战（120字内）\",\n" +
                "  \"preparation\": \"现在可以开始准备的具体行动（100字内）\"\n" +
                "}\n\n" +
                "语气温暖、非评判。先说优势再讲挑战。";

        String userMessage = String.format(
                "用户育儿风格：%s。孩子信息：%s，%d 岁。下个发展阶段：%s。",
                primaryLabel, childDesc, effectiveAge, nextStage);

        try {
            Map<String, Object> requestBody = new LinkedHashMap<>();
            requestBody.put("model", getEffectiveModel());
            requestBody.put("stream", false);
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", userMessage));
            requestBody.put("messages", messages);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(getEffectiveApiUrl()))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + getEffectiveApiKey())
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(java.time.Duration.ofSeconds(60))
                    .build();
            java.net.http.HttpResponse<String> httpResponse = java.net.http.HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(10))
                    .build()
                    .send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofString());

            JsonNode root = objectMapper.readTree(httpResponse.body());
            JsonNode choices = root.get("choices");
            String aiResponse = choices != null && choices.size() > 0
                    ? choices.get(0).get("message").get("content").asText()
                    : null;
            if (aiResponse == null) {
                return null;
            }

            int jsonStart = aiResponse.indexOf('{');
            int jsonEnd = aiResponse.lastIndexOf('}');
            if (jsonStart < 0 || jsonEnd <= jsonStart) {
                return null;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(
                    aiResponse.substring(jsonStart, jsonEnd + 1), Map.class);
            parsed.putIfAbsent("context", effectiveAge + " 岁，即将进入" + nextStage);
            return parsed;
        } catch (Exception e) {
            log.warn("风格预言家 AI 调用失败，使用模板回退", e);
            return null;
        }
    }

    private String getEffectiveModel() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.model");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取AI模型配置失败", e); }
        return aiConfig.getModel();
    }

    private String getEffectiveApiKey() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.apiKey");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API Key配置失败", e); }
        return aiConfig.getApiKey();
    }

    private String getEffectiveApiUrl() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.apiUrl");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API URL配置失败", e); }
        return aiConfig.getApiUrl();
    }

    private String buildChildDesc(String childName, String childGender) {
        String genderLabel = "girl".equals(childGender) ? "女孩" : ("boy".equals(childGender) ? "男孩" : null);
        String name = (childName != null && !childName.isEmpty()) ? childName : "孩子";
        return genderLabel != null ? name + "（" + genderLabel + "）" : name;
    }

    private Map<String, Object> readOracleCache(String cacheKey) {
        try {
            String json = redisCache.getCacheObject(cacheKey);
            if (json != null && !json.isEmpty()) {
                return objectMapper.readValue(json, Map.class);
            }
        } catch (Exception e) {
            log.warn("风格预言缓存读取失败: key={}", cacheKey, e);
        }
        return null;
    }

    private void writeOracleCache(String cacheKey, Map<String, Object> result) {
        try {
            redisCache.setCacheObject(cacheKey, objectMapper.writeValueAsString(result), 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("风格预言缓存写入失败: key={}", cacheKey, e);
        }
    }

    private Map<String, Object> buildOracleFallback(String primaryStyle, int effectiveAge, String nextStage) {
        Map<String, Object> fallback = new LinkedHashMap<>();
        fallback.put("context", effectiveAge + " 岁，即将进入" + nextStage);
        Map<String, String> advantages = new LinkedHashMap<>();
        advantages.put("authoritative", "你「温和而坚定」的沟通方式恰好是孩子新阶段最需要的——既给安全感又给方向感。");
        advantages.put("authoritarian", "你对规则的清晰坚持，在「建立习惯」的关键期是孩子的定心丸。");
        advantages.put("permissive", "你给予孩子的安全感与自由，让TA在新阶段更敢尝试、更愿表达。");
        advantages.put("uninvolved", "你给孩子的自主空间在「培养独立」的新阶段会成为TA的天然优势。");
        advantages.put("mixed", "你灵活切换的能力在新阶段的复杂场景中能帮孩子平稳过渡。");
        fallback.put("advantage", advantages.getOrDefault(primaryStyle,
                "你的育儿风格在孩子的下个阶段会有独特的优势。"));
        fallback.put("challenge", "新阶段的挑战往往来自「节奏变化」——孩子需要适应更多规则和期待，你也需要调整自己的节奏来配合TA。");
        fallback.put("preparation", "现在就可以开始：在日常小事中练习「给出清晰但温暖的边界」，比如约定好10分钟画画时间，闹钟响了就收玩具。这些小事会自然迁移到未来的作业和习惯养成中。");
        return fallback;
    }
}
