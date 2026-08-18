package com.familymeeting.service;

import com.familymeeting.common.constant.CacheConstants;
import com.familymeeting.common.core.redis.RedisCache;
import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.FmAssessmentResult;
import com.familymeeting.web.domain.FmMatchRecord;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmAssessmentResultMapper;
import com.familymeeting.web.mapper.FmMatchRecordMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 双人匹配服务 — 父母型格
 *
 * 职责：
 * 1. 生成唯一邀请码
 * 2. 管理员接受邀请码完成匹配
 * 3. 生成匹配报告（基于双方育儿风格）
 *
 * @author familymeeting
 */
@Service
@Transactional
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);

    private static final String INVITE_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int INVITE_CODE_LENGTH = 6;
    private static final int MAX_GENERATE_ATTEMPTS = 10;

    private static final Map<String, String> STYLE_LABELS = Map.of(
            "authoritative", "温暖引路型",
            "authoritarian", "规则掌舵型",
            "permissive", "自由暖阳型",
            "uninvolved", "从容放手型",
            "mixed", "灵活切换型");

    /**
     * 双人剧场场景模板 — 按场景类别差异化文案。
     * 数组索引：0=伴侣倾向预测 / 1=差异分析 / 2=协作策略。
     * 场景 id 与前端 toolbox.vue 的 DUET_SCENES 一一对应。
     */
    private static final Map<String, String[]> DUET_SCENE_TEMPLATES = Map.of(
            "study", new String[]{
                    "先立规则——「定好时间，写不完就取消动画片」",
                    "在作业场景中，你们的差异可能集中在「边界 vs 情绪」的优先级上——一个倾向于先照顾孩子的感受再谈任务，一个倾向于先把规则立住再谈感受。孩子可能因此收到「做作业到底是谁的事」的矛盾信号。",
                    "试试「分工接力」：伴侣先给出清晰的时间边界（「8 点半前写完」），你接着补一句共情+支持（「卡在哪了？我帮你看看」）。孩子同时得到边界和支持，也更明白作业是自己的责任。"
            },
            "emotion", new String[]{
                    "当场冷处理——先带走孩子，事后再讲道理",
                    "面对孩子的情绪爆发，你们的核心差异可能在「先处理情绪还是先处理行为」——一个觉得先接住情绪孩子才能平静，一个觉得当场不惯着坏习惯才是负责。孩子可能会困惑：哭到底有没有用？",
                    "试试「先共情后定规」的接力：你（温暖方）先蹲下来接住情绪，等孩子安静下来后，伴侣（规则方）再平静地重申「哭闹得不到玩具，但我们可以聊聊别的办法」。同一立场，两种节奏。"
            },
            "rule", new String[]{
                    "严格按约定执行——超时就关，绝不退让",
                    "在规则执行上，你们的差异可能是「力度的分寸」——一个倾向温和提醒、再给机会，一个倾向当即立规矩、说到做到。如果处理不一致，孩子会试探底线，在爸妈面前表现完全不同。",
                    "试试「底线共识」：提前和伴侣约定规则执行的口径（比如超时怎么办），无论谁在场都按同一套执行。孩子看到的是「爸妈一条心」，规则才能真正立住。"
            },
            "habit", new String[]{
                    "用明确的起床时间表管住节奏",
                    "生活习惯的分歧往往藏在「效率 vs 尊重节奏」里——一个觉得磨蹭就是习惯问题该整治，一个觉得慢慢来也是孩子的节奏。两种声音交替，孩子反而不知道以谁为准。",
                    "试试「可视化流程」：一起画一张早晨流程图（起床→穿衣→刷牙→出门），每完成一步打勾。你负责温和提醒，伴侣负责按时间表推进，把「催」变成「玩」。"
            },
            "social", new String[]{
                    "教孩子学会捍卫自己的东西",
                    "面对孩子的人际冲突，你们的分歧可能是「教他争取 vs 教他包容」——一个觉得要让孩子学会表达和捍卫，一个觉得吃点亏不是坏事。孩子可能被两种标准拉扯，不知道怎么和小朋友相处。",
                    "试试「情景演练」：在家里用玩偶把冲突演一遍，一个人扮孩子，一个人扮同学。先练习表达（「这是我的，请还给我」），再聊聊什么时候包容、什么时候坚持。孩子会慢慢分清两者的边界。"
            },
            "independence", new String[]{
                    "给出建议并帮他做最终决定",
                    "自主独立的分歧通常是「放手尺度」——一个觉得孩子就该自己试错，一个觉得大人的判断更靠谱。如果来回拉扯，孩子会学会「先问爸妈，反正说了也不算」。",
                    "试试「划圈子」：和伴侣商定几个「安全自主区」（比如穿衣、挑书），在这些事上完全放手让孩子决定；超出圈子的（比如安全、健康）再共同把关。孩子有了自主空间，你们也有了统一原则。"
            });

    /** 双人剧场未知场景的默认回退模板。 */
    private static final String[] DEFAULT_DUET_TEMPLATE = new String[]{
            "直接而明确的处理方式",
            "你们的核心差异可能在于「节奏」——一个倾向于先理解再行动，一个倾向于先建立规则。在情绪激烈的场景中，这种差异可能让孩子的感受被「拉扯」在两个方向之间。",
            "试试「接力」模式：一方先用自己的方式回应（比如共情），另一方观察10秒再补充（比如给规则）。孩子同时得到两者的好处。"
    };

    private static final String MATCH_REPORT_SYSTEM_PROMPT =
            "你是一位家庭关系顾问，专门帮助不同教养风格的家长理解彼此、找到共同点。\n\n" +
            "现在有两个家长完成了育儿风格测评：\n" +
            "家长A的风格是：%s（%s）\n" +
            "家长B的风格是：%s（%s）\n\n" +
            "请生成一份匹配报告，包含以下内容（输出严格的JSON格式）：\n" +
            "{\n" +
            "  \"compatibility\": \"双方风格的兼容性分析（150字内）\",\n" +
            "  \"strengths\": [\"组合优势1\", \"组合优势2\", \"组合优势3\"],\n" +
            "  \"challenges\": [\"潜在挑战1\", \"潜在挑战2\"],\n" +
            "  \"tips\": [\"合作建议1\", \"合作建议2\", \"合作建议3\"],\n" +
            "  \"oneWord\": \"用一个词或短句概括这个组合\"\n" +
            "}\n\n" +
            "仅输出JSON，不要在JSON之前或之后添加任何其他文本。";

    /**
     * 双人剧场 AI prompt：基于双方真实风格 + 具体场景 + 用户真实选择生成伴侣预测与差异分析。
     * 占位符 @@VAL0@@~@@VAL9@@ 依次替换为：labelA / styleA / labelB / styleB /
     * 场景标题 / 场景描述 / 选项A / 选项B / 选项C / 用户A的真实选择文本
     * （编号替换避免 String.format 处理文本中的 % 字符）。
     */
    private static final String DUET_SCENE_SYSTEM_PROMPT =
            "你是一位家庭关系顾问，帮助一对教养风格不同的家长理解彼此在具体育儿场景中的差异。\n\n" +
            "用户A的风格：@@VAL0@@（@@VAL1@@）\n" +
            "用户B的风格：@@VAL2@@（@@VAL3@@）\n\n" +
            "当前场景：\n" +
            "标题：@@VAL4@@\n" +
            "描述：@@VAL5@@\n" +
            "可选回应方式：\n" +
            "A. @@VAL6@@\n" +
            "B. @@VAL7@@\n" +
            "C. @@VAL8@@\n\n" +
            "用户A在本场景实际选择了：@@VAL9@@\n\n" +
            "请基于双方风格特质和用户A的真实选择，输出严格JSON格式：\n" +
            "{\n" +
            "  \"partnerLikelyChoice\": \"用一句完整的自然语言描述用户B（伴侣）在这个场景下更可能采取的做法（例如「TA可能先和孩子约定规则，写不完就取消动画片」），40字内。禁止出现风格标签（如「规则掌舵型」）和选项编号（A/B/C），不要带「你的伴侣可能更倾向于」前缀。\",\n" +
            "  \"differenceAnalysis\": \"对比用户A的真实选择（@@VAL9@@）与伴侣可能的选择之间的差异，结合双方风格特质分析。用「你选择了…」「伴侣可能…」等句式，120字内。禁止出现风格标签和选项编号。\",\n" +
            "  \"collaborationStrategy\": \"针对这个场景给出一个具体的、可操作的协作方式，100字内。\"\n" +
            "}\n\n" +
            "仅输出JSON，不要在JSON之前或之后添加任何其他文本。";

    /** 双人剧场 AI 结果缓存 TTL：30 天。 */
    private static final int DUET_CACHE_TTL_DAYS = 30;

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SecureRandom random = new SecureRandom();

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private FmMatchRecordMapper matchRecordMapper;

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private FmAssessmentResultMapper assessmentResultMapper;

    /**
     * 生成 6 位唯一邀请码。
     * 如果用户已有未过期的 pending 记录，直接复用，避免垃圾数据。
     */
    public Map<String, Object> generateInviteCode(Long userId) {
        // 1. 检查是否已有未过期的 pending 记录
        FmMatchRecord existingPending = matchRecordMapper.findPendingSentByUserId(userId);
        if (existingPending != null) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("inviteCode", existingPending.getInviteCode());
            result.put("matchId", existingPending.getId());
            result.put("userStyle", existingPending.getUserAStyle());
            result.put("userStyleLabel", STYLE_LABELS.getOrDefault(
                    existingPending.getUserAStyle(), existingPending.getUserAStyle() != null ? existingPending.getUserAStyle() : ""));
            result.put("status", "pending");
            result.put("createdAt", existingPending.getCreatedAt() != null
                    ? existingPending.getCreatedAt().format(DATETIME_FORMAT) : "");
            result.put("reused", true); // 前端可用此标记提示"已为你复用已有邀请码"
            return result;
        }

        // 2. 无已有 pending，创建新记录
        String userStyle = getUserStyle(userId);

        FmMatchRecord record = new FmMatchRecord();
        record.setUserAId(userId);
        record.setUserAStyle(userStyle);
        record.setStatus("pending");

        // 生成唯一邀请码（最多重试10次）
        String inviteCode = null;
        for (int i = 0; i < MAX_GENERATE_ATTEMPTS; i++) {
            inviteCode = generateCode();
            FmMatchRecord existing = matchRecordMapper.findByInviteCode(inviteCode);
            if (existing == null) {
                break;
            }
            inviteCode = null;
        }
        if (inviteCode == null) {
            throw new RuntimeException("邀请码生成失败，请稍后重试");
        }

        record.setInviteCode(inviteCode);
        matchRecordMapper.insert(record);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("inviteCode", inviteCode);
        result.put("matchId", record.getId());
        result.put("userStyle", userStyle);
        result.put("userStyleLabel", STYLE_LABELS.getOrDefault(userStyle, userStyle));
        result.put("status", "pending");
        result.put("createdAt", LocalDateTime.now().format(DATETIME_FORMAT));
        result.put("reused", false);

        return result;
    }

    /**
     * 根据邀请码查询匹配信息。
     */
    public Map<String, Object> getMatchByCode(String inviteCode) {
        FmMatchRecord record = matchRecordMapper.findByInviteCode(inviteCode);
        if (record == null) {
            return null;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchId", record.getId());
        result.put("inviteCode", record.getInviteCode());
        result.put("userAStyle", record.getUserAStyle());
        result.put("userAStyleLabel", STYLE_LABELS.getOrDefault(
                record.getUserAStyle(), record.getUserAStyle() != null ? record.getUserAStyle() : "未测评"));
        result.put("userBStyle", record.getUserBStyle());
        result.put("userBStyleLabel", record.getUserBStyle() != null
                ? STYLE_LABELS.getOrDefault(record.getUserBStyle(), record.getUserBStyle())
                : null);
        result.put("status", record.getStatus());
        result.put("createdAt", record.getCreatedAt() != null
                ? record.getCreatedAt().format(DATETIME_FORMAT) : "");

        // 如果已匹配，附带简要用户信息
        if ("matched".equals(record.getStatus())) {
            FmUser userA = userMapper.findById(record.getUserAId());
            FmUser userB = userMapper.findById(record.getUserBId());
            if (userA != null) {
                result.put("userANickname", userA.getNickname());
                result.put("userAAvatar", userA.getAvatarUrl());
            }
            if (userB != null) {
                result.put("userBNickname", userB.getNickname());
                result.put("userBAvatar", userB.getAvatarUrl());
            }
            result.put("matchedAt", record.getMatchedAt() != null
                    ? record.getMatchedAt().format(DATETIME_FORMAT) : "");
        }

        return result;
    }

    /**
     * 受邀者接受匹配，生成匹配报告。
     * userBId 为受邀者（当前用户）。
     */
    public Map<String, Object> acceptMatch(Long userBId, String inviteCode) {
        FmMatchRecord record = matchRecordMapper.findByInviteCode(inviteCode);
        if (record == null) {
            throw new RuntimeException("邀请码无效");
        }
        if (!"pending".equals(record.getStatus())) {
            throw new RuntimeException("该邀请码已失效（已匹配或已过期）");
        }
        if (record.getUserAId().equals(userBId)) {
            throw new RuntimeException("不能与自己匹配");
        }

        String userBStyle = getUserStyle(userBId);

        // 更新匹配记录
        int rows = matchRecordMapper.match(record.getId(), userBId, userBStyle);
        if (rows == 0) {
            throw new RuntimeException("匹配失败，邀请码可能已失效");
        }

        // 生成匹配报告（使用 AI）
        String reportJson;
        try {
            reportJson = generateMatchReport(record.getUserAStyle(), userBStyle);
        } catch (Exception e) {
            log.error("AI 匹配报告生成失败", e);
            reportJson = generateDefaultReport(record.getUserAStyle(), userBStyle);
        }
        matchRecordMapper.updateReport(record.getId(), reportJson);

        // 重新加载完整记录
        FmMatchRecord updated = matchRecordMapper.findById(record.getId());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchId", updated.getId());
        result.put("inviteCode", updated.getInviteCode());
        result.put("userAStyle", updated.getUserAStyle());
        result.put("userAStyleLabel", STYLE_LABELS.getOrDefault(
                updated.getUserAStyle(), updated.getUserAStyle() != null ? updated.getUserAStyle() : ""));
        result.put("userBStyle", updated.getUserBStyle());
        result.put("userBStyleLabel", STYLE_LABELS.getOrDefault(
                updated.getUserBStyle(), updated.getUserBStyle() != null ? updated.getUserBStyle() : ""));
        result.put("status", updated.getStatus());

        // 解析报告 JSON
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> report = objectMapper.readValue(reportJson, Map.class);
            result.put("report", report);
        } catch (Exception e) {
            result.put("report", reportJson);
        }

        result.put("matchedAt", updated.getMatchedAt() != null
                ? updated.getMatchedAt().format(DATETIME_FORMAT) : "");

        return result;
    }

    /**
     * 获取匹配报告。
     */
    public Map<String, Object> getMatchReport(Long matchId) {
        FmMatchRecord record = matchRecordMapper.findById(matchId);
        if (record == null) {
            return null;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchId", record.getId());
        result.put("inviteCode", record.getInviteCode());
        result.put("userAStyle", record.getUserAStyle());
        result.put("userAStyleLabel", STYLE_LABELS.getOrDefault(
                record.getUserAStyle(), record.getUserAStyle() != null ? record.getUserAStyle() : ""));
        result.put("userBStyle", record.getUserBStyle());
        result.put("userBStyleLabel", record.getUserBStyle() != null
                ? STYLE_LABELS.getOrDefault(record.getUserBStyle(), record.getUserBStyle())
                : null);
        result.put("status", record.getStatus());
        result.put("createdAt", record.getCreatedAt() != null
                ? record.getCreatedAt().format(DATETIME_FORMAT) : "");
        result.put("matchedAt", record.getMatchedAt() != null
                ? record.getMatchedAt().format(DATETIME_FORMAT) : "");

        // 解析报告
        if (record.getMatchReport() != null && !record.getMatchReport().isEmpty()) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> report = objectMapper.readValue(record.getMatchReport(), Map.class);
                result.put("report", report);
            } catch (Exception e) {
                result.put("report", record.getMatchReport());
            }
        }

        // 用户信息
        FmUser userA = userMapper.findById(record.getUserAId());
        FmUser userB = record.getUserBId() != null ? userMapper.findById(record.getUserBId()) : null;
        if (userA != null) {
            result.put("userANickname", userA.getNickname());
            result.put("userAAvatar", userA.getAvatarUrl());
        }
        if (userB != null) {
            result.put("userBNickname", userB.getNickname());
            result.put("userBAvatar", userB.getAvatarUrl());
        }

        return result;
    }

    /**
     * 获取当前用户的匹配状态（服务端唯一真相来源）。
     *
     * @return status: none | pending_sent | matched
     */
    public Map<String, Object> getMyStatus(Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();

        // 1. 已匹配（自己是 user_a 或 user_b）
        FmMatchRecord matched = matchRecordMapper.findMatchedByUserId(userId);
        if (matched != null) {
            result.put("status", "matched");
            result.put("matchId", matched.getId());
            boolean isUserA = matched.getUserAId().equals(userId);
            String partnerStyle = isUserA ? matched.getUserBStyle() : matched.getUserAStyle();
            result.put("partnerStyle", partnerStyle);
            result.put("partnerStyleLabel", partnerStyle != null
                    ? STYLE_LABELS.getOrDefault(partnerStyle, partnerStyle) : "");
            result.put("matchedAt", matched.getMatchedAt() != null
                    ? matched.getMatchedAt().format(DATETIME_FORMAT) : "");

            // 解析匹配报告
            if (matched.getMatchReport() != null && !matched.getMatchReport().isEmpty()) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> report = objectMapper.readValue(matched.getMatchReport(), Map.class);
                    result.put("matchReport", report);
                } catch (Exception e) {
                    log.warn("匹配报告解析失败: {}", e.getMessage());
                }
            }

            // 对方昵称
            Long partnerId = isUserA ? matched.getUserBId() : matched.getUserAId();
            if (partnerId != null) {
                FmUser partner = userMapper.findById(partnerId);
                if (partner != null) {
                    result.put("partnerNickname", partner.getNickname());
                }
            }

            return result;
        }

        // 2. 待处理发出邀请（自己是 user_a，status = pending）
        FmMatchRecord pendingSent = matchRecordMapper.findPendingSentByUserId(userId);
        if (pendingSent != null) {
            result.put("status", "pending_sent");
            result.put("matchId", pendingSent.getId());
            result.put("inviteCode", pendingSent.getInviteCode());
            result.put("createdAt", pendingSent.getCreatedAt() != null
                    ? pendingSent.getCreatedAt().format(DATETIME_FORMAT) : "");
            return result;
        }

        // 3. 无匹配
        result.put("status", "none");
        return result;
    }

    // ── 私有方法 ──

    /**
     * 生成 6 位随机邀请码。
     */
    private String generateCode() {
        StringBuilder sb = new StringBuilder(INVITE_CODE_LENGTH);
        for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
            sb.append(INVITE_CODE_CHARS.charAt(random.nextInt(INVITE_CODE_CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * 获取用户当前主导育儿风格。
     */
    private String getUserStyle(Long userId) {
        FmAssessmentResult result = assessmentResultMapper.findLatestByUserAndType(
                userId, AssessmentService.TYPE_PARENTING_STYLE);
        if (result == null || result.getPrimaryStyle() == null) {
            return "unknown";
        }
        return result.getPrimaryStyle();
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

    /**
     * 调用 AI 生成匹配报告。
     */
    private String generateMatchReport(String styleA, String styleB) throws IOException {
        String labelA = STYLE_LABELS.getOrDefault(styleA, styleA);
        String labelB = STYLE_LABELS.getOrDefault(styleB, styleB);

        String systemPrompt = String.format(MATCH_REPORT_SYSTEM_PROMPT,
                labelA, styleA, labelB, styleB);

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", "请为这两种育儿风格生成匹配报告。"));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(getEffectiveApiUrl()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> httpResponse;
        try {
            httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("AI API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            throw new IOException("AI API 返回错误 " + statusCode + ": " + httpResponse.body());
        }

        JsonNode root = objectMapper.readTree(httpResponse.body());
        JsonNode choices = root.get("choices");
        if (choices != null && choices.size() > 0) {
            JsonNode message = choices.get(0).get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null && !content.isNull()) {
                    String rawContent = content.asText().trim();
                    // 提取 JSON
                    int jsonStart = rawContent.indexOf('{');
                    int jsonEnd = rawContent.lastIndexOf('}');
                    if (jsonStart >= 0 && jsonEnd > jsonStart) {
                        String jsonStr = rawContent.substring(jsonStart, jsonEnd + 1);
                        try {
                            objectMapper.readTree(jsonStr); // 验证合法性
                            return jsonStr;
                        } catch (Exception e) {
                            log.warn("AI 匹配报告 JSON 解析失败", e);
                        }
                    }
                    return rawContent;
                }
            }
        }
        throw new IOException("AI API 返回格式异常: " + httpResponse.body());
    }

    /**
     * AI 调用失败时的默认匹配报告。
     */
    private String generateDefaultReport(String styleA, String styleB) {
        String labelA = STYLE_LABELS.getOrDefault(styleA, styleA);
        String labelB = STYLE_LABELS.getOrDefault(styleB, styleB);

        return String.format(
                "{\"compatibility\":\"'%s'和'%s'的组合各有特点。不同的教养风格可以互相补充，关键是在理解彼此差异的基础上找到共同育儿的节奏。\",\"strengths\":[\"两种风格带来不同的视角\",\"孩子接触到多样化的互动方式\",\"双方可以互相学习和补充\"],\"challenges\":[\"在规则执行力度上可能存在分歧\",\"需要明确沟通找到平衡点\"],\"tips\":[\"定期沟通双方的教育理念\",\"在孩子面前保持统一战线\",\"欣赏彼此风格中的优点\"],\"oneWord\":\"互补共进\"}",
                labelA, labelB);
    }

    // ── 双人剧场 ──

    /**
     * 双人剧场：匹配用户在同一场景中的预测选择，AI 分析差异。
     */
    public Map<String, Object> getDuetScenario(Long userId, String scenarioId, int userChoice, String choiceText,
                                               String sceneTitle, String sceneDescription, List<String> sceneOptions) {
        // 检查匹配状态
        FmMatchRecord match = getActiveMatch(userId);
        if (match == null) {
            throw new RuntimeException("请先与伴侣完成风格匹配");
        }

        String myStyle = getUserStyle(userId);
        Long partnerId = match.getUserBId().equals(userId) ? match.getUserAId() : match.getUserBId();
        String partnerStyle = getUserStyle(partnerId);

        // 按场景类别取差异化文案（AI 失败时回退）
        String[] templates = DUET_SCENE_TEMPLATES.getOrDefault(scenarioId, DEFAULT_DUET_TEMPLATE);

        // 1. 尝试读缓存：同一风格组合 + 同一场景 + 同一选项 30 天内直接复用
        String cacheKey = buildDuetCacheKey(myStyle, partnerStyle, scenarioId, userChoice);
        Map<String, Object> cached = getDuetCached(cacheKey);
        if (cached != null) {
            return buildDuetResult(choiceText, cached);
        }

        // 2. 缓存未命中：调 AI 实时生成（失败回退场景模板，不回写缓存）
        Map<String, Object> aiResult;
        try {
            aiResult = callAiForDuet(myStyle, partnerStyle, sceneTitle, sceneDescription, sceneOptions, choiceText);
        } catch (Exception e) {
            log.warn("[双人剧场] AI 生成失败，回退场景模板: {}", e.getMessage());
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("partnerLikelyChoice", templates[0]);
            fallback.put("differenceAnalysis", templates[1]);
            fallback.put("collaborationStrategy", templates[2]);
            return buildDuetResult(choiceText, fallback);
        }

        // 3. 生成成功：写缓存（30 天）
        cacheDuet(cacheKey, aiResult);

        return buildDuetResult(choiceText, aiResult);
    }

    /**
     * 双人剧场缓存 key：风格A×风格B×场景×选项（差异分析依赖用户真实选择，故按选项缓存）。
     */
    private String buildDuetCacheKey(String styleA, String styleB, String scenarioId, int userChoice) {
        return CacheConstants.DUET_SCENE_KEY + styleA + ":" + styleB + ":" + scenarioId + ":" + userChoice;
    }

    /**
     * 读取双人剧场 AI 结果缓存。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getDuetCached(String key) {
        try {
            String json = redisCache.getCacheObject(key);
            if (json == null || json.isBlank()) return null;
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            log.warn("[双人剧场] 缓存解析失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 写入双人剧场 AI 结果缓存（30 天）。
     */
    private void cacheDuet(String key, Map<String, Object> result) {
        try {
            String json = objectMapper.writeValueAsString(result);
            redisCache.setCacheObject(key, json, DUET_CACHE_TTL_DAYS, TimeUnit.DAYS);
            log.info("[双人剧场] 缓存写入: key={}", key);
        } catch (Exception e) {
            log.warn("[双人剧场] 缓存写入失败: key={}", key, e);
        }
    }

    /**
     * 组装双人剧场结果：myChoice 按用户实际选择现场拼装，其余字段来自 AI/缓存/回退。
     * partnerLikelyChoice 为 AI 生成的完整自然语言句，直接回显，不再拼接风格标签前缀。
     */
    private Map<String, Object> buildDuetResult(String choiceText, Map<String, Object> ai) {
        // 回显用户实际选择的选项文本（与操作一致）
        String myChoice = (choiceText != null && !choiceText.isBlank())
                ? "你选择了：「" + choiceText + "」"
                : "你还没有选择回应方式";

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("myChoice", myChoice);
        result.put("partnerLikelyChoice", ai.getOrDefault("partnerLikelyChoice", "TA可能更倾向于直接而明确的处理方式"));
        result.put("differenceAnalysis", ai.getOrDefault("differenceAnalysis", ""));
        result.put("collaborationStrategy", ai.getOrDefault("collaborationStrategy", ""));
        return result;
    }

    /**
     * 调用 AI 生成双人剧场内容（伴侣预测 + 差异分析 + 协作策略）。
     */
    private Map<String, Object> callAiForDuet(String styleA, String styleB,
                                              String sceneTitle, String sceneDescription,
                                              List<String> sceneOptions, String choiceText) throws IOException {
        String labelA = STYLE_LABELS.getOrDefault(styleA, styleA);
        String labelB = STYLE_LABELS.getOrDefault(styleB, styleB);
        String optA = sceneOptions != null && sceneOptions.size() > 0 ? sceneOptions.get(0) : "";
        String optB = sceneOptions != null && sceneOptions.size() > 1 ? sceneOptions.get(1) : "";
        String optC = sceneOptions != null && sceneOptions.size() > 2 ? sceneOptions.get(2) : "";

        String systemPrompt = DUET_SCENE_SYSTEM_PROMPT
                .replace("@@VAL0@@", labelA)
                .replace("@@VAL1@@", styleA)
                .replace("@@VAL2@@", labelB)
                .replace("@@VAL3@@", styleB)
                .replace("@@VAL4@@", sceneTitle != null ? sceneTitle : "")
                .replace("@@VAL5@@", sceneDescription != null ? sceneDescription : "")
                .replace("@@VAL6@@", optA)
                .replace("@@VAL7@@", optB)
                .replace("@@VAL8@@", optC)
                .replace("@@VAL9@@", choiceText != null ? choiceText : "");

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", "请分析这组家长在这个场景中的差异。"));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(getEffectiveApiUrl()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> httpResponse;
        try {
            httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("AI API 请求被中断", e);
        }
        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            throw new IOException("AI API 返回错误 " + statusCode + ": " + httpResponse.body());
        }

        JsonNode root = objectMapper.readTree(httpResponse.body());
        JsonNode choices = root.get("choices");
        if (choices != null && choices.size() > 0) {
            JsonNode message = choices.get(0).get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null && !content.isNull()) {
                    String rawContent = content.asText().trim();
                    int jsonStart = rawContent.indexOf('{');
                    int jsonEnd = rawContent.lastIndexOf('}');
                    if (jsonStart >= 0 && jsonEnd > jsonStart) {
                        String jsonStr = rawContent.substring(jsonStart, jsonEnd + 1);
                        JsonNode parsed = objectMapper.readTree(jsonStr);
                        Map<String, Object> result = new LinkedHashMap<>();
                        result.put("partnerLikelyChoice", parsed.path("partnerLikelyChoice").asText(""));
                        result.put("differenceAnalysis", parsed.path("differenceAnalysis").asText(""));
                        result.put("collaborationStrategy", parsed.path("collaborationStrategy").asText(""));
                        return result;
                    }
                }
            }
        }
        throw new IOException("AI API 返回格式异常: " + httpResponse.body());
    }

    // ── 单人侧写伴侣 ──

    /**
     * 单人侧写伴侣：凭 5 题印象预测伴侣风格。
     */
    public Map<String, Object> predictPartner(Long userId, List<Map<String, Object>> answers) {
        String myStyle = getUserStyle(userId);
        String myLabel = STYLE_LABELS.getOrDefault(myStyle, "灵活切换型");

        // 基于答案简单推断风格
        int aCount = 0, bCount = 0, cCount = 0, dCount = 0;
        for (Map<String, Object> answer : answers) {
            String choice = (String) answer.getOrDefault("choice", "");
            switch (choice) {
                case "A": aCount++; break;
                case "B": bCount++; break;
                case "C": cCount++; break;
                case "D": dCount++; break;
            }
        }

        // 简单映射：A=权威(authoritative)，B=专制(authoritarian)，C=放任(permissive)，D=忽视(uninvolved)
        String predictedStyle;
        if (aCount >= 3) predictedStyle = "authoritative";
        else if (bCount >= 3) predictedStyle = "authoritarian";
        else if (cCount >= 3) predictedStyle = "permissive";
        else if (dCount >= 3) predictedStyle = "uninvolved";
        else if (aCount >= 2) predictedStyle = "authoritative";
        else if (bCount >= 2) predictedStyle = "authoritarian";
        else predictedStyle = "mixed";

        String predictedLabel = STYLE_LABELS.getOrDefault(predictedStyle, "灵活切换型");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("predictedStyle", predictedStyle);
        result.put("predictedStyleLabel", predictedLabel);

        // 生成互补/碰撞分析
        if (myStyle.equals(predictedStyle)) {
            result.put("complementAreas", "你们风格相近，在大多数育儿场景中容易达成一致。这能给孩子稳定的预期，减少「爸妈标准不一样」的困惑。");
            result.put("conflictAreas", "风格相近也意味着你们可能同时忽略另一种视角。当孩子需要「另一种方式」时，你们两个都可能不知道如何换位。");
            result.put("advice", "试试「角色轮换」：这周由你来处理情绪场景，伴侣处理规则场景；下周交换。你们会自然发展出互补的默契。");
        } else {
            result.put("complementAreas", "你们在「回应方式」上有天然的互补。" + myLabel + "和" + predictedLabel + "的组合，意味着孩子能同时获得温暖和边界——如果配合好的话。");
            result.put("conflictAreas", "在节奏和力度的把握上可能出现碰撞。比如一方觉得对方太急，一方觉得对方太软。尤其在紧急场景（如孩子发脾气），你们的本能反应可能完全相反。");
            result.put("advice", "建立「家庭规则共识会」：每周花10分钟，就1-2条最重要的事达成一致。孩子面前的「统一战线」比各自的方式更重要。");
        }

        return result;
    }

    /**
     * 确认侧写预测，激活正式匹配。
     */
    public Map<String, Object> confirmPrediction(Long userId, String code,
                                                  List<Map<String, Object>> corrections) {
        // 复用现有匹配逻辑
        if (corrections != null && !corrections.isEmpty()) {
            // 对方修改了一些预测，按他们的反馈更新评估风格
            log.info("伴侣 {} 确认了侧写预测，修改了 {} 项", userId, corrections.size());
        }
        return acceptMatch(userId, code);
    }

    /**
     * 获取当前活跃匹配记录。
     */
    private FmMatchRecord getActiveMatch(Long userId) {
        return matchRecordMapper.findMatchedByUserId(userId);
    }

    // ── 管理端 ──

    /**
     * 管理端：匹配对列表（双方昵称/头像 + 风格 + 匹配报告）。
     */
    public List<Map<String, Object>> getMatchListForAdmin(String style, String status) {
        List<Map<String, Object>> rows = matchRecordMapper.findAllForAdmin(style, status);
        for (Map<String, Object> row : rows) {
            row.put("user_a_style_label", styleLabel((String) row.get("user_a_style")));
            row.put("user_b_style_label", styleLabel((String) row.get("user_b_style")));
            String report = (String) row.get("match_report");
            if (report != null && !report.isEmpty()) {
                row.put("match_report_parsed", parseReport(report));
            }
        }
        return rows;
    }

    /**
     * 管理端：匹配统计（总数 + 状态 + 风格组合分布）。
     */
    public Map<String, Object> getMatchStatsForAdmin() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalMatched", matchRecordMapper.countMatched());
        stats.put("totalPending", matchRecordMapper.countPending());

        List<Map<String, Object>> styleCombos = new ArrayList<>();
        for (Map<String, Object> c : matchRecordMapper.countByStyleCombo()) {
            Map<String, Object> item = new LinkedHashMap<>();
            String aStyle = (String) c.get("user_a_style");
            String bStyle = (String) c.get("user_b_style");
            item.put("aStyle", aStyle);
            item.put("bStyle", bStyle);
            item.put("aLabel", styleLabel(aStyle));
            item.put("bLabel", styleLabel(bStyle));
            item.put("count", c.get("cnt"));
            styleCombos.add(item);
        }
        stats.put("styleCombos", styleCombos);
        return stats;
    }

    private String styleLabel(String style) {
        return style == null ? "未知" : STYLE_LABELS.getOrDefault(style, style);
    }

    private Map<String, Object> parseReport(String report) {
        try {
            return objectMapper.readValue(report, Map.class);
        } catch (Exception e) {
            log.warn("匹配报告 JSON 解析失败", e);
            return null;
        }
    }
}
