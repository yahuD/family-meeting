package com.familymeeting.service;

import com.familymeeting.web.domain.FmAssessmentResult;
import com.familymeeting.web.mapper.FmAssessmentResultMapper;
import com.familymeeting.web.model.AssessmentSubmitRequest;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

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

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private FmAssessmentResultMapper assessmentResultMapper;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private ServerEventRecorder serverEventRecorder;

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

    }
