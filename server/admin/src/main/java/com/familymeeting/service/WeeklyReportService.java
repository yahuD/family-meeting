package com.familymeeting.service;

import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.FmChildObservation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.domain.FmWeeklyReport;
import com.familymeeting.web.mapper.FmMessageMapper;
import com.familymeeting.web.mapper.FmWeeklyReportMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * 成长周报服务 (PRD P1-1)
 *
 * @author familymeeting
 */
@Service
public class WeeklyReportService {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportService.class);

    private static final int MIN_ACTIVITY_COUNT = 2;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_FAILED = "FAILED";

    private static final String WEEKLY_REPORT_PROMPT =
            "你是一位温暖、专业的儿童教育心理学家。现在请你为一位家长生成本周的\"亲子成长周报\"。\n\n" +
            "# 数据\n\n" +
            "## 本周 AI 对话记录（家长提出的问题和关注点）\n" +
            "%s\n\n" +
            "## 本周观察记录\n" +
            "%s\n\n" +
            "## 用户画像\n" +
            "%s\n\n" +
            "# 要求\n\n" +
            "请以温暖、非评判、鼓励的口吻，生成一份结构化的周报。遵循以下格式：\n\n" +
            "1. **本周关键词**（3-5个词，如 #情绪管理 #学习习惯）\n" +
            "2. **你关注了什么**（1-2句话概括本周咨询主题，语气：\"这周你主要关注了...\"）\n" +
            "3. **你观察到了什么**（1-2句话概括观察记录，突出闪光瞬间，语气：\"你记录了X个瞬间，其中...\"）\n" +
            "4. **智能观察**（1-3句话，跨对话+观察的模式发现，语气：\"基于本周的记录，我注意到...\"）\n" +
            "   注意：如果发现积极模式，强调进步；如果发现挑战，提供希望感而非说教\n" +
            "5. **下周一个小建议**（1句话，具体、轻量、可执行，语气：\"下周或许可以试试...\"）\n\n" +
            "约束：\n" +
            "- 全文不超过 400 字\n" +
            "- 不要使用\"你应该\"或\"你做错了\"等评判性语言\n" +
            "- 如果数据不足以得出某个部分的结论，诚实地说\"这周的数据还不足以...\"\n" +
            "- 始终传递\"你已经在努力了，这本身就值得肯定\"的态度";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private FmWeeklyReportMapper reportMapper;

    @Autowired
    private FmMessageMapper messageMapper;

    @Autowired
    private ObservationService observationService;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    @Qualifier("threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    /**
     * 获取当前周报
     */
    public FmWeeklyReport getCurrentReport(Long userId, LocalDate weekStart) {
        return reportMapper.findByUserAndWeek(userId, weekStart);
    }

    /**
     * 获取本周活动记录数
     */
    public int getWeekActivityCount(Long userId, LocalDate weekStart, LocalDate weekEnd) {
        int messageCount = messageMapper.countUserMessagesBetween(userId, weekStart, weekEnd);
        List<FmChildObservation> observations = observationService.listBetween(userId, weekStart, weekEnd);
        return messageCount + (observations != null ? observations.size() : 0);
    }

    /**
     * 请求生成周报（立即返回 PENDING 记录，异步执行 AI 生成）
     */
    public FmWeeklyReport generate(Long userId, LocalDate weekStart, boolean isManual) {
        LocalDate weekEnd = weekStart.plusDays(6);

        int activityCount = getWeekActivityCount(userId, weekStart, weekEnd);
        if (activityCount < MIN_ACTIVITY_COUNT) {
            log.info("周报生成跳过: userId={}, weekStart={}, activityCount={} < {}", userId, weekStart, activityCount, MIN_ACTIVITY_COUNT);
            return null;
        }

        // 先插入一条 PENDING 记录，立即返回
        FmWeeklyReport pending = new FmWeeklyReport();
        pending.setUserId(userId);
        pending.setWeekStart(weekStart);
        pending.setWeekEnd(weekEnd);
        pending.setActivityCount(activityCount);
        pending.setIsManual(isManual ? 1 : 0);
        pending.setStatus(STATUS_PENDING);
        reportMapper.upsert(pending);

        log.info("周报异步生成已提交: userId={}, weekStart={}, reportId={}", userId, weekStart, pending.getId());

        // 异步执行实际的 AI 生成
        final Long reportId = pending.getId();
        taskExecutor.execute(() -> {
            try {
                doGenerate(userId, weekStart, weekEnd, activityCount, isManual, reportId);
            } catch (Exception e) {
                log.error("周报异步生成失败: userId={}, reportId={}", userId, reportId, e);
                reportMapper.updateStatus(reportId, STATUS_FAILED);
            }
        });

        return pending;
    }

    /**
     * 实际执行 AI 周报生成（在异步线程中运行）
     */
    private void doGenerate(Long userId, LocalDate weekStart, LocalDate weekEnd,
                            int activityCount, boolean isManual, Long reportId) {
        // 收集本周用户对话消息
        List<FmMessage> userMessages = messageMapper.findUserMessagesBetween(userId, weekStart, weekEnd);
        StringBuilder convSummary = new StringBuilder();
        for (FmMessage msg : userMessages) {
            if (msg.getContent() != null && !msg.getContent().isEmpty()) {
                String shortContent = msg.getContent().length() > 200
                        ? msg.getContent().substring(0, 200) + "..."
                        : msg.getContent();
                convSummary.append("- ").append(shortContent).append("\n");
            }
        }
        if (convSummary.length() == 0) {
            convSummary.append("（本周暂无对话记录）");
        }

        // 收集本周观察记录
        List<FmChildObservation> observations = observationService.listBetween(userId, weekStart, weekEnd);
        StringBuilder obsSummary = new StringBuilder();
        if (observations != null && !observations.isEmpty()) {
            for (FmChildObservation obs : observations) {
                obsSummary.append("- ").append(obs.getObservedAt());
                if (obs.getMood() != null) obsSummary.append(" · ").append(obs.getMood());
                obsSummary.append("：").append(obs.getContent()).append("\n");
            }
        } else {
            obsSummary.append("（本周暂无观察记录）");
        }

        // 获取用户画像
        String profileSection = userProfileService.buildProfilePromptSection(userId);
        if (profileSection == null || profileSection.isEmpty()) {
            profileSection = "（暂无用户画像）";
        }

        // 构建 prompt 并调用 AI
        String prompt = String.format(WEEKLY_REPORT_PROMPT, convSummary.toString(), obsSummary.toString(), profileSection);

        String aiResponse;
        try {
            aiResponse = callDeepSeek(prompt);
        } catch (Exception e) {
            log.error("周报 AI 生成失败: userId={}", userId, e);
            reportMapper.updateStatus(reportId, STATUS_FAILED);
            return;
        }

        // 解析 AI 回复为结构化字段
        FmWeeklyReport report = parseReport(aiResponse, userId, weekStart, weekEnd, activityCount, isManual);
        report.setId(reportId);
        report.setStatus(STATUS_READY);

        // 更新数据库
        reportMapper.upsert(report);
        log.info("周报异步生成完成: userId={}, weekStart={}, reportId={}", userId, weekStart, reportId);
    }

    /**
     * 获取历史周报列表
     */
    public List<FmWeeklyReport> getHistory(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return reportMapper.findByUser(userId, offset, pageSize);
    }

    public int getHistoryCount(Long userId) {
        return reportMapper.countByUser(userId);
    }

    /**
     * 获取本周起始日期（周一）
     */
    public static LocalDate getCurrentWeekStart() {
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private String getEffectiveModel() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.model");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { /* fallback */ }
        return aiConfig.getModel();
    }

    private String getEffectiveApiKey() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.apiKey");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { /* fallback */ }
        return aiConfig.getApiKey();
    }

    private String getEffectiveApiUrl() {
        try {
            String v = sysConfigService.selectConfigByKey("familymeeting.chat.apiUrl");
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { /* fallback */ }
        return aiConfig.getApiUrl();
    }

    /**
     * 调用 DeepSeek API
     */
    private String callDeepSeek(String prompt) throws IOException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 800);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));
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
            throw new IOException("API 请求被中断", e);
        }

        if (httpResponse.statusCode() != 200) {
            throw new IOException("API 返回错误 " + httpResponse.statusCode() + ": " + httpResponse.body());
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
        throw new IOException("API 返回格式异常");
    }

    /**
     * 解析 AI 生成的周报文本为结构化字段
     */
    private FmWeeklyReport parseReport(String content, Long userId, LocalDate weekStart,
                                        LocalDate weekEnd, int activityCount, boolean isManual) {
        FmWeeklyReport report = new FmWeeklyReport();
        report.setUserId(userId);
        report.setWeekStart(weekStart);
        report.setWeekEnd(weekEnd);
        report.setActivityCount(activityCount);
        report.setIsManual(isManual ? 1 : 0);
        report.setFullContent(content);

        // 简单的关键词提取：匹配 #xxx 格式
        StringBuilder keywords = new StringBuilder("[");
        java.util.regex.Matcher tagMatcher = java.util.regex.Pattern.compile("#(\\S+)").matcher(content);
        boolean first = true;
        while (tagMatcher.find()) {
            if (!first) keywords.append(",");
            keywords.append("\"").append(tagMatcher.group(1)).append("\"");
            first = false;
        }
        keywords.append("]");
        if (keywords.length() > 2) {
            report.setKeywords(keywords.toString());
        }

        // 按段落分割，尝试匹配各段
        String[] lines = content.split("\n");
        StringBuilder currentSection = new StringBuilder();
        String currentLabel = null;

        Map<String, String> sections = new LinkedHashMap<>();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;

            if (trimmed.contains("你关注了什么") || trimmed.contains("关注了什么")) {
                if (currentLabel != null && currentSection.length() > 0) {
                    sections.put(currentLabel, currentSection.toString().trim());
                }
                currentLabel = "concerns";
                currentSection = new StringBuilder();
            } else if (trimmed.contains("你观察到了什么") || trimmed.contains("观察到了什么")) {
                if (currentLabel != null && currentSection.length() > 0) {
                    sections.put(currentLabel, currentSection.toString().trim());
                }
                currentLabel = "observations";
                currentSection = new StringBuilder();
            } else if (trimmed.contains("智能观察") || trimmed.contains("我注意到")) {
                if (currentLabel != null && currentSection.length() > 0) {
                    sections.put(currentLabel, currentSection.toString().trim());
                }
                currentLabel = "insight";
                currentSection = new StringBuilder();
            } else if (trimmed.contains("下周") || trimmed.contains("建议") || trimmed.contains("试试")) {
                if (currentLabel != null && currentSection.length() > 0) {
                    sections.put(currentLabel, currentSection.toString().trim());
                }
                currentLabel = "tip";
                currentSection = new StringBuilder();
            } else if (currentLabel != null) {
                currentSection.append(trimmed).append("\n");
            }
        }
        if (currentLabel != null && currentSection.length() > 0) {
            sections.put(currentLabel, currentSection.toString().trim());
        }

        report.setConcernsSummary(sections.getOrDefault("concerns", null));
        report.setObservationsSummary(sections.getOrDefault("observations", null));
        report.setAiInsight(sections.getOrDefault("insight", null));
        report.setWeeklyTip(sections.getOrDefault("tip", null));

        return report;
    }
}
