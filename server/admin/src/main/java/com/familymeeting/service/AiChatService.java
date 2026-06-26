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
            "如果家长描述了涉及法律边界的情况（如严重家庭暴力），应建议报警或联系未成年人保护机构。";

    private static final String STRUCTURE_HINT =
            "# 回复结构\n" +
            "每个回复尽量包含以下模块（顺序可根据场景调整，非必须全部出现）：\n\n" +
            "💛 共情确认：用1-2句话让家长感到被理解。不是泛泛的「我理解你」，而是具体地说出你可能感受到的情绪和处境。\n\n" +
            "🔍 深层理解：如果信息不足，此处改为温和追问。分析行为背后可能的原因，从发展心理学和家庭动力学的角度帮家长「看透」问题。\n\n" +
            "📝 沟通脚本：提供2-4步可直接使用的话术，让家长知道具体怎么说、怎么做。话术要符合「我-信息」原则，包含具体的用词和语气提示。\n\n" +
            "⚡ 立即可做的一件事：给出一个当天就可以尝试的小行动，降低执行门槛，帮家长建立信心。\n\n" +
            "⚠️ 需要避免：指出1-2个该场景下常见的误区及其背后的原理。\n\n" +
            "🌱 延伸思考（可选）：如果对话已经比较深入，可以抛出一个让家长反思的问题，帮助TA建立更长远的养育视角。";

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

    @Autowired
    private UserProfileService userProfileService;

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
        String systemPrompt = buildSystemPrompt(userId, request.getChildAge(), request.getChildContext());
        FmConversation conversation = getOrCreateConversation(userId, request);

        FmMessage userMessage = new FmMessage();
        userMessage.setConversationId(conversation.getId());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setContentType("text");
        userMessage.setTokensUsed(0);
        messageMapper.insert(userMessage);

        List<Map<String, String>> priorMessages = buildPriorMessages(conversation.getId());

        String aiResponse;
        try {
            aiResponse = callDeepSeekApiNonStream(systemPrompt, priorMessages, request.getMessage());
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

        // 异步提取用户画像（fire-and-forget）
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), aiResponse, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败: userId={}", userId, e);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversation.getId());
        result.put("messageId", aiMessage.getId());
        result.put("content", aiResponse);
        return result;
    }

    /**
     * 调用 DeepSeek API（非流式）
     */
    private String callDeepSeekApiNonStream(String systemPrompt,
                                             List<Map<String, String>> priorMessages,
                                             String userMessage) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        if (priorMessages != null) {
            messages.addAll(priorMessages);
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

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
        // 1. 构建系统提示词（含用户画像）
        String systemPrompt = buildSystemPrompt(userId, request.getChildAge(), request.getChildContext());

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

        // 5. 调用 DeepSeek API 生成流式 AI 回复
        OutputStream out = response.getOutputStream();
        StringBuilder aiResponseBuilder = new StringBuilder();

        try {
            callDeepSeekApi(systemPrompt, priorMessages, request.getMessage(), out, aiResponseBuilder);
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

        // 9. 异步提取用户画像（fire-and-forget）
        try {
            userProfileService.extractAndMergeProfile(
                    userId, request.getMessage(), aiResponse, request.getChildContext());
        } catch (Exception e) {
            log.warn("触发画像提取失败: userId={}", userId, e);
        }
    }

    /**
     * 调用 DeepSeek API 流式对话
     */
    private void callDeepSeekApi(String systemPrompt, List<Map<String, String>> priorMessages,
                                  String userMessage, OutputStream out,
                                  StringBuilder responseBuilder) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", aiConfig.getModel());
        requestBody.put("stream", true);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        if (priorMessages != null) {
            messages.addAll(priorMessages);
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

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
     * 构建系统提示词（含用户画像和当前孩子上下文）
     */
    private String buildSystemPrompt(Long userId, Integer childAge,
                                      ChatStreamRequest.ChildContext childContext) {
        StringBuilder prompt = new StringBuilder();

        // 优先读取外部提示词文件（支持管理员自定义）
        String customPrompt = loadPromptFromFile();
        if (customPrompt != null && !customPrompt.isEmpty()) {
            prompt.append(customPrompt);
        } else {
            prompt.append(SYSTEM_PROMPT).append(STRUCTURE_HINT);
        }

        // 附加当前孩子上下文
        if (childContext != null && childContext.getName() != null) {
            prompt.append("\n\n# 当前对话上下文\n");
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

        // 附加用户画像（从历史对话中提取的）
        String profileSection = userProfileService.buildProfilePromptSection(userId);
        if (profileSection != null && !profileSection.isEmpty()) {
            prompt.append(profileSection);
        }

        return prompt.toString();
    }

    /**
     * 返回系统默认提示词（硬编码的完整版，不含 childAge 信息）
     */
    public String getDefaultSystemPrompt() {
        return SYSTEM_PROMPT + STRUCTURE_HINT;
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
     * 构建历史消息上下文。
     * 从当前对话中获取最近 N 条消息，反转为时间正序后返回。
     * N 由 {@link AiConfig#getMaxContextMessages()} 控制。
     */
    private List<Map<String, String>> buildPriorMessages(Long conversationId) {
        if (conversationId == null) return Collections.emptyList();

        int maxMessages = aiConfig.getMaxContextMessages();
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
