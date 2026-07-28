package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.AiChatService;
import jakarta.validation.Valid;
import com.familymeeting.service.UserProfileService;
import com.familymeeting.service.ScenarioCacheService;
import com.familymeeting.service.WechatService;
import com.familymeeting.system.domain.SysConfig;
import com.familymeeting.system.mapper.SysConfigMapper;
import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.AiUserProfile;
import com.familymeeting.web.domain.FmMessageFeedback;
import com.familymeeting.web.mapper.FmMessageFeedbackMapper;
import com.familymeeting.web.model.ChatStreamRequest;
import com.familymeeting.web.model.PromptCardResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 对话控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/chat")
public class ChatController extends BaseController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private ScenarioCacheService scenarioCacheService;

    @Autowired
    private FmMessageFeedbackMapper messageFeedbackMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CONFIG_KEY_DAILY_LIMIT = "familymeeting.chat.dailyLimit";
    private static final String CONFIG_KEY_MAX_CONTEXT = "familymeeting.chat.maxContextMessages";
    private static final String CONFIG_KEY_AI_MODEL = "familymeeting.chat.model";
    private static final String CONFIG_KEY_AI_API_KEY = "familymeeting.chat.apiKey";
    private static final String CONFIG_KEY_AI_API_URL = "familymeeting.chat.apiUrl";

    /**
     * 流式对话 — 直接写响应输出流，兼容微信小程序 enableChunked。
     *
     * 响应时序（优化后）：
     *   0ms: 2KB padding + stream_started（冲开微信缓冲区）
     *   立即: pre_insights 骨架卡片（msgSecCheck 已改为异步，不阻塞）
     *   ~3s: insights 真实数据 + text 流式输出 + done
     */
    @PostMapping("/stream")
    public void chatStream(@Valid @RequestBody ChatStreamRequest request, HttpServletResponse response) throws IOException {
        Long userId = getUserId();

        // 1. 立即设置响应头 + 发送 2KB 填充，冲开微信 enableChunked 客户端缓冲区
        response.setContentType("text/plain; charset=UTF-8");
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        response.setStatus(HttpServletResponse.SC_OK);

        OutputStream out = response.getOutputStream();
        byte[] padding = new byte[2048];
        java.util.Arrays.fill(padding, (byte) ' ');
        out.write(padding);
        out.write('\n');
        out.write("{\"type\":\"stream_started\"}\n".getBytes(StandardCharsets.UTF_8));
        out.flush();

        // 2. 每日限额检查（padding 已发送，超限则追加 error 事件而非返回 429 状态码，
        //    避免客户端将非 2xx 视为网络失败而触发降级重试）
        if (aiChatService.isDailyLimitExceeded(userId)) {
            int limit = aiChatService.getEffectiveDailyLimit(userId);
            out.write(String.format(
                "{\"type\":\"error\",\"code\":429,\"msg\":\"今日对话次数已用完（%d次），分享可获额外次数，或明日再来\"}\n",
                limit).getBytes(StandardCharsets.UTF_8));
            out.flush();
            return;
        }

        // 3. 内容安全检测（异步，乐观通过策略：不阻塞主流程，审核不通过时记日志）
        String openid = getLoginUser().getUsername();
        wechatService.msgSecCheckAsync(openid, request.getMessage(), 2);

        // 4. 发送骨架卡片预测（根据消息关键词预判卡片结构，前端即时渲染 shimmer）
        List<String> sections = aiChatService.predictInsightSections(request.getMessage());
        String preInsightsJson = "{\"type\":\"pre_insights\",\"sections\":" +
                objectMapper.writeValueAsString(sections) + "}\n";
        out.write(preInsightsJson.getBytes(StandardCharsets.UTF_8));
        out.flush();

        // 5. 场景卡片缓存检查：仅首条消息 + 新用户（无对话历史）命中缓存
        //    回访用户走实时 AI，结合用户画像和上下文给出个性化回复
        Map<String, Object> cachedResponse = null;
        if (request.getScenarioId() != null
                && (request.getConversationId() == null || request.getConversationId() <= 0)
                && !aiChatService.hasConversationHistory(userId)) {
            int ageBucket = scenarioCacheService.getAgeBucket(request.getChildAge());
            cachedResponse = scenarioCacheService.getCachedResponse(request.getScenarioId(), ageBucket);
        }

        if (cachedResponse != null) {
            // 缓存命中：通过 AiChatService 回放（含消息持久化、对话历史、正确 ID）
            @SuppressWarnings("unchecked")
            Map<String, Object> cachedInsights = (Map<String, Object>) cachedResponse.get("insights");
            String cachedContent = (String) cachedResponse.get("content");
            aiChatService.replayCachedResponse(userId, request, cachedInsights, cachedContent, response);
            return;
        }

        // 6. AI 流式对话（insights → text → done）
        aiChatService.chatStream(userId, request, response);
    }

    /**
     * 非流式对话 — 返回 JSON，兼容不支持 enableChunked 的环境
     */
    @PostMapping("/send")
    public AjaxResult chatSend(@Valid @RequestBody ChatStreamRequest request) {
        Long userId = getUserId();

        if (aiChatService.isDailyLimitExceeded(userId)) {
            int limit = aiChatService.getEffectiveDailyLimit(userId);
            return AjaxResult.error("今日对话次数已用完（" + limit + "次），分享可获额外次数，或明日再来");
        }

        // 内容安全检测（异步，乐观通过策略）
        String openid = getLoginUser().getUsername();
        wechatService.msgSecCheckAsync(openid, request.getMessage(), 2);

        // 场景卡片缓存检查：仅首条消息 + 新用户命中
        if (request.getScenarioId() != null
                && (request.getConversationId() == null || request.getConversationId() <= 0)
                && !aiChatService.hasConversationHistory(userId)) {
            int ageBucket = scenarioCacheService.getAgeBucket(request.getChildAge());
            Map<String, Object> cached = scenarioCacheService.getCachedResponse(request.getScenarioId(), ageBucket);
            if (cached != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> cachedInsights = (Map<String, Object>) cached.get("insights");
                String cachedContent = (String) cached.get("content");
                return success(aiChatService.chatFromCache(userId, request, cachedInsights, cachedContent));
            }
        }

        Map<String, Object> result = aiChatService.chat(userId, request);
        return success(result);
    }

    /**
     * 获取场景提示卡片（匿名访问）
     */
    @GetMapping("/prompts")
    @Anonymous
    public AjaxResult getPrompts() {
        List<PromptCardResponse> prompts = new ArrayList<>();

        prompts.add(buildCard(1L, "孩子又哭闹了",
                "3步安抚法，让情绪风暴变亲密时刻", "孩子在大庭广众下哭闹不止，我该怎么安抚ta又不伤害自尊？", "🧸"));
        prompts.add(buildCard(2L, "怎么说孩子才会听",
                "代替吼叫的5个沟通魔法", "明明说了很多遍，孩子就是不听，我不想再吼了，有什么好办法吗？", "🗣️"));
        prompts.add(buildCard(3L, "老大嫉妒老二",
                "手足战争的和解指南", "生了二宝后大宝变得特别粘人又爱发脾气，该如何平衡两个孩子的爱？", "👨‍👩‍👧‍👦"));
        prompts.add(buildCard(4L, "写作业像打仗",
                "不吼不叫的陪读进阶攻略", "每天写作业磨蹭拖拉、注意力不集中，我快被逼疯了怎么办？", "📝"));
        prompts.add(buildCard(5L, "孩子总玩手机",
                "从对抗到约定的屏幕时间管理", "孩子一拿手机就放不下，强行收走就大吵，有没有更好的处理方式？", "📱"));
        prompts.add(buildCard(6L, "孩子说我偏心",
                "重建孩子安全感的沟通策略", "孩子总说我只爱弟弟/妹妹不爱ta，我明明一样爱，该怎么让ta感受到？", "💝"));
        prompts.add(buildCard(7L, "如何夸奖才有效",
                "从表扬到鼓励，激发内在动力", "大家都说要多夸孩子，可我越夸他越依赖表扬怎么办？什么叫正确的夸奖？", "⭐"));
        prompts.add(buildCard(8L, "和青春期的孩子沟通",
                "从\"撞墙\"到\"搭桥\"的对话艺术", "孩子进入青春期后不愿跟我说话了，一开口就嫌烦，我该怎么走进ta的世界？", "🦋"));

        return success(prompts);
    }

    /**
     * 获取每日对话限制次数（管理端）
     */
    @GetMapping("/admin/daily-limit")
    public AjaxResult getDailyLimit() {
        int limit = aiChatService.getDailyLimit();
        Map<String, Object> data = new HashMap<>();
        data.put("dailyLimit", limit);
        return success(data);
    }

    /**
     * 设置每日对话限制次数（管理端）
     */
    @PutMapping("/admin/daily-limit")
    public AjaxResult setDailyLimit(@RequestBody Map<String, Integer> body) {
        Integer dailyLimit = body.get("dailyLimit");
        if (dailyLimit == null || dailyLimit < 0) {
            return error("限制次数必须为非负整数");
        }

        SysConfig config = new SysConfig();
        config.setConfigKey(CONFIG_KEY_DAILY_LIMIT);
        config.setConfigValue(String.valueOf(dailyLimit));
        config.setUpdateBy(getUsername());

        // 查找现有记录以获取 configId
        SysConfig query = new SysConfig();
        query.setConfigKey(CONFIG_KEY_DAILY_LIMIT);
        SysConfig existing = sysConfigMapper.selectConfig(query);
        int result;
        if (existing != null) {
            config.setConfigId(existing.getConfigId());
            result = sysConfigService.updateConfig(config);
        } else {
            config.setConfigName("每日AI对话次数限制");
            config.setConfigType("Y");
            config.setCreateBy(getUsername());
            result = sysConfigService.insertConfig(config);
        }

        sysConfigService.resetConfigCache();

        return result > 0 ? success() : error("保存失败");
    }

    /**
     * 获取 AI 核心配置（管理端）— model / apiKey / apiUrl
     */
    @GetMapping("/admin/ai-config")
    public AjaxResult getAiConfig() {
        Map<String, Object> data = new HashMap<>();

        String model = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_MODEL);
        data.put("model", (model != null && !model.isEmpty()) ? model : aiConfig.getModel());

        String apiKey = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_KEY);
        data.put("apiKey", (apiKey != null && !apiKey.isEmpty()) ? apiKey : aiConfig.getApiKey());

        String apiUrl = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_URL);
        data.put("apiUrl", (apiUrl != null && !apiUrl.isEmpty()) ? apiUrl : aiConfig.getApiUrl());

        return success(data);
    }

    /**
     * 保存 AI 核心配置（管理端）— model / apiKey / apiUrl
     */
    @PutMapping("/admin/ai-config")
    public AjaxResult setAiConfig(@RequestBody Map<String, String> body) {
        String model = body.get("model");
        String apiKey = body.get("apiKey");
        String apiUrl = body.get("apiUrl");

        if (model == null && apiKey == null && apiUrl == null) {
            return error("至少需要提供一个配置项");
        }

        // 逐个 upsert
        if (model != null) {
            upsertConfig(CONFIG_KEY_AI_MODEL, "AI模型名称", model);
        }
        if (apiKey != null) {
            upsertConfig(CONFIG_KEY_AI_API_KEY, "AI API密钥", apiKey);
        }
        if (apiUrl != null) {
            upsertConfig(CONFIG_KEY_AI_API_URL, "AI API地址", apiUrl);
        }

        sysConfigService.resetConfigCache();
        return success();
    }

    private void upsertConfig(String key, String name, String value) {
        SysConfig query = new SysConfig();
        query.setConfigKey(key);
        SysConfig existing = sysConfigMapper.selectConfig(query);

        SysConfig config = new SysConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setUpdateBy(getUsername());

        if (existing != null) {
            config.setConfigId(existing.getConfigId());
            sysConfigService.updateConfig(config);
        } else {
            config.setConfigName(name);
            config.setConfigType("Y");
            config.setCreateBy(getUsername());
            sysConfigService.insertConfig(config);
        }
    }

    /**
     * 下载系统提示词文件（管理端）
     * 如果文件不存在则根据默认提示词生成并下载
     */
    @GetMapping("/admin/system-prompt/download")
    public void downloadSystemPrompt(HttpServletResponse response) throws IOException {
        Path filePath = Paths.get(aiConfig.getSystemPromptPath());

        if (!Files.exists(filePath)) {
            // 文件不存在时，生成默认提示词文件并下载
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, aiChatService.getDefaultSystemPrompt(), StandardCharsets.UTF_8);
        }

        byte[] content = Files.readAllBytes(filePath);
        response.setContentType("text/markdown; charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"system-prompt.md\"");
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.getOutputStream().flush();
    }

    /**
     * 上传系统提示词文件（管理端）
     * 只接受 .md 文件
     */
    @PostMapping("/admin/system-prompt/upload")
    public AjaxResult uploadSystemPrompt(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return error("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".md")) {
            return error("只接受 .md 格式的文件");
        }

        try {
            Path filePath = Paths.get(aiConfig.getSystemPromptPath());
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            file.transferTo(filePath.toFile());
            return success("提示词文件已更新");
        } catch (IOException e) {
            logger.error("保存提示词文件失败", e);
            return error("保存失败，请稍后重试");
        }
    }

    /**
     * 获取上下文消息数配置（管理端）
     */
    @GetMapping("/admin/max-context-messages")
    public AjaxResult getMaxContextMessages() {
        int val = aiConfig.getMaxContextMessages();
        try {
            String s = sysConfigService.selectConfigByKey(CONFIG_KEY_MAX_CONTEXT);
            if (s != null && !s.isEmpty()) val = Integer.parseInt(s);
        } catch (Exception ignored) { /* use default */ }
        Map<String, Object> data = new HashMap<>();
        data.put("maxContextMessages", val);
        return success(data);
    }

    /**
     * 设置上下文消息数配置（管理端）
     */
    @PutMapping("/admin/max-context-messages")
    public AjaxResult setMaxContextMessages(@RequestBody Map<String, Integer> body) {
        Integer maxContextMessages = body.get("maxContextMessages");
        if (maxContextMessages == null || maxContextMessages < 0 || maxContextMessages > 100) {
            return error("上下文消息数必须在 0-100 之间");
        }

        SysConfig config = new SysConfig();
        config.setConfigKey(CONFIG_KEY_MAX_CONTEXT);
        config.setConfigValue(String.valueOf(maxContextMessages));
        config.setUpdateBy(getUsername());

        SysConfig query = new SysConfig();
        query.setConfigKey(CONFIG_KEY_MAX_CONTEXT);
        SysConfig existing = sysConfigMapper.selectConfig(query);
        int result;
        if (existing != null) {
            config.setConfigId(existing.getConfigId());
            result = sysConfigService.updateConfig(config);
        } else {
            config.setConfigName("AI上下文消息数");
            config.setConfigType("Y");
            config.setCreateBy(getUsername());
            result = sysConfigService.insertConfig(config);
        }

        sysConfigService.resetConfigCache();
        return result > 0 ? success() : error("保存失败");
    }

    /**
     * 查看用户画像（管理端）
     */
    @GetMapping("/admin/profile/{userId}")
    public AjaxResult getUserProfile(@PathVariable Long userId) {
        AiUserProfile profile = userProfileService.getProfile(userId);
        if (profile == null) return success(null);
        return success(profile);
    }

    /**
     * 编辑用户画像（管理端）
     */
    @PutMapping("/admin/profile/{userId}")
    public AjaxResult updateUserProfile(@PathVariable Long userId, @RequestBody Map<String, Object> body) {
        String profileJson = (String) body.get("profileJson");
        if (profileJson == null || profileJson.isEmpty()) {
            return error("profileJson 不能为空");
        }
        try {
            objectMapper.readTree(profileJson);
        } catch (Exception e) {
            return error("profileJson 格式无效");
        }
        Integer version = body.get("version") != null ? (Integer) body.get("version") : 1;
        AiUserProfile saved = userProfileService.saveOrUpdate(userId, profileJson, version);
        return success(saved);
    }

    /**
     * 删除用户画像（管理端）
     */
    @DeleteMapping("/admin/profile/{userId}")
    public AjaxResult deleteUserProfile(@PathVariable Long userId) {
        boolean deleted = userProfileService.deleteProfile(userId);
        return deleted ? success("已删除") : error("删除失败");
    }

    /**
     * AI 消息反馈 (PRD P0-1)
     */
    @PostMapping("/feedback")
    public AjaxResult submitFeedback(@RequestBody Map<String, Object> body) {
        Long userId = getUserId();
        Long messageId = body.get("messageId") != null
                ? ((Number) body.get("messageId")).longValue() : null;
        String feedback = (String) body.get("feedback");
        String reason = (String) body.get("reason");

        if (messageId == null || feedback == null) {
            return error("messageId 和 feedback 不能为空");
        }
        if (!"positive".equals(feedback) && !"negative".equals(feedback)) {
            return error("feedback 必须为 positive 或 negative");
        }

        FmMessageFeedback fb = new FmMessageFeedback();
        fb.setMessageId(messageId);
        fb.setUserId(userId);
        fb.setFeedback(feedback);
        fb.setReason(feedback.equals("negative") ? reason : null);

        messageFeedbackMapper.upsert(fb);
        return success("感谢反馈");
    }

    /**
     * 删除某条消息的反馈（toggle off）
     */
    @DeleteMapping("/feedback")
    public AjaxResult deleteFeedback(@RequestBody Map<String, Object> body) {
        Long userId = getUserId();
        Long messageId = body.get("messageId") != null
                ? ((Number) body.get("messageId")).longValue() : null;

        if (messageId == null) {
            return error("messageId 不能为空");
        }

        messageFeedbackMapper.delete(messageId, userId);
        return success();
    }

    /**
     * 获取反馈统计数据 (PRD P0-1 管理端)
     */
    @GetMapping("/feedback/stats")
    public AjaxResult getFeedbackStats(@RequestParam(defaultValue = "30") int days) {
        List<Map<String, Object>> counts = messageFeedbackMapper.countByFeedback(days);
        List<Map<String, Object>> reasons = messageFeedbackMapper.countNegativeReasons(days);

        Map<String, Object> result = new HashMap<>();
        long positive = 0, negative = 0;
        for (Map<String, Object> row : counts) {
            String fb = (String) row.get("feedback");
            long cnt = ((Number) row.get("cnt")).longValue();
            if ("positive".equals(fb)) positive = cnt;
            else if ("negative".equals(fb)) negative = cnt;
        }
        result.put("positive", positive);
        result.put("negative", negative);

        Map<String, Long> reasonMap = new HashMap<>();
        for (Map<String, Object> row : reasons) {
            reasonMap.put((String) row.get("reason"), ((Number) row.get("cnt")).longValue());
        }
        result.put("reasons", reasonMap);
        return success(result);
    }

    /**
     * 批量查询消息反馈状态 (管理端用)
     */
    @GetMapping("/feedback/batch")
    public AjaxResult getFeedbackBatch(@RequestParam("ids") String idsStr) {
        String[] parts = idsStr.split(",");
        List<Long> messageIds = new ArrayList<>();
        for (String part : parts) {
            try {
                messageIds.add(Long.parseLong(part.trim()));
            } catch (NumberFormatException ignored) {}
        }
        if (messageIds.isEmpty()) return success(new HashMap<Long, Object>());

        List<FmMessageFeedback> feedbacks = messageFeedbackMapper.findByMessageIds(messageIds);
        Map<Long, Object> result = new HashMap<>();
        for (FmMessageFeedback fb : feedbacks) {
            Map<String, String> info = new HashMap<>();
            info.put("feedback", fb.getFeedback());
            if (fb.getReason() != null) info.put("reason", fb.getReason());
            result.put(fb.getMessageId(), info);
        }
        // 没反馈的消息标记为 null
        for (Long id : messageIds) {
            result.putIfAbsent(id, null);
        }
        return success(result);
    }

    private PromptCardResponse buildCard(Long id, String title, String description, String promptText, String icon) {
        PromptCardResponse card = new PromptCardResponse();
        card.setId(id);
        card.setTitle(title);
        card.setDescription(description);
        card.setPromptText(promptText);
        card.setIcon(icon);
        return card;
    }
}
