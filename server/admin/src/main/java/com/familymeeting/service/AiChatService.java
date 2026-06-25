package com.familymeeting.service;

import com.familymeeting.web.config.AiConfig;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmConversationMapper;
import com.familymeeting.web.mapper.FmMessageMapper;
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
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
            "你是一位拥有20年经验的儿童教育心理学家，专注于亲子关系、儿童发展和家庭沟通。" +
            "你以温暖、专业、非评判的方式与家长对话。请不要给出医疗建议。" +
            "如果问题涉及严重心理健康问题，请建议寻求专业帮助。";

    private static final String STRUCTURE_HINT =
            "请在回复中结构化地包含以下内容（如适用）：" +
            "1) 共情确认 2) 情绪分析 3) 分步骤的沟通脚本（包含可直接使用的话术）4) 需要避免的常见误区。";

    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

    private final HttpClient httpClient = HttpClient.newHttpClient();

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

    private static final String CONFIG_KEY_DAILY_LIMIT = "familymeeting.chat.dailyLimit";
    private static final String CONFIG_KEY_SHARE_REWARD = "familymeeting.share.rewardCount";
    private static final int DEFAULT_DAILY_LIMIT = 2;
    private static final int DEFAULT_SHARE_REWARD = 5;

    /**
     * 检查用户当日对话次数是否超限（含分享奖励快照）
     */
    public boolean isDailyLimitExceeded(Long userId) {
        int baseLimit = getDailyLimit();
        if (baseLimit <= 0) return false;

        int effectiveLimit = baseLimit;
        FmUser user = userMapper.findById(userId);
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
     * 非流式对话 — 返回完整 JSON 响应
     */
    public Map<String, Object> chat(Long userId, ChatStreamRequest request) {
        String systemPrompt = buildSystemPrompt(request.getChildAge());
        FmConversation conversation = getOrCreateConversation(userId, request);

        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        String aiResponse;
        try {
            aiResponse = callDeepSeekApiNonStream(systemPrompt, request.getMessage());
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败，使用默认回复", e);
            aiResponse = "非常抱歉，AI 服务暂时不可用，请稍后再试。";
        }

        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(aiResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(aiResponse));
        messageMapper.insert(aiMessage);

        conversation.setLastMessage(aiResponse.length() > 100
                ? aiResponse.substring(0, 100) + "..."
                : aiResponse);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        log.info("AI对话完成: userId={}, conversationId={}", userId, conversation.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversation.getId());
        result.put("messageId", aiMessage.getId());
        result.put("content", aiResponse);
        return result;
    }

    /**
     * 调用 DeepSeek API（非流式）
     */
    private String callDeepSeekApiNonStream(String systemPrompt, String userMessage) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("stream", false);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + aiConfig.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> httpResponse;
        try {
            httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("DeepSeek API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            throw new IOException("DeepSeek API 返回错误 " + statusCode + ": " + httpResponse.body());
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
        throw new IOException("DeepSeek API 返回格式异常: " + httpResponse.body());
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

    /**
     * 流式对话 — 直接写 HttpServletResponse 输出流
     * 每发送一个字符 flush 一次，兼容微信小程序 enableChunked 机制
     */
    public void chatStream(Long userId, ChatStreamRequest request, HttpServletResponse response) throws IOException {
        // 1. 构建系统提示词
        String systemPrompt = buildSystemPrompt(request.getChildAge());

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

        // 4. 调用 DeepSeek API 生成流式 AI 回复
        OutputStream out = response.getOutputStream();
        StringBuilder aiResponseBuilder = new StringBuilder();

        try {
            callDeepSeekApi(systemPrompt, request.getMessage(), out, aiResponseBuilder);
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败，使用 Mock 回复", e);
            String mockResponse = generateMockResponse(request.getMessage(), request.getChildAge());
            aiResponseBuilder.append(mockResponse);
            // 分块输出 mock 回复
            char[] chars = mockResponse.toCharArray();
            int i = 0;
            while (i < chars.length) {
                int size = Math.min(2 + (int) (Math.random() * 3), chars.length - i);
                String chunk = new String(chars, i, size);
                out.write(chunk.getBytes(StandardCharsets.UTF_8));
                out.flush();
                i += size;
                try {
                    Thread.sleep(40);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        String aiResponse = aiResponseBuilder.toString();

        // 6. 保存AI回复
        FmMessage aiMessage = new FmMessage();
        aiMessage.setConversationId(conversation.getId());
        aiMessage.setRole("assistant");
        aiMessage.setContent(aiResponse);
        aiMessage.setContentType("text");
        aiMessage.setTokensUsed(estimateTokens(aiResponse));
        messageMapper.insert(aiMessage);

        // 7. 更新对话
        conversation.setLastMessage(aiResponse.length() > 100
                ? aiResponse.substring(0, 100) + "..."
                : aiResponse);
        conversation.setMessageCount(
                (conversation.getMessageCount() == null ? 0 : conversation.getMessageCount()) + 2);
        conversationMapper.update(conversation);

        // 8. 发送完成标记
        String doneJson = String.format(
                "\n{\"type\":\"done\",\"conversationId\":%d,\"messageId\":%d}",
                conversation.getId(), aiMessage.getId());
        out.write(doneJson.getBytes(StandardCharsets.UTF_8));
        out.flush();

        log.info("AI对话完成: userId={}, conversationId={}", userId, conversation.getId());
    }

    /**
     * 调用 DeepSeek API 流式对话
     */
    private void callDeepSeekApi(String systemPrompt, String userMessage, OutputStream out,
                                  StringBuilder responseBuilder) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("stream", true);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
        ));

        String jsonBody = objectMapper.writeValueAsString(requestBody);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + aiConfig.getApiKey())
                .header("Accept", "text/event-stream")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<java.io.InputStream> httpResponse;
        try {
            httpResponse = httpClient.send(httpRequest,
                    HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("DeepSeek API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            String errorBody = new String(httpResponse.body().readAllBytes(), StandardCharsets.UTF_8);
            throw new IOException("DeepSeek API 返回错误 " + statusCode + ": " + errorBody);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(httpResponse.body(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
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
                                    out.write(text.getBytes(StandardCharsets.UTF_8));
                                    out.flush();
                                    responseBuilder.append(text);
                                }
                            }
                        }
                    } catch (Exception e) {
                        log.warn("解析 DeepSeek SSE 数据失败: {}", data, e);
                    }
                }
            }
        }
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(Integer childAge) {
        StringBuilder prompt = new StringBuilder(SYSTEM_PROMPT);
        if (childAge != null && childAge > 0) {
            prompt.append("这位家长的孩子年龄为").append(childAge).append("岁。请根据该年龄段的发展特点给出建议。");
        }
        prompt.append(STRUCTURE_HINT);
        return prompt.toString();
    }

    /**
     * 获取或创建对话
     */
    private FmConversation getOrCreateConversation(Long userId, ChatStreamRequest request) {
        if (request.getConversationId() != null) {
            FmConversation existing = conversationMapper.findById(request.getConversationId());
            if (existing != null && existing.getUserId().equals(userId) && existing.getIsDeleted() == 0) {
                return existing;
            }
        }

        FmConversation conversation = new FmConversation();
        conversation.setUserId(userId);
        conversation.setTitle(truncateTitle(request.getMessage()));
        conversation.setMessageCount(0);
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
                    "- 不要用物质奖励制止哭闹（会形成不当的强化）";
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
                    "- 不要把作业变成惩罚（抄写10遍等）";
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
                "如果您愿意分享更多具体的情况，我可以给出更有针对性的建议。";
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
