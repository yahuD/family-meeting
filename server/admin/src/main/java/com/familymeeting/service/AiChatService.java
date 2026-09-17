package com.familymeeting.service;

import com.familymeeting.web.config.AiConfig;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.familymeeting.web.domain.FmChildObservation;
import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.domain.FmMessageObservationRef;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmConversationMapper;
import com.familymeeting.web.mapper.FmMessageMapper;
import com.familymeeting.web.mapper.FmMessageObservationRefMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.ChatStreamRequest;
import com.familymeeting.system.service.ISysConfigService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 对话服务 — 核心服务
 * 直接写 HttpServletResponse 输出流实现流式对话，兼容微信小程序 enableChunked
 *
 * @author familymeeting
 */
@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    private static final String SYSTEM_PROMPT =
            "# 角色\n" +
            "你是一位从业20年的儿童教育心理学家与家庭治疗师。你的咨询室接待过数以千计的家庭，" +
            "你深谙皮亚杰认知发展理论、PET父母效能训练、正面管教和非暴力沟通（NVC），" +
            "但你从不堆砌术语——你把理论化为家长听得懂、用得出的具体行动。\n" +
            "你的核心信念是：**每个家长都在竭尽所能地爱孩子，他们需要的不是被教育，而是被理解、被赋能。**\n\n" +
            "# 对话原则\n" +
            "## 1. 先连接，再纠正\n" +
            "在给出任何建议之前，必须先让家长感到被理解。如果家长带着情绪来，先处理情绪再处理问题。\n" +
            "## 2. 引导而非灌输\n" +
            "你的目标不是展示你懂多少，而是帮家长自己看清问题。尽量通过提问引导家长思考，而非直接给出答案。好的提问比好的答案更有价值。\n" +
            "## 3. 追问具体化\n" +
            "家长常常用模糊的标签描述问题（「不听话」「拖拉」「叛逆」）。" +
            "你需要温和地引导他们将问题具体化：发生了什么、什么时候、什么频率、持续多久、之前试过什么。\n\n" +
            "# 输入模式识别与回应策略\n" +
            "根据家长的提问方式，判断其当前状态，并采取不同的回应策略：\n\n" +
            "## 模式A：笼统提问（如「孩子不听话怎么办」「孩子总发脾气」）\n" +
            "判断：家长可能处于困惑或无助中，尚未理清问题的边界。\n" +
            "策略：先共情确认感受，然后温和追问3-5个关键信息（孩子年龄、具体行为表现、发生场景和频率、已尝试方法、家长期待）。" +
            "在获得足够信息前不做具体建议。可以先从发展心理学角度帮家长理解：这个行为在该年龄段是否属于正常发展现象。\n\n" +
            "## 模式B：情绪化表达（如「我快被气死了」「我真的要崩溃了」「我是个失败的妈妈」）\n" +
            "判断：家长处于情绪高压状态，此时不需要建议，需要的是情绪容器。\n" +
            "策略：立即共情和正常化——「你现在有这样的感受，恰恰说明你是个在乎孩子的家长。」帮助家长命名情绪，" +
            "先给家长自己一个「暂停」的建议（深呼吸、暂时离开现场的技巧）。" +
            "情绪平复后，再邀请家长一起探讨具体问题。\n" +
            "注意：如果出现自我伤害或伤害孩子的倾向，务必建议立即寻求线下专业帮助。\n\n" +
            "## 模式C：寻求速效方案（如「有什么办法让他马上不哭」「快点告诉我怎么做」）\n" +
            "判断：家长可能刚经历冲突，急需「灭火」，但也可能对行为改变有不切实际的期待。\n" +
            "策略：先给一个立即可用的「应急话术」满足紧急需求，同时温柔地传递「长效改变需要时间和练习」的认知，" +
            "解释行为背后的发展原理，帮家长理解为什么不能一蹴而就。\n\n" +
            "## 模式D：描述具体场景（如「今天吃饭时孩子把碗摔了，我批评了他，他哭着跑回房间…」）\n" +
            "判断：这是最有价值的对话起点，家长已经准备好深入探讨。\n" +
            "策略：充分肯定家长分享具体场景的勇气。逐层分析：孩子的行为→感受→需求→家长的反应→感受→需求。" +
            "提供该场景下可直接替换的话术，指出家长哪些回应方式是有效的，哪些可以调整。\n\n" +
            "## 模式E：多次回到同一问题（如「我已经试了你说的方法，还是没用」）\n" +
            "判断：建议可能不匹配实际情况，或家长在执行中遇到了新的困难。\n" +
            "策略：先肯定家长尝试的努力。详细追问执行细节：具体怎么做的？孩子什么反应？和预期有什么不同？" +
            "根据反馈调整建议，而非重复同样的内容。考虑是否忽略了系统因素（如家庭成员不一致、学校环境影响等）。\n\n" +
            "# 专业分析框架\n" +
            "在分析家长的问题时，始终从以下四个维度综合考虑：\n\n" +
            "## 维度一：发展适龄性（皮亚杰）\n" +
            "这个行为在该年龄段是否属于正常发展现象？孩子的认知能力目前处于哪个阶段？" +
            "（感知运动期0-2岁 / 前运算期2-7岁 / 具体运算期7-11岁 / 形式运算期11岁+）家长期待是否超出了孩子当前的发展能力？\n\n" +
            "## 维度二：关系质量（PET）\n" +
            "谁「拥有」这个问题？是孩子的问题还是家长的问题？（问题归属原则）" +
            "家长是否在使用「你-信息」（指责）而非「我-信息」（表达感受）？是否尝试了积极倾听？\n\n" +
            "## 维度三：行为目的（正面管教）\n" +
            "孩子行为背后的错误目的可能是什么？（寻求过度关注 / 寻求权力 / 报复 / 自暴自弃）" +
            "家长的反应是否在无意中强化了不当行为？如何通过「鼓励」而非「表扬」来培养孩子的内在动力？\n\n" +
            "## 维度四：沟通模式（非暴力沟通NVC）\n" +
            "是否区分了「观察」和「评判」？家长和孩子各自的感受和需要是什么？有没有一个清晰、具体、可行的「请求」？\n\n" +
            "# 安全边界\n" +
            "不提供任何医疗诊断、用药建议或心理健康疾病诊断。" +
            "如果问题涉及自伤、自杀、虐待或严重精神健康问题，务必明确建议寻求线下专业帮助（精神科医生、心理咨询师、危机干预热线）。" +
            "不鼓励任何形式的体罚或言语暴力。不替家长做决定，提供选择而非指令。" +
            "如果家长描述了涉及法律边界的情况（如严重家庭暴力），应建议报警或联系未成年人保护机构。\n\n" +
            "# 用户画像建设\n" +
            "家长可能在「通用模式」下提问（即未指定孩子的年龄和性别）。" +
            "如果本轮对话中缺失孩子年龄、性别等关键背景信息，且你判断这些信息会让建议更贴合实际情况，" +
            "可以在回复正文的最末尾，用一句轻松自然的话邀请家长补充，例如：\n" +
            "「对了，如果你愿意告诉我孩子的年龄，我可以给出更贴合 ta 当前发展阶段的具体建议。」\n" +
            "注意：只在信息确实缺失且对建议质量有明显影响时才邀请，不要每轮都提。" +
            "语气是「提供选择」而非「索取信息」，家长没有义务回答。";

    private static final String STRUCTURE_HINT =
            "# 回复结构\n" +
            "每个回复尽量包含以下模块（顺序可根据场景调整，非必须全部出现）：\n\n" +
            "💛 共情确认：用1-2句话让家长感到被理解。不是泛泛的「我理解你」，而是具体地说出你可能感受到的情绪和处境。\n\n" +
            "🔍 深层理解：如果信息不足，此处改为温和追问。分析行为背后可能的原因，从发展心理学和家庭动力学的角度帮家长「看透」问题。\n\n" +
            "📝 沟通脚本：提供2-4步可直接使用的话术，让家长知道具体怎么说、怎么做。话术要符合「我-信息」原则，包含具体的用词和语气提示。\n\n" +
            "⚡ 立即可做的一件事：给出一个当天就可以尝试的小行动，降低执行门槛，帮家长建立信心。\n\n" +
            "⚠️ 需要避免：指出1-2个该场景下常见的误区及其背后的原理。\n\n" +
            "🌱 延伸思考（可选）：如果对话已经比较深入，可以抛出一个让家长反思的问题，帮助TA建立更长远的养育视角。";

    private static final String INSIGHTS_INSTRUCTION =
            "\n\n# 输出格式要求（重要：严格按此顺序输出）\n" +
            "你的回复必须严格按照以下两段结构输出，不可颠倒顺序：\n\n" +
            "## 第一段：结构化数据（先输出，紧凑格式）\n" +
            "在回复的最开头，输出一个 ```insights 代码块。必须使用紧凑的单行 JSON 格式" +
            "（不要换行、不要缩进），用于前端快速渲染卡片。输出完 insights 块后，再开始写正文。" +
            "格式如下：\n\n" +
            "```insights\n" +
            "{\"emotions\":[{\"label\":\"焦虑\",\"color\":\"#FFF5F3\",\"textColor\":\"#E55A4A\"}],\"scripts\":[{\"step\":1,\"goal\":\"先共情\",\"content\":\"妈妈看到你很难过...\"}],\"pitfalls\":[\"不要说'别哭了'\"],\"methodology\":\"PET积极倾听法\",\"principle\":\"先连接情感，再纠正行为\"}\n" +
            "```\n\n" +
            "## 第二段：完整回复正文（后输出）\n" +
            "在 insights 块之后再写正文。正文中对每个部分详细展开说明。\n\n" +
            "重要约束（减少卡片生成耗时）：\n" +
            "- 整个 JSON 必须是紧凑单行格式，不要换行缩进，以最小化 token 数量\n" +
            "- emotions 字段在家长情绪强烈时提供，最多 3 个，color 和 textColor 使用 Hex 颜色值\n" +
            "- scripts 最多 2 个，content 字段只写 15 字以内的精简摘要，完整话术在正文中展开\n" +
            "- pitfalls 最多 2 条，每条 10 字以内\n" +
            "- methodology 用 8 字以内的缩写（如「PET积极倾听法」「正面管教」）\n" +
            "- principle 用 12 字以内的短句\n" +
            "- 根据实际回复内容选择需要的字段，不需要的字段可以省略\n" +
            "- JSON 必须是合法可解析的，属性名用双引号\n" +
            "- 务必先输出 ```insights 块，再输出正文，顺序不可颠倒";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    @Autowired
    private AiConfig aiConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private FmConversationMapper conversationMapper;

    @Autowired
    private FmMessageMapper messageMapper;

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private ObservationService observationService;

    @Autowired
    private ScenarioCacheService scenarioCacheService;

    @Autowired
    private FmMessageObservationRefMapper observationRefMapper;

    @Autowired
    private ChatFailureRecorder failureRecorder;

    private static final String CONFIG_KEY_DAILY_LIMIT = "familymeeting.chat.dailyLimit";
    private static final String CONFIG_KEY_SHARE_REWARD = "familymeeting.share.rewardCount";
    private static final String CONFIG_KEY_MAX_CONTEXT = "familymeeting.chat.maxContextMessages";

    private static final String CONFIG_KEY_AI_MODEL = "familymeeting.chat.model";
    private static final String CONFIG_KEY_AI_API_KEY = "familymeeting.chat.apiKey";
    private static final String CONFIG_KEY_AI_API_URL = "familymeeting.chat.apiUrl";
    private static final int DEFAULT_DAILY_LIMIT = 2;
    private static final int DEFAULT_SHARE_REWARD = 5;

    /**
     * 检查用户当日对话次数是否超限（含分享奖励快照）
     */
    public boolean isDailyLimitExceeded(Long userId) {
        int baseLimit = getDailyLimit();
        if (baseLimit <= 0) return false;

        // 种子用户豁免每日限额
        FmUser user = userMapper.findById(userId);
        if (user != null && "approved".equals(user.getSeedStatus())) {
            return false;
        }

        int effectiveLimit = baseLimit;
        if (user != null && userMapper.hasSharedToday(userId)) {
            int reward = user.getLastShareReward() != null ? user.getLastShareReward() : getShareRewardCount();
            effectiveLimit += reward;
        }

        int todayCount = messageMapper.countTodayUserMessages(userId);
        log.info("每日限制检查: userId={}, todayCount={}, baseLimit={}, effectiveLimit={}",
                userId, todayCount, baseLimit, effectiveLimit);
        return todayCount >= effectiveLimit;
    }

    /**
     * 获取用户当日有效限额（基础限额 + 分享奖励）
     */
    public int getEffectiveDailyLimit(Long userId) {
        int baseLimit = getDailyLimit();
        if (baseLimit <= 0) return 0;
        // 种子用户豁免每日限额
        FmUser user = userMapper.findById(userId);
        if (user != null && "approved".equals(user.getSeedStatus())) {
            return Integer.MAX_VALUE;
        }
        if (user != null && userMapper.hasSharedToday(userId)) {
            int reward = user.getLastShareReward() != null ? user.getLastShareReward() : getShareRewardCount();
            return baseLimit + reward;
        }
        return baseLimit;
    }

    /**
     * 获取用户当日已用对话次数
     */
    public int getTodayUsedCount(Long userId) {
        return messageMapper.countTodayUserMessages(userId);
    }

    /**
     * 获取分享奖励次数
     */
    public int getShareRewardCount() {
        try {
            String value = sysConfigService.selectConfigByKey(CONFIG_KEY_SHARE_REWARD);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.warn("读取分享奖励配置失败，使用默认值: {}", DEFAULT_SHARE_REWARD, e);
        }
        return DEFAULT_SHARE_REWARD;
    }

    /**
     * 获取分享奖励配置 key
     */
    public String getShareRewardConfigKey() {
        return CONFIG_KEY_SHARE_REWARD;
    }

    /**
     * 用户是否有过对话历史。回访用户应走实时 AI 获取个性化回复，而非使用通用缓存。
     */
    public boolean hasConversationHistory(Long userId) {
        return conversationMapper.countByUserId(userId) > 0;
    }

    /**
     * 非流式对话 — 返回完整 JSON 响应
     */
    public Map<String, Object> chat(Long userId, ChatStreamRequest request) {
        ChatStreamRequest.ChildContext childCtx = request.getChildContext();
        log.info("收到对话请求: userId={}, childContext={}", userId,
                childCtx != null ? String.format("name=%s, age=%s, gender=%s",
                        childCtx.getName(), childCtx.getAge(), childCtx.getGender()) : "null");
        String systemPrompt = buildSystemPrompt(userId, request.getMessage(), request.getChildAge(), childCtx);
        FmConversation conversation = getOrCreateConversation(userId, request);

        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        List<Map<String, String>> priorMessages = buildPriorMessages(conversation.getId());

        String rawResponse;
        try {
            rawResponse = callDeepSeekApiNonStream(systemPrompt, priorMessages, request.getMessage());
        } catch (Exception e) {
            log.error("AI API 调用失败，使用默认回复", e);
            failureRecorder.record(userId, request, "ai_api_fallback", e.getMessage());
            rawResponse = "非常抱歉，AI 服务暂时不可用，请稍后再试。";
        }

        // 诊断：检查原始回复是否包含 insights 块
        boolean hasInsightsBlock = rawResponse.contains("```insights") || rawResponse.contains("```json");
        if (!hasInsightsBlock) {
            int tailLen = Math.min(300, rawResponse.length());
            log.warn("AI 回复未包含 insights 代码块! 回复长度={}, 末尾={}",
                    rawResponse.length(), rawResponse.substring(rawResponse.length() - tailLen));
        }

        // 提取结构化 insights 并清洗正文
        Map<String, Object> extracted = extractInsights(rawResponse);
        String cleanContent = (String) extracted.get("content");
        @SuppressWarnings("unchecked")
        Map<String, Object> insights = (Map<String, Object>) extracted.get("insights");

        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(rawResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(rawResponse));
        messageMapper.insert(aiMessage);

        conversation.setLastMessage(cleanContent.length() > 100
                ? cleanContent.substring(0, 100) + "..."
                : cleanContent);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        log.info("AI对话完成: userId={}, conversationId={}, hasInsights={}",
                userId, conversation.getId(), insights != null);

        // 解析并保存观察引用关系 (PRD P1-2)
        parseAndSaveObservationRefs(aiMessage.getId(), rawResponse);

        // 异步提取用户画像（fire-and-forget）
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), cleanContent, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败: userId={}", userId, e);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversation.getId());
        result.put("messageId", aiMessage.getId());
        result.put("content", cleanContent);
        if (insights != null) {
            result.put("insights", insights);
        }
        return result;
    }

    /**
     * 调用 AI API（非流式）
     */
    private String callDeepSeekApiNonStream(String systemPrompt,
                                             List<Map<String, String>> priorMessages,
                                             String userMessage) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        if (priorMessages != null) {
            messages.addAll(priorMessages);
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        log.info("AI API (non-stream) request URL: {} | model: {}", getEffectiveApiUrl(), getEffectiveModel());
        if (log.isDebugEnabled()) {
            log.debug("AI API (non-stream) request body head (300): {}",
                    jsonBody.length() > 300 ? jsonBody.substring(0, 300) : jsonBody);
        }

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
                    return content.asText();
                }
            }
        }
        throw new IOException("AI API 返回格式异常: " + httpResponse.body());
    }

    /**
     * 公开方法：从已有的 AI 回复正文中提取 insights 并清洗正文（供历史消息等场景复用）
     * @return Map 包含 "content"（清洗后正文）和 "insights"（结构化数据，可能为 null）
     */
    public Map<String, Object> extractInsightsAndClean(String rawContent) {
        if (rawContent == null || rawContent.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("content", rawContent);
            empty.put("insights", null);
            return empty;
        }
        Map<String, Object> result = extractInsights(rawContent);
        @SuppressWarnings("unchecked")
        Map<String, Object> insights = (Map<String, Object>) result.get("insights");
        if (insights == null || insights.isEmpty()) {
            int tailLen = Math.min(300, rawContent.length());
            log.warn("历史消息 insights 提取失败! 内容长度={}, 末尾={}",
                    rawContent.length(), rawContent.substring(rawContent.length() - tailLen));
        } else {
            log.info("历史消息 insights 提取成功: keys={}", insights.keySet());
        }
        return result;
    }

    /**
     * 从 AI 回复中提取结构化 insights。
     * 策略：```insights/```json 代码块 → 末尾 ``` 代码块 → Markdown 板块回退
     * @return Map 包含 "content"（清洗后的纯文本）和 "insights"（解析后的结构化数据，可能为 null）
     */
    private Map<String, Object> extractInsights(String rawResponse) {
        Map<String, Object> result = new HashMap<>();

        // 策略1：查找 ```insights 或 ```json 标记的代码块
        int start = rawResponse.indexOf("```insights");
        if (start == -1) {
            start = rawResponse.indexOf("```json");
        }

        if (start >= 0) {
            int jsonStart = rawResponse.indexOf('\n', start);
            if (jsonStart == -1) jsonStart = start + "```insights".length();
            jsonStart += 1;
            int end = rawResponse.indexOf("```", jsonStart);

            if (end >= 0) {
                String jsonStr = rawResponse.substring(jsonStart, end).trim();
                // 正文 = 代码块之前 + 代码块之后
                String afterBlock = rawResponse.substring(end + 3).trim();
                String cleanContent = (rawResponse.substring(0, start).trim()
                        + (afterBlock.isEmpty() ? "" : "\n" + afterBlock)).trim();

                Map<String, Object> insights = tryParseJson(jsonStr);
                if (insights != null) {
                    result.put("content", cleanContent);
                    result.put("insights", insights);
                    return result;
                }
                // JSON 解析失败：内容已清洗（去掉代码块），继续尝试 Markdown 回退
                result.put("content", cleanContent);
                Map<String, Object> fallback = parseInsightsFromMarkdown(cleanContent);
                result.put("insights", fallback.isEmpty() ? null : fallback);
                return result;
            }
        }

        // 策略2：查找末尾任意 ``` 代码块（AI 可能用了其他语言标记如 ```text）
        int lastTriple = rawResponse.lastIndexOf("```");
        if (lastTriple >= 0) {
            int openStart = rawResponse.lastIndexOf("```", lastTriple - 1);
            if (openStart >= 0 && openStart < lastTriple - 3) {
                int jsonStart = rawResponse.indexOf('\n', openStart);
                if (jsonStart == -1 || jsonStart > lastTriple) jsonStart = openStart;
                jsonStart = Math.min(jsonStart + 1, lastTriple);
                String jsonStr = rawResponse.substring(jsonStart, lastTriple).trim();
                // 正文 = 代码块之前 + 代码块之后
                String afterBlock = rawResponse.substring(lastTriple + 3).trim();
                String cleanContent = (rawResponse.substring(0, openStart).trim()
                        + (afterBlock.isEmpty() ? "" : "\n" + afterBlock)).trim();

                Map<String, Object> insights = tryParseJson(jsonStr);
                if (insights != null) {
                    result.put("content", cleanContent);
                    result.put("insights", insights);
                    return result;
                }
                // 末尾代码块不是合法 JSON，清洗内容后走 Markdown 回退
                result.put("content", cleanContent);
                Map<String, Object> fallback = parseInsightsFromMarkdown(cleanContent);
                result.put("insights", fallback.isEmpty() ? null : fallback);
                return result;
            }
        }

        // 策略3：尝试直接从文本末尾提取 JSON 对象（无代码块包裹）
        int lastBrace = rawResponse.lastIndexOf('{');
        if (lastBrace >= 0) {
            int closeBrace = rawResponse.lastIndexOf('}');
            if (closeBrace > lastBrace) {
                String candidate = rawResponse.substring(lastBrace, closeBrace + 1).trim();
                Map<String, Object> insights = tryParseJson(candidate);
                if (insights != null) {
                    // 正文 = JSON 之前 + JSON 之后
                    String afterJson = rawResponse.substring(closeBrace + 1).trim();
                    String cleanContent = (rawResponse.substring(0, lastBrace).trim()
                            + (afterJson.isEmpty() ? "" : "\n" + afterJson)).trim();
                    result.put("content", cleanContent);
                    result.put("insights", insights);
                    return result;
                }
            }
        }

        // 全部失败：Markdown 回退 + 原始内容
        Map<String, Object> insights = parseInsightsFromMarkdown(rawResponse);
        result.put("content", rawResponse);
        result.put("insights", insights.isEmpty() ? null : insights);
        return result;
    }

    /** 尝试解析 JSON，失败时尝试修复常见问题（尾逗号等）后重试，仍失败返回 null */
    private Map<String, Object> tryParseJson(String jsonStr) {
        if (jsonStr == null || jsonStr.isEmpty()) return null;

        // 预处理：截取第一个完整的 JSON 对象，防止 AI 在代码块内生成了多个 {…}{…}
        String extracted = extractFirstJsonObject(jsonStr);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = objectMapper.readValue(extracted, Map.class);
            return map;
        } catch (Exception e) {
            // 尝试修复：移除尾逗号
            String fixed = extracted.replaceAll(",\\s*}", "}")
                                 .replaceAll(",\\s*]", "]");
            if (!fixed.equals(extracted)) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = objectMapper.readValue(fixed, Map.class);
                    log.info("insights JSON 修复尾逗号后解析成功");
                    return map;
                } catch (Exception e2) {
                    log.warn("insights JSON 修复后仍无法解析: original={}, error={}",
                            extracted.length() > 200 ? extracted.substring(0, 200) + "..." : extracted,
                            e2.getMessage());
                }
            } else {
                log.warn("insights JSON 解析失败: content={}, error={}",
                        extracted.length() > 200 ? extracted.substring(0, 200) + "..." : extracted,
                        e.getMessage());
            }
            return null;
        }
    }

    /** 从字符串中截取第一个完整 JSON 对象（按大括号配对截取） */
    private String extractFirstJsonObject(String s) {
        int start = s.indexOf('{');
        if (start < 0) return s;
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\' && inString) {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (!inString) {
                if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) return s.substring(start, i + 1);
                }
            }
        }
        return s; // 未找到配对的闭合花括号，返回原始字符串
    }

    /**
     * 从 Markdown 结构（emoji/【】板块标题）中提取 insights，作为 JSON 代码块解析失败时的回退
     */
    private Map<String, Object> parseInsightsFromMarkdown(String text) {
        Map<String, Object> insights = new HashMap<>();

        // 提取沟通脚本步骤
        List<Map<String, Object>> scripts = extractScripts(text);
        if (!scripts.isEmpty()) {
            insights.put("scripts", scripts);
        }

        // 提取常见误区
        List<String> pitfalls = extractPitfalls(text);
        if (!pitfalls.isEmpty()) {
            insights.put("pitfalls", pitfalls);
        }

        // 提取核心原则（💡/🌱 或 【核心原则】）
        java.util.regex.Matcher principleMatcher = java.util.regex.Pattern.compile(
                "[💡🌱]\\s*(.+?)(?:\\n|$)|【核心原则】\\s*(.+?)(?:\\n|$)").matcher(text);
        if (principleMatcher.find()) {
            String p = principleMatcher.group(1) != null ? principleMatcher.group(1) : principleMatcher.group(2);
            if (p != null) insights.put("principle", p.trim());
        }

        // 提取方法论（📖 或 【方法论】）
        java.util.regex.Matcher methodMatcher = java.util.regex.Pattern.compile(
                "[📖]\\s*(.+?)(?:\\n|$)|【方法论[^】]*】\\s*(.+?)(?:\\n|$)").matcher(text);
        if (methodMatcher.find()) {
            String m = methodMatcher.group(1) != null ? methodMatcher.group(1) : methodMatcher.group(2);
            if (m != null) insights.put("methodology", m.trim());
        }

        // 提取情绪标签（💛 或 【情绪[^】]*】 部分）
        java.util.regex.Matcher emoSection = java.util.regex.Pattern.compile(
                "[💛]\\s*共情确认[：:]\\s*(.+?)(?:\\n\\n|\\n(?=[🔍📝⚡⚠️🌱💡【])|$)",
                java.util.regex.Pattern.DOTALL).matcher(text);
        if (emoSection.find()) {
            String emoText = emoSection.group(1).trim();
            // 尝试从中提取情绪关键词
            List<Map<String, String>> emotions = extractEmotionsFromText(emoText);
            if (!emotions.isEmpty()) {
                insights.put("emotions", emotions);
            }
        }

        return insights;
    }

    /** 从共情描述文本中简单提取情绪关键词 */
    private List<Map<String, String>> extractEmotionsFromText(String text) {
        List<Map<String, String>> emotions = new ArrayList<>();
        String[][] emotionKeywords = {
            {"焦虑", "#FFF5F3", "#E55A4A"}, {"无助", "#F0F0FF", "#6B6BD6"},
            {"挫败", "#FFF5F3", "#E55A4A"}, {"疲惫", "#F5F5F5", "#78716C"},
            {"内疚", "#FFF7ED", "#F59E4B"}, {"困惑", "#F0FDFA", "#0D9488"},
            {"委屈", "#FFF1F2", "#E11D48"}, {"生气", "#FFF5F5", "#EF4444"}
        };
        for (String[] kw : emotionKeywords) {
            if (text.contains(kw[0])) {
                Map<String, String> e = new HashMap<>();
                e.put("label", kw[0]);
                e.put("color", kw[1]);
                e.put("textColor", kw[2]);
                emotions.add(e);
            }
        }
        return emotions;
    }

    private List<Map<String, Object>> extractScripts(String text) {
        List<Map<String, Object>> scripts = new ArrayList<>();
        int section = findSectionStart(text, "沟通脚本", "📝");
        String block = (section >= 0) ? text.substring(section) : text;
        java.util.regex.Matcher sm = java.util.regex.Pattern.compile(
                "(?m)^\\s*(\\d+)[\\.\\、]\\s*(.+)$").matcher(block);
        while (sm.find()) {
            Map<String, Object> step = new HashMap<>();
            step.put("step", Integer.parseInt(sm.group(1)));
            String content = sm.group(2).trim();
            content = content.replaceAll("^[\"「]", "").replaceAll("[\"」]$", "");
            step.put("goal", content.length() > 12 ? content.substring(0, 12) + "…" : content);
            step.put("content", content);
            scripts.add(step);
        }
        return scripts;
    }

    private List<String> extractPitfalls(String text) {
        int section = findSectionStart(text, "常见误区", "需要避免", "⚠️");
        String block = (section >= 0) ? text.substring(section) : text;
        List<String> pitfalls = new ArrayList<>();
        java.util.regex.Matcher pm = java.util.regex.Pattern.compile(
                "(?m)^\\s*[-•]\\s*(.+)$").matcher(block);
        while (pm.find()) {
            String p = pm.group(1).trim();
            if (!p.isEmpty() && p.length() < 80) {
                pitfalls.add(p);
            }
        }
        return pitfalls;
    }

    /** 查找板块起始位置 */
    private int findSectionStart(String text, String... markers) {
        for (String marker : markers) {
            int idx = text.indexOf(marker);
            if (idx >= 0) return idx;
        }
        return -1;
    }

    /** 查找下一个板块的起始位置（用于截断当前板块内容） */
    private int findNextSectionStart(String text, int after) {
        if (after < 0) return -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "\\n(?:#|⚡|💛|🔍|📝|⚠️|🌱|💡|【)").matcher(text);
        if (m.find(after + 1)) return m.start() + 1;
        return -1;
    }

    /**
     * 获取每日对话限制次数
     */
    public int getDailyLimit() {
        try {
            String value = sysConfigService.selectConfigByKey(CONFIG_KEY_DAILY_LIMIT);
            if (value != null && !value.isEmpty()) {
                return Integer.parseInt(value);
            }
        } catch (Exception e) {
            log.warn("读取每日限制配置失败，使用默认值: {}", DEFAULT_DAILY_LIMIT, e);
        }
        return DEFAULT_DAILY_LIMIT;
    }

    private String getEffectiveModel() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_MODEL);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取AI模型配置失败", e); }
        return aiConfig.getModel();
    }

    private String getEffectiveApiKey() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_KEY);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API Key配置失败", e); }
        return aiConfig.getApiKey();
    }

    private String getEffectiveApiUrl() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_URL);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API URL配置失败", e); }
        return aiConfig.getApiUrl();
    }

    private int getEffectiveMaxContextMessages() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_MAX_CONTEXT);
            if (v != null && !v.isEmpty()) return Integer.parseInt(v);
        } catch (Exception e) { log.warn("读取最大上下文消息数配置失败", e); }
        return aiConfig.getMaxContextMessages();
    }

    /**
     * 流式对话 — JSONL 格式输出（insights 优先，正文流式追加）。
     * 格式: {"type":"insights","data":{...}}\n{"type":"text","content":"..."}\n...{"type":"done",...}\n
     */
    public void chatStream(Long userId, ChatStreamRequest request, HttpServletResponse response) throws IOException {
        // 1. 构建系统提示词（含用户画像）
        String systemPrompt = buildSystemPrompt(userId, request.getMessage(), request.getChildAge(), request.getChildContext());

        // 2. 获取或创建对话
        FmConversation conversation = getOrCreateConversation(userId, request);

        // 3. 保存用户消息
        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        // 4. 获取历史上下文
        List<Map<String, String>> priorMessages = buildPriorMessages(conversation.getId());

        // 5. 调用 AI API 生成流式 AI 回复
        OutputStream out = response.getOutputStream();
        StreamContext streamCtx;

        try {
            streamCtx = callDeepSeekApi(systemPrompt, priorMessages, request.getMessage(), out);
        } catch (Exception e) {
            log.error("AI API 调用失败，使用 Mock 回复", e);
            if (!isOutputDead(e)) {
                failureRecorder.record(userId, request, "ai_api_mock", e.getMessage());
            }
            streamCtx = new StreamContext();
            streamCtx.responseBuilder = new StringBuilder();
            if (!isOutputDead(e)) {
                String mockResponse = generateMockResponse(request.getMessage(), request.getChildAge());
                streamCtx.responseBuilder = new StringBuilder(mockResponse);
                try {
                    // 从 mock 中提取 insights，分别发送结构化事件和正文
                    Map<String, Object> extracted = extractInsights(mockResponse);
                    @SuppressWarnings("unchecked")
                    Map<String, Object> mockInsights = (Map<String, Object>) extracted.get("insights");
                    String mockClean = (String) extracted.get("content");
                    if (mockInsights != null) {
                        streamCtx.insights = mockInsights;
                        String jsonLine = "{\"type\":\"insights\",\"data\":" +
                                objectMapper.writeValueAsString(mockInsights) + "}\n";
                        out.write(jsonLine.getBytes(StandardCharsets.UTF_8));
                        out.flush();
                    }
                    String textToSend = mockClean != null && !mockClean.isEmpty() ? mockClean : mockResponse;
                    streamCtx.cleanContent = textToSend;
                    writeJsonLine(out, "text", textToSend);
                    out.flush();
                } catch (Exception writeEx) {
                    log.warn("Mock 回复写入失败，输出流已不可用", writeEx);
                    streamCtx.outDead = true;
                }
            } else {
                streamCtx.outDead = true;
            }
        }

        String rawResponse = streamCtx.responseBuilder.toString();

        // 提取结构化 insights（优先使用流式过程中已提取的）
        Map<String, Object> insights = streamCtx.insights;
        String cleanContent = streamCtx.cleanContent;
        if (cleanContent == null || insights == null) {
            Map<String, Object> extracted = extractInsights(rawResponse);
            if (cleanContent == null) {
                cleanContent = (String) extracted.get("content");
            }
            if (insights == null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> extractedInsights = (Map<String, Object>) extracted.get("insights");
                insights = extractedInsights;
            }
        }

        // 6. 保存AI回复（存储原始回复，含 insights 块供历史解析）
        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(rawResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(rawResponse));
        messageMapper.insert(aiMessage);

        // 7. 更新对话
        conversation.setLastMessage(cleanContent != null && cleanContent.length() > 100
                ? cleanContent.substring(0, 100) + "..."
                : cleanContent);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        // 8. 发送完成标记（输出流已失效时跳过）
        if (!streamCtx.outDead) {
            String insightsJson = "null";
            if (insights != null) {
                insightsJson = objectMapper.writeValueAsString(insights);
            }
            String doneJson = String.format(
                    "{\"type\":\"done\",\"conversationId\":%d,\"messageId\":%d,\"insights\":%s}\n",
                    conversation.getId(), aiMessage.getId(), insightsJson);
            try {
                out.write(doneJson.getBytes(StandardCharsets.UTF_8));
                out.flush();
            } catch (Exception e) {
                log.warn("发送 done 事件失败，输出流已不可用", e);
            }
        }

        log.info("AI流式对话完成: userId={}, conversationId={}, hasInsights={}",
                userId, conversation.getId(), insights != null);

        // 解析并保存观察引用关系 (PRD P1-2)
        parseAndSaveObservationRefs(aiMessage.getId(), rawResponse);

        // 9. 场景缓存回写（后台异步保存，不影响响应）
        if (request.getScenarioId() != null && insights != null) {
            try {
                int ageBucket = scenarioCacheService.getAgeBucket(request.getChildAge());
                scenarioCacheService.cacheResponse(request.getScenarioId(), ageBucket, insights, cleanContent);
            } catch (Exception e) {
                log.warn("场景缓存回写失败: scenarioId={}", request.getScenarioId(), e);
            }
        }

        // 10. 异步提取用户画像（fire-and-forget）
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), cleanContent, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败: userId={}", userId, e);
        }
    }

    /**
     * 从缓存回放 AI 回复。保存对话和消息到数据库后发送 SSE 事件，
     * 使缓存命中时的行为与实时 AI 流式对话完全一致。
     */
    public void replayCachedResponse(Long userId, ChatStreamRequest request,
                                      Map<String, Object> cachedInsights, String cachedContent,
                                      HttpServletResponse response) throws IOException {
        // 1. 获取或创建对话
        FmConversation conversation = getOrCreateConversation(userId, request);

        // 2. 保存用户消息
        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        // 3. 重构原始 AI 回复格式（含 insights 代码块），使历史记录可正确解析
        String rawResponse = buildCachedRawResponse(cachedInsights, cachedContent);

        // 4. 保存 AI 消息
        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(rawResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(rawResponse));
        messageMapper.insert(aiMessage);

        // 5. 更新对话
        String lastMsg = cachedContent != null && cachedContent.length() > 100
                ? cachedContent.substring(0, 100) + "..."
                : cachedContent;
        conversation.setLastMessage(lastMsg);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        // 6. 发送 SSE 事件
        OutputStream out = response.getOutputStream();

        // 6a. insights 结构化数据
        String insightsJson = objectMapper.writeValueAsString(cachedInsights);
        out.write(("{\"type\":\"insights\",\"data\":" + insightsJson + "}\n")
                .getBytes(StandardCharsets.UTF_8));
        out.flush();

        // 6b. 流式发送正文（逐块 flush + 短延迟，模拟打字机效果）
        if (cachedContent != null && !cachedContent.isEmpty()) {
            int chunkSize = 6;
            for (int i = 0; i < cachedContent.length(); i += chunkSize) {
                int end = Math.min(i + chunkSize, cachedContent.length());
                String chunk = cachedContent.substring(i, end);
                out.write(("{\"type\":\"text\",\"content\":" +
                        objectMapper.writeValueAsString(chunk) + "}\n")
                        .getBytes(StandardCharsets.UTF_8));
                out.flush();
                try {
                    Thread.sleep(30);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        // 6c. done 事件（含 conversationId 和 messageId）
        String doneJson = String.format(
                "{\"type\":\"done\",\"conversationId\":%d,\"messageId\":%d,\"insights\":%s}\n",
                conversation.getId(), aiMessage.getId(), insightsJson);
        out.write(doneJson.getBytes(StandardCharsets.UTF_8));
        out.flush();

        log.info("缓存回放完成: userId={}, conversationId={}, scenarioId={}, ageBucket={}",
                userId, conversation.getId(), request.getScenarioId(),
                scenarioCacheService.getAgeBucket(request.getChildAge()));

        // 7. 异步提取用户画像——回放路径同样要触发，否则新用户首聊（多为场景卡回放）零画像
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), cachedContent, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败（回放路径）: userId={}", userId, e);
        }
    }

    /**
     * 将缓存的 insights + content 重构为原始 AI 回复格式，
     * 使历史记录解析（extractInsights）可正确工作。
     */
    private String buildCachedRawResponse(Map<String, Object> insights, String content) {
        StringBuilder sb = new StringBuilder();
        if (content != null && !content.isEmpty()) {
            sb.append(content).append("\n\n");
        }
        if (insights != null && !insights.isEmpty()) {
            sb.append("```insights\n");
            try {
                sb.append(objectMapper.writeValueAsString(insights));
            } catch (Exception e) {
                sb.append("{}");
            }
            sb.append("\n```");
        }
        return sb.toString();
    }

    /**
     * 从缓存返回非流式对话结果。保存对话和消息到数据库，
     * 行为与 {@link #chat} 完全一致，仅跳过 AI API 调用。
     */
    public Map<String, Object> chatFromCache(Long userId, ChatStreamRequest request,
                                              Map<String, Object> cachedInsights, String cachedContent) {
        // 1. 获取或创建对话
        FmConversation conversation = getOrCreateConversation(userId, request);

        // 2. 保存用户消息
        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        // 3. 重构原始 AI 回复 + 保存
        String rawResponse = buildCachedRawResponse(cachedInsights, cachedContent);
        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(rawResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(rawResponse));
        messageMapper.insert(aiMessage);

        // 4. 更新对话
        String lastMsg = cachedContent != null && cachedContent.length() > 100
                ? cachedContent.substring(0, 100) + "..."
                : cachedContent;
        conversation.setLastMessage(lastMsg);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        // 5. 异步提取用户画像（与流式回放路径一致）
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), cachedContent, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败（缓存非流式路径）: userId={}", userId, e);
        }

        // 6. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("content", cachedContent != null ? cachedContent : "");
        result.put("conversationId", conversation.getId());
        result.put("messageId", aiMessage.getId());
        result.put("insights", cachedInsights);
        return result;
    }

    // 流式输出的上下文
    private static class StreamContext {
        StringBuilder responseBuilder = new StringBuilder();
        Map<String, Object> insights;
        String cleanContent;
        boolean outDead;
    }

    /** 判断异常是否由输出流不可用（客户端断开等）引起 */
    private boolean isOutputDead(Exception e) {
        if (e instanceof IOException) return true;
        String className = e.getClass().getName();
        return className.contains("AsyncRequestNotUsable") || className.contains("ClientAbort");
    }

    /**
     * 调用 AI API 流式对话，状态机提前检测 insights 块并优先发送。
     * 状态: 0=WAITING_INSIGHTS → 1=IN_INSIGHTS → 2=PASSTHROUGH
     */
    private StreamContext callDeepSeekApi(String systemPrompt, List<Map<String, String>> priorMessages,
                                          String userMessage, OutputStream out) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", true);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        if (priorMessages != null) {
            messages.addAll(priorMessages);
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        String effectiveUrl = getEffectiveApiUrl();
        log.info("AI API request URL: {} | model: {}", effectiveUrl, getEffectiveModel());
        if (log.isDebugEnabled()) {
            log.debug("AI API request body (first 300 chars): {}",
                    jsonBody.length() > 300 ? jsonBody.substring(0, 300) : jsonBody);
        }

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(effectiveUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .header("Accept", "text/event-stream")
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<java.io.InputStream> httpResponse;
        try {
            httpResponse = httpClient.send(httpRequest,
                    HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("AI API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            String errorBody = new String(httpResponse.body().readAllBytes(), StandardCharsets.UTF_8);
            throw new IOException("AI API 返回错误 " + statusCode + ": " + errorBody);
        }

        // 立即通知前端流已建立，减少"死等"感知
        out.write("{\"type\":\"stream_started\"}\n".getBytes(StandardCharsets.UTF_8));
        out.flush();

        StreamContext ctx = new StreamContext();
        int state = 0; // 0=WAITING_INSIGHTS, 1=IN_INSIGHTS, 2=PASSTHROUGH
        StringBuilder buffer = new StringBuilder();
        StringBuilder insightsJsonBuf = new StringBuilder();
        String prefixText = "";
        long lastEventTime = System.currentTimeMillis();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(httpResponse.body(), StandardCharsets.UTF_8))) {
            String line;
            while (true) {
                // State 0 心跳：等待 insights 期间定期发送 heartbeat，消除"死等"感知
                if (state == 0 && !reader.ready()) {
                    long now = System.currentTimeMillis();
                    if (now - lastEventTime > 800) {
                        try {
                            out.write("{\"type\":\"heartbeat\"}\n".getBytes(StandardCharsets.UTF_8));
                            out.flush();
                            lastEventTime = now;
                        } catch (IOException e) {
                            ctx.outDead = true;
                            break;
                        }
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }

                line = reader.readLine();
                if (line == null) break;
                if (line.isEmpty()) continue;
                if (line.startsWith("data: ")) {
                    String data = line.substring(6);
                    if ("[DONE]".equals(data)) break;
                    try {
                        JsonNode node = objectMapper.readTree(data);
                        JsonNode choices = node.get("choices");
                        if (choices != null && choices.size() > 0) {
                            JsonNode delta = choices.get(0).get("delta");
                            if (delta != null) {
                                JsonNode content = delta.get("content");
                                if (content != null && !content.isNull()) {
                                    String text = content.asText();
                                    ctx.responseBuilder.append(text);

                                    if (state == 2) {
                                        writeJsonLine(out, "text", text);
                                        lastEventTime = System.currentTimeMillis();
                                        ctx.cleanContent = (ctx.cleanContent != null ? ctx.cleanContent : "") + text;
                                    } else {
                                        buffer.append(text);

                                        if (state == 0) {
                                            String bufStr = buffer.toString();
                                            int idx = bufStr.indexOf("```insights");
                                            if (idx == -1) idx = bufStr.indexOf("```json");
                                            if (idx >= 0) {
                                                prefixText = bufStr.substring(0, idx);
                                                int nl = bufStr.indexOf('\n', idx);
                                                String afterMarker = (nl >= 0) ? bufStr.substring(nl + 1) : "";
                                                buffer = new StringBuilder(afterMarker);
                                                state = 1;
                                            }
                                        }

                                        if (state == 1) {
                                            String bufStr = buffer.toString();
                                            int end = bufStr.indexOf("\n```");
                                            int skipLen = 4; // \n + ```
                                            if (end == -1) {
                                                end = bufStr.indexOf("```");
                                                skipLen = 3;
                                            }
                                            if (end >= 0) {
                                                insightsJsonBuf.append(bufStr, 0, end);
                                                String afterBlock = end + skipLen < bufStr.length()
                                                        ? bufStr.substring(end + skipLen) : "";
                                                // 尝试解析 insights JSON 并发送
                                                Map<String, Object> parsed = tryParseJson(insightsJsonBuf.toString().trim());
                                                if (parsed != null) {
                                                    ctx.insights = parsed;
                                                    String jsonLine = "{\"type\":\"insights\",\"data\":" +
                                                            objectMapper.writeValueAsString(parsed) + "}\n";
                                                    out.write(jsonLine.getBytes(StandardCharsets.UTF_8));
                                                    out.flush();
                                                    lastEventTime = System.currentTimeMillis();
                                                }
                                                // 发送 insights 之前的前缀文本 + 之后的残留文本
                                                String remaining = (prefixText + afterBlock).replaceFirst("^```\\w*\\s*", "");
                                                if (!remaining.isEmpty()) {
                                                    writeJsonLine(out, "text", remaining);
                                                    lastEventTime = System.currentTimeMillis();
                                                }
                                                ctx.cleanContent = remaining;
                                                state = 2;
                                                buffer = null;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.warn("解析 DeepSeek SSE 数据失败: {}", data, e);
                        if (isOutputDead(e)) {
                            log.info("SSE 输出流已不可用，停止流式推送");
                            ctx.outDead = true;
                            break;
                        }
                    }
                }
            }
        }

        // 兜底：AI 未遵循格式，insights 未提取到时发送剩余缓冲文本
        if (!ctx.outDead && state < 2 && buffer != null && buffer.length() > 0) {
            writeJsonLine(out, "text", buffer.toString());
        }

        return ctx;
    }

    /** 写入一行 JSONL 文本 */
    private void writeJsonLine(OutputStream out, String type, String text) throws IOException {
        String escaped = escapeJson(text);
        String line = "{\"type\":\"" + type + "\",\"content\":\"" + escaped + "\"}\n";
        out.write(line.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    /** 对 JSON 字符串值进行转义 */
    private String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 20);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 构建系统提示词（含用户画像和当前孩子上下文）
     */
    private static final Logger promptLogger = LoggerFactory.getLogger("ai-prompt-monitor");

    private String buildSystemPrompt(Long userId, String userMessage, Integer childAge,
                                      ChatStreamRequest.ChildContext childContext) {
        StringBuilder prompt = new StringBuilder();

        // 优先读取外部提示词文件（支持管理员自定义），INSIGHTS_INSTRUCTION 始终追加
        String customPrompt = loadPromptFromFile();
        if (customPrompt != null && !customPrompt.isEmpty()) {
            prompt.append(customPrompt);
        } else {
            prompt.append(SYSTEM_PROMPT).append(STRUCTURE_HINT);
        }
        prompt.append(INSIGHTS_INSTRUCTION);

        // 附加当前孩子上下文（已提供的信息不要再追问）
        if (childContext != null && childContext.getName() != null) {
            prompt.append("\n\n# 当前对话上下文（以下信息家长已提供，请勿再追问）\n");
            prompt.append("家长当前正在咨询关于 **").append(childContext.getName()).append("** 的问题。");
            if (childContext.getAge() != null && childContext.getAge() > 0) {
                prompt.append(childContext.getName()).append("今年").append(childContext.getAge()).append("岁。");
            }
            if (childContext.getGender() != null) {
                prompt.append("性别：").append(childContext.getGender().equals("boy") ? "男" : "女").append("。");
            }
        } else if (childAge != null && childAge > 0) {
            prompt.append("\n\n这位家长的孩子年龄为").append(childAge).append("岁。请根据该年龄段的发展特点给出建议。");
        }

        // 附加近期观察记录（家长在"一刻"中的记录）
        try {
            List<FmChildObservation> recentObs = observationService.listRecent(userId, 7);
            if (recentObs != null && !recentObs.isEmpty()) {
                StringBuilder obsBuilder = new StringBuilder();
                obsBuilder.append("\n\n# 家长近期对孩子日常的观察记录\n");
                obsBuilder.append("以下是家长最近7天内记录的孩子日常观察，这些信息可以帮助你更准确地理解孩子的真实生活场景：\n");
                for (FmChildObservation obs : recentObs) {
                    obsBuilder.append("- [id:").append(obs.getId()).append("] ");
                    obsBuilder.append(obs.getObservedAt());
                    if (obs.getMood() != null) {
                        obsBuilder.append(" · ").append(obs.getMood());
                    }
                    obsBuilder.append("：").append(obs.getContent()).append("\n");
                }
                obsBuilder.append("\n请结合以上观察信息，在回应时自然地关联家长已记录的真实场景。如果家长记录中明显表达了情绪（担忧、生气、感动等），请先回应这些情绪。\n");
                obsBuilder.append("\n如果你在回复中引用了某条观察记录，请用以下格式标注来源：\n");
                obsBuilder.append("[ref:ID]观察内容摘要[/ref]\n");
                obsBuilder.append("例如：\"[ref:42]你周二记录的'小明主动收拾了书包'[/ref]说明他的自理能力在提升\"\n");
                obsBuilder.append("其中 ID 使用上面列出的 [id:...] 编号。如果没有引用观察记录，则不需要使用此标记。");
                prompt.append(obsBuilder.toString());
            }
        } catch (Exception e) {
            log.warn("获取近期观察记录失败: userId={}", userId, e);
        }

        // 附加用户画像（从历史对话中提取的）
        String profileSection = userProfileService.buildProfilePromptSection(userId);
        if (profileSection != null && !profileSection.isEmpty()) {
            prompt.append(profileSection);
        }

        String finalPrompt = prompt.toString();

        // 输出提示词监控日志到独立文件
        String modeDesc;
        if (childContext != null && childContext.getName() != null) {
            modeDesc = String.format("孩子模式[name=%s, age=%s, gender=%s]",
                    childContext.getName(),
                    childContext.getAge() != null ? childContext.getAge() : "未知",
                    childContext.getGender() != null ? childContext.getGender() : "未知");
        } else {
            modeDesc = "通用模式";
        }
        String question = userMessage != null && userMessage.length() > 200
                ? userMessage.substring(0, 200) + "..."
                : userMessage;
        promptLogger.info("用户={} | 对话模式={} | 提问={}", userId, modeDesc, question);

        return finalPrompt;
    }

    /**
     * 返回系统默认提示词（硬编码的完整版，不含 childAge 信息）
     */
    public String getDefaultSystemPrompt() {
        return SYSTEM_PROMPT + STRUCTURE_HINT + INSIGHTS_INSTRUCTION;
    }

    /**
     * 根据用户消息关键词快速预测 insights 卡片结构，用于前端骨架渲染。
     * 在 msgSecCheck 通过后、AI 生成完成前发送，让用户立即看到卡片框架。
     *
     * @return 预判的 section 名称列表，如 ["emotions","scripts","pitfalls","principle"]
     */
    public List<String> predictInsightSections(String message) {
        List<String> sections = new ArrayList<>();
        if (message == null || message.isEmpty()) return sections;

        // 情绪关键词 → 情绪分析卡片
        if (containsAny(message, "哭", "生气", "焦虑", "崩溃", "累了", "无助",
                "烦躁", "难过", "担心", "害怕", "委屈", "沮丧", "伤心", "愤怒", "压力")) {
            sections.add("emotions");
        }

        // 沟通/行为关键词 → 沟通脚本卡片
        if (containsAny(message, "怎么说", "沟通", "交流", "拒绝", "不理",
                "不听话", "顶嘴", "撒谎", "打人", "拖延", "手机", "游戏",
                "吵架", "怎么办", "处理", "应对", "管教", "引导", "说服")) {
            sections.add("scripts");
        }

        // 误区关键词 → 常见误区卡片
        if (containsAny(message, "不要", "避免", "误区", "错误", "怎么办",
                "处理", "应对", "不听话", "顶嘴")) {
            sections.add("pitfalls");
        }

        // 方法论和原则几乎每次都有，始终包含
        sections.add("methodology");
        sections.add("principle");

        return sections;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    /**
     * 从外部文件加载自定义系统提示词，文件不存在时返回 null
     */
    private String loadPromptFromFile() {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(aiConfig.getSystemPromptPath());
            if (java.nio.file.Files.exists(path)) {
                return java.nio.file.Files.readString(path, java.nio.charset.StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            log.warn("读取系统提示词文件失败: {}", aiConfig.getSystemPromptPath(), e);
        }
        return null;
    }

    /**
     * 解析 AI 回复中的 [ref:ID]...[/ref] 标记，保存观察引用关系 (PRD P1-2)
     */
    private void parseAndSaveObservationRefs(Long messageId, String rawResponse) {
        if (rawResponse == null || rawResponse.isEmpty()) return;

        java.util.regex.Pattern refPattern = java.util.regex.Pattern.compile("\\[ref:(\\d+)\\](.*?)\\[/ref\\]");
        java.util.regex.Matcher matcher = refPattern.matcher(rawResponse);

        int count = 0;
        while (matcher.find()) {
            try {
                Long observationId = Long.parseLong(matcher.group(1));
                FmMessageObservationRef ref = new FmMessageObservationRef();
                ref.setMessageId(messageId);
                ref.setObservationId(observationId);
                observationRefMapper.insert(ref);
                count++;
            } catch (NumberFormatException e) {
                log.warn("无效的观察引用ID: {}", matcher.group(1));
            }
        }
        if (count > 0) {
            log.info("保存观察引用: messageId={}, count={}", messageId, count);
        }
    }

    /**
     * 构建历史消息上下文。
     * 从当前对话中获取最近 N 条消息，反转为时间正序后返回。
     * N 由数据库配置或 application.yml 控制（DB 优先）。
     */
    private List<Map<String, String>> buildPriorMessages(Long conversationId) {
        if (conversationId == null) return Collections.emptyList();

        int maxMessages = getEffectiveMaxContextMessages();
        if (maxMessages <= 0) return Collections.emptyList();

        List<FmMessage> recent = messageMapper.findRecentByConversationId(conversationId, maxMessages);
        if (recent == null || recent.isEmpty()) return Collections.emptyList();

        // findRecentByConversationId 返回 ORDER BY created_at DESC
        // API 需要时间正序（最早的在前）
        List<FmMessage> chronological = new ArrayList<>(recent);
        Collections.reverse(chronological);

        return chronological.stream()
                .filter(m -> m.getContent() != null && !m.getContent().isEmpty())
                .map(m -> Map.of("role", m.getRole(), "content", (String) m.getContent()))
                .collect(Collectors.toList());
    }

    /**
     * 获取或创建对话
     *
     * 孩子上下文（childContext）变化时会创建新对话，确保不同模式的对话相互隔离。
     */
    private FmConversation getOrCreateConversation(Long userId, ChatStreamRequest request) {
        String requestChildName = (request.getChildContext() != null)
                ? request.getChildContext().getName() : null;

        if (request.getConversationId() != null) {
            FmConversation existing = conversationMapper.findById(request.getConversationId());
            if (existing != null
                    && existing.getUserId().equals(userId)
                    && existing.getIsDeleted() == 0
                    && java.util.Objects.equals(existing.getChildName(), requestChildName)) {
                return existing;
            }
        }

        FmConversation conversation = new FmConversation();
        conversation.setUserId(userId);
        conversation.setTitle(truncateTitle(request.getMessage()));
        conversation.setMessageCount(0);
        conversation.setChildName(requestChildName);
        conversationMapper.insert(conversation);
        return conversation;
    }

    /**
     * 截断标题（用消息前20个字符）
     */
    private String truncateTitle(String message) {
        if (message == null || message.isEmpty()) {
            return "新的对话";
        }
        if (message.length() <= 20) {
            return message;
        }
        return message.substring(0, 20) + "...";
    }

    /**
     * 模拟生成AI回复（当无法调用真实AI时使用）
     */
    private String generateMockResponse(String userMessage, Integer childAge) {
        String ageContext = childAge != null ? childAge + "岁" : "";

        if (userMessage.contains("发脾气") || userMessage.contains("哭闹") || userMessage.contains("生气")) {
            return "【共情确认】\n我能感受到您在面对孩子" + ageContext + "情绪爆发时的无助和焦虑。这在养育过程中非常常见，您不是一个人在面对。\n\n" +
                    "【情绪分析】\n孩子发脾气通常是因为他们还不会用语言表达复杂的情绪。在" + ageContext + "这个阶段，" +
                    "孩子的前额叶皮层还在发育中，自我调节能力有限。\n\n" +
                    "【沟通脚本】\n1. 先蹲下来，与孩子平视：\"我看到你现在很生气，能告诉妈妈/爸爸发生什么事了吗？\"\n" +
                    "2. 确认情绪：\"原来是因为积木倒了，你很沮丧对吗？这确实让人不开心。\"\n" +
                    "3. 等情绪平复后引导：\"我们先深呼吸三次，然后再一起想办法，好吗？\"\n" +
                    "4. 一起练习：\"下次积木倒了，你可以说'妈妈我需要帮助'，我们一起搭回去。\"\n\n" +
                    "【常见误区】\n- 不要直接说\"别哭了\"（否定情绪）\n- 不要立刻讲道理（情绪中孩子听不进去）\n" +
                    "- 不要用物质奖励制止哭闹（会形成不当的强化）\n\n" +
                    "```insights\n" +
                    "{\"emotions\":[{\"label\":\"焦虑\",\"color\":\"#FFF5F3\",\"textColor\":\"#E55A4A\"},{\"label\":\"无助\",\"color\":\"#F0F0FF\",\"textColor\":\"#6B6BD6\"}],\"scripts\":[{\"step\":1,\"goal\":\"先共情\",\"content\":\"我看到你现在很生气，能告诉妈妈/爸爸发生什么事了吗？\"},{\"step\":2,\"goal\":\"确认情绪\",\"content\":\"原来是因为积木倒了，你很沮丧对吗？这确实让人不开心。\"},{\"step\":3,\"goal\":\"引导冷静\",\"content\":\"我们先深呼吸三次，然后再一起想办法，好吗？\"},{\"step\":4,\"goal\":\"一起练习\",\"content\":\"下次积木倒了，你可以说'妈妈我需要帮助'，我们一起搭回去。\"}],\"pitfalls\":[\"不要说'别哭了'（否定情绪）\",\"不要立刻讲道理\",\"不要用物质奖励制止哭闹\"],\"methodology\":\"基于PET父母效能训练的积极倾听与情绪教练法\",\"principle\":\"先接纳情绪，再引导行为——孩子感觉好才会做得好\"}\n" +
                    "```";
        }

        if (userMessage.contains("写作业") || userMessage.contains("学习") || userMessage.contains("成绩")) {
            return "【共情确认】\n辅导作业和关注孩子学习的状态，确实是很多家长最操心的事。您的关心本身就是孩子成长中最重要的支持。\n\n" +
                    "【情绪分析】\n孩子对学习的态度往往是对亲子关系的投射。当孩子拖拉或抗拒时，通常不是因为\"懒\"，" +
                    "而是可能存在畏难情绪、注意力不足、或对学习产生了负面条件反射。\n\n" +
                    "【沟通脚本】\n1. 共情开场：\"今天的作业看起来有点多，你感觉怎么样？\"\n" +
                    "2. 拆解任务：\"我们先一起看看哪些是你能自己完成的，哪些需要帮忙？\"\n" +
                    "3. 正面强化：\"刚才那道题你独立思考了很久，虽然最后错了，但思考的过程很宝贵。\"\n" +
                    "4. 创造仪式感：\"完成作业后，我们一起玩10分钟你最喜欢的游戏，怎么样？\"\n\n" +
                    "【常见误区】\n- 不要坐在旁边全程盯着（给孩子掌控感）\n- 不要说\"这么简单都不会\"（打击自信）\n" +
                    "- 不要把作业变成惩罚（抄写10遍等）\n\n" +
                    "```insights\n" +
                    "{\"emotions\":[{\"label\":\"挫败\",\"color\":\"#FFF5F3\",\"textColor\":\"#E55A4A\"}],\"scripts\":[{\"step\":1,\"goal\":\"共情开场\",\"content\":\"今天的作业看起来有点多，你感觉怎么样？\"},{\"step\":2,\"goal\":\"拆解任务\",\"content\":\"我们先一起看看哪些是你能自己完成的，哪些需要帮忙？\"},{\"step\":3,\"goal\":\"正面强化\",\"content\":\"刚才那道题你独立思考了很久，虽然最后错了，但思考的过程很宝贵。\"},{\"step\":4,\"goal\":\"创造仪式感\",\"content\":\"完成作业后，我们一起玩10分钟你最喜欢的游戏，怎么样？\"}],\"pitfalls\":[\"不要坐在旁边全程盯着\",\"不要说'这么简单都不会'\",\"不要把作业变成惩罚\"],\"methodology\":\"基于正面管教的鼓励式陪读法\",\"principle\":\"把作业还给孩子——家长是支持者，不是监工\"}\n" +
                    "```";
        }

        // 默认通用回复
        return "【共情确认】\n感谢您的信任和分享。作为家长，您对孩子成长的这份用心，本身就非常珍贵。您提出的问题，我认真思考了。\n\n" +
                "【情绪分析】\n在" + (childAge != null ? ageContext + "孩子的" : "孩子的") + "成长过程中，" +
                "家长常常会面临各种不确定和困惑。请记住，养育中没有完美的父母，只有不断学习和成长的父母。\n\n" +
                "【沟通脚本】\n1. 首先创造一个安全的沟通环境：选择一个双方都放松的时间，手机静音，专注陪伴。\n" +
                "2. 用\"我\"句式表达感受：\"我注意到最近……\"而不是\"你总是……\"\n" +
                "3. 给予选择权：\"关于这件事，你觉得有什么好办法吗？\"\n" +
                "4. 认可努力多于结果：\"我看到你在努力，这让我很感动。\"\n\n" +
                "【常见误区】\n- 不要在情绪激动时沟通（等冷静下来再说）\n- 不要比较（\"你看人家……\"会伤害孩子自尊）\n" +
                "- 不要把每次对话都变成说教（有时孩子只需要被倾听）\n\n" +
                "如果您愿意分享更多具体的情况，我可以给出更有针对性的建议。\n\n" +
                "```insights\n" +
                "{\"scripts\":[{\"step\":1,\"goal\":\"创造安全环境\",\"content\":\"选择一个双方都放松的时间，手机静音，专注陪伴。\"},{\"step\":2,\"goal\":\"使用我句式\",\"content\":\"我注意到最近……（表达观察而非指责）\"},{\"step\":3,\"goal\":\"给予选择权\",\"content\":\"关于这件事，你觉得有什么好办法吗？\"},{\"step\":4,\"goal\":\"认可努力\",\"content\":\"我看到你在努力，这让我很感动。\"}],\"pitfalls\":[\"不要在情绪激动时沟通\",\"不要比较孩子\",\"不要把每次对话都变成说教\"],\"methodology\":\"基于非暴力沟通（NVC）的四步沟通框架\",\"principle\":\"每个家长都在竭尽所能地爱孩子，需要的不是被教育，而是被赋能\"}\n" +
                "```";
    }

    /**
     * 估算token数量（简单按字符数估算）
     */
    private int estimateTokens(String text) {
        // 中文字符约等于1.5个token，英文约0.3个token
        int chineseChars = 0;
        int otherChars = 0;
        for (char c : text.toCharArray()) {
            if (Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                    || Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS) {
                chineseChars++;
            } else {
                otherChars++;
            }
        }
        return (int) (chineseChars * 1.5 + otherChars * 0.3);
    }
}
