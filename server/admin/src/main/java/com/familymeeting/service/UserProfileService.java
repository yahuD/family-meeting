package com.familymeeting.service;

import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.AiUserProfile;
import com.familymeeting.web.domain.FmChildProfile;
import com.familymeeting.web.mapper.AiUserProfileMapper;
import com.familymeeting.web.mapper.FmChildProfileMapper;
import com.familymeeting.web.model.ChatStreamRequest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * AI 用户画像服务
 *
 * 职责：
 * 1. 为 system prompt 提供画像段落
 * 2. 异步从对话中提取并增量合并用户画像
 * 3. 提供画像 CRUD
 *
 * @author familymeeting
 */
@Service
public class UserProfileService {

    private static final Logger log = LoggerFactory.getLogger(UserProfileService.class);

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private AiUserProfileMapper profileMapper;

    @Autowired
    private FmChildProfileMapper childProfileMapper;

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private ISysConfigService sysConfigService;

    // ── System Prompt 集成 ──

    /**
     * 构建用户画像的系统提示词段落。
     * 若无有效画像数据则返回 null。
     */
    public String buildProfilePromptSection(Long userId) {
        AiUserProfile profile = profileMapper.findByUserId(userId);
        if (profile == null || profile.getProfileJson() == null
                || profile.getProfileJson().equals("{}")) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(profile.getProfileJson());
            if (isEmptyProfile(root)) return null;

            StringBuilder sb = new StringBuilder();
            sb.append("\n\n# 用户画像（基于历史对话自动提取）\n");
            sb.append("以下是此前对话中了解到的用户信息，请在回应时参考这些信息提供更个性化的建议：\n");

            appendChildren(sb, root);
            appendArrayField(sb, root, "parentingConcerns", "育儿关注点");
            appendStringField(sb, root, "familyStructure", "家庭结构");
            appendStringField(sb, root, "communicationStyle", "沟通风格偏好");
            appendStringField(sb, root, "parentingValues", "养育价值观");
            appendParentingStyle(sb, root);
            appendStringField(sb, root, "interactionSummary", "近期互动摘要");

            return sb.toString();
        } catch (Exception e) {
            log.warn("构建画像 prompt 段落失败: userId={}", userId, e);
            return null;
        }
    }

    // ── 异步画像提取 ──

    /**
     * 从一次对话交流中提取用户信息，增量合并到画像中。
     * 异步执行，不阻塞对话回复。
     */
    @Async
    public void extractAndMergeProfile(Long userId, String userMessage, String aiResponse,
                                        ChatStreamRequest.ChildContext childContext) {
        try {
            AiUserProfile existing = profileMapper.findByUserId(userId);
            String existingJson = (existing != null && existing.getProfileJson() != null)
                    ? existing.getProfileJson() : "{}";

            String extractionPrompt = buildExtractionPrompt(userId, existingJson, userMessage,
                    aiResponse, childContext);

            String extractedJson;
            try {
                extractedJson = callDeepSeekForExtraction(extractionPrompt);
            } catch (Exception apiEx) {
                log.warn("画像提取 API 调用失败: userId={}: {}", userId, apiEx.getMessage());
                recordExtractStatus(userId, "api_error", apiEx.getMessage());
                return;
            }

            if (extractedJson == null || extractedJson.isEmpty() || extractedJson.equals("{}")) {
                log.debug("本次对话未提取到新画像信息: userId={}", userId);
                recordExtractStatus(userId, "empty", null);
                return;
            }

            // 校验提取结果是否为合法 JSON，防止截断/格式错误导致后续合并失败
            if (!isValidJson(extractedJson)) {
                log.warn("画像提取结果不是合法JSON，跳过合并 | userId={} | rawContent={}", userId, extractedJson);
                recordExtractStatus(userId, "invalid_json", extractedJson);
                return;
            }

            String mergedJson = mergeJson(existingJson, extractedJson);
            persistMergedProfile(userId, existing, mergedJson);
            recordExtractStatus(userId, "success", null);
        } catch (Exception e) {
            log.error("画像提取失败: userId={}: {}", userId, e.getMessage());
            recordExtractStatus(userId, "error", e.getMessage());
        }
    }

    /** 提取状态落库（success/empty/invalid_json/api_error/error），失败本身不再抛出 */
    private void recordExtractStatus(Long userId, String status, String error) {
        try {
            String abbrev = (error == null) ? null : (error.length() <= 500 ? error : error.substring(0, 500));
            profileMapper.upsertExtractStatus(userId, status, abbrev);
        } catch (Exception e) {
            log.warn("画像提取状态写入失败（忽略）: userId={}, status={}, cause={}", userId, status, e.getMessage());
        }
    }

    // ── CRUD ──

    public AiUserProfile getProfile(Long userId) {
        return profileMapper.findByUserId(userId);
    }

    /**
     * 将外部来源（如自助测评）的画像片段写入用户画像。
     * 片段的顶层键整体替换旧值（外部数据是权威来源，深合并的数组并集语义
     * 会让复测后新旧 traits 混杂），其余画像键保留。
     * 同步执行，保证调用返回后画像立即生效。
     */
    public void mergeExternalProfile(Long userId, String fragmentJson) {
        if (fragmentJson == null || !isValidJson(fragmentJson)) {
            log.warn("外部画像片段不是合法JSON，跳过合并 | userId={} | fragment={}", userId, fragmentJson);
            return;
        }
        try {
            JsonNode fragment = objectMapper.readTree(fragmentJson);
            if (!fragment.isObject() || fragment.isEmpty()) return;

            AiUserProfile existing = profileMapper.findByUserId(userId);
            String existingJson = (existing != null && existing.getProfileJson() != null)
                    ? existing.getProfileJson() : "{}";
            JsonNode existingRoot = objectMapper.readTree(existingJson);
            ObjectNode result = existingRoot.isObject()
                    ? (ObjectNode) existingRoot : objectMapper.createObjectNode();

            Map<String, Object> fragmentMap = objectMapper.convertValue(fragment, Map.class);
            for (String field : fragmentMap.keySet()) {
                result.set(field, fragment.get(field));
            }
            persistMergedProfile(userId, existing, objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            log.error("外部画像片段合并失败: userId={}: {}", userId, e.getMessage());
        }
    }

    // ── Private helpers ──

    private void persistMergedProfile(Long userId, AiUserProfile existing, String mergedJson) {
        if (existing == null) {
            AiUserProfile newProfile = new AiUserProfile();
            newProfile.setUserId(userId);
            newProfile.setProfileJson(mergedJson);
            newProfile.setVersion(1);
            profileMapper.insert(newProfile);
            log.info("创建用户画像: userId={}", userId);
        } else {
            existing.setProfileJson(mergedJson);
            existing.setVersion(existing.getVersion() == null ? 1 : existing.getVersion() + 1);
            profileMapper.update(existing);
            log.info("更新用户画像: userId={}, version={}", userId, existing.getVersion());
        }
    }

    private boolean isEmptyProfile(JsonNode root) {
        if (root.isEmpty()) return true;
        // 检查关键字段是否都有有效值
        String[] keys = {"children", "parentingConcerns", "familyStructure",
                "communicationStyle", "parentingValues", "interactionSummary", "parentingStyle"};
        for (String key : keys) {
            JsonNode val = root.get(key);
            if (val == null || val.isNull()) continue;
            if (val.isArray() && val.size() == 0) continue;
            if (val.isObject() && val.isEmpty()) continue;
            if (val.isTextual() && !val.asText().isEmpty()) return false;
            if (val.isArray() && val.size() > 0) return false;
            if (val.isObject() && val.size() > 0) return false;
        }
        return true;
    }

    private void appendChildren(StringBuilder sb, JsonNode root) {
        JsonNode children = root.get("children");
        if (children == null || children.isNull() || children.isEmpty() || !children.isObject()) return;

        sb.append("- **孩子信息**：\n");
        Map<String, Object> childrenMap = objectMapper.convertValue(children, Map.class);
        for (Map.Entry<String, Object> entry : childrenMap.entrySet()) {
            String childName = entry.getKey();
            JsonNode info = objectMapper.valueToTree(entry.getValue());
            if (info == null || info.isNull()) continue;

            List<String> parts = new ArrayList<>();
            if (info.has("age") && !info.get("age").isNull())
                parts.add(info.get("age").asText() + "岁");
            if (info.has("grade") && !info.get("grade").isNull())
                parts.add(info.get("grade").asText());
            if (info.has("gender") && !info.get("gender").isNull()) {
                String g = info.get("gender").asText();
                parts.add(g.equals("boy") ? "男孩" : g.equals("girl") ? "女孩" : g);
            }
            if (info.has("personality") && info.get("personality").isArray()) {
                List<String> traits = new ArrayList<>();
                for (JsonNode t : info.get("personality")) {
                    if (!t.isNull()) traits.add(t.asText());
                }
                if (!traits.isEmpty()) parts.add("性格：" + String.join("、", traits));
            }
            sb.append("  - ").append(childName).append("：").append(String.join("，", parts)).append("\n");
        }
    }

    private void appendArrayField(StringBuilder sb, JsonNode root, String key, String label) {
        JsonNode arr = root.get(key);
        if (arr == null || !arr.isArray() || arr.size() == 0) return;
        List<String> items = new ArrayList<>();
        for (JsonNode item : arr) {
            if (!item.isNull()) items.add(item.asText());
        }
        if (!items.isEmpty()) {
            sb.append("- **").append(label).append("**：").append(String.join("、", items)).append("\n");
        }
    }

    private void appendStringField(StringBuilder sb, JsonNode root, String key, String label) {
        JsonNode val = root.get(key);
        if (val == null || val.isNull() || val.asText().isEmpty()) return;
        sb.append("- **").append(label).append("**：").append(val.asText()).append("\n");
    }

    private static final Map<String, String> STYLE_ACADEMIC_NAMES = Map.of(
            "authoritative", "权威型",
            "authoritarian", "专制型",
            "permissive", "放任型",
            "uninvolved", "忽视型",
            "mixed", "混合型");

    private void appendParentingStyle(StringBuilder sb, JsonNode root) {
        JsonNode ps = root.get("parentingStyle");
        if (ps == null || ps.isNull() || !ps.isObject() || ps.isEmpty()) return;
        String primary = textOrEmpty(ps, "primary");
        if (primary.isEmpty()) return;

        sb.append("- **家长教养风格（来自自测）**：主导：").append(styleDisplay(ps, "primaryLabel", primary));
        String secondary = textOrEmpty(ps, "secondary");
        if (!secondary.isEmpty()) {
            sb.append("；次要：").append(styleDisplay(ps, "secondaryLabel", secondary));
        }
        JsonNode traits = ps.get("traits");
        if (traits != null && traits.isArray() && traits.size() > 0) {
            List<String> items = new ArrayList<>();
            for (JsonNode t : traits) {
                if (!t.isNull() && !t.asText().isEmpty()) items.add(t.asText());
            }
            if (!items.isEmpty()) sb.append("；特质：").append(String.join("、", items));
        }
        sb.append("。请让沟通建议贴合该风格的优势表达习惯，温和提示常见盲区，避免说教式否定家长的风格。\n");
    }

    private String styleDisplay(JsonNode ps, String labelKey, String code) {
        String label = textOrEmpty(ps, labelKey);
        String academic = STYLE_ACADEMIC_NAMES.getOrDefault(code, code);
        return label.isEmpty() ? academic : label + "（" + academic + "）";
    }

    private String textOrEmpty(JsonNode node, String key) {
        JsonNode v = node.get(key);
        return (v == null || v.isNull()) ? "" : v.asText();
    }

    /**
     * 构建给 LLM 的提取提示词。
     * 包含已有画像、用户设置的孩子资料和本次对话内容，要求只提取新信息。
     */
    private String buildExtractionPrompt(Long userId, String existingJson, String userMessage,
                                          String aiResponse, ChatStreamRequest.ChildContext childContext) {
        StringBuilder sb = new StringBuilder();
        sb.append("# 任务\n");
        sb.append("你是一个用户画像分析助手。根据以下对话内容，提取家长用户的关键信息。\n");
        sb.append("以 JSON 格式返回。不要包含任何解释或 markdown 标记。\n\n");

        sb.append("# 当前讨论的孩子\n");
        if (childContext != null && childContext.getName() != null) {
            sb.append("名称：").append(childContext.getName()).append("\n");
            if (childContext.getAge() != null) sb.append("年龄：").append(childContext.getAge()).append("\n");
            if (childContext.getGender() != null) sb.append("性别：").append(childContext.getGender()).append("\n");
            sb.append("（以上信息来自用户手动选择，可作为已知信息）\n");
        } else {
            sb.append("通用模式（未指定具体孩子）\n");
        }

        // 用户引导/资料页设置过的孩子——children key 的合法名字来源，也能兜底年龄性别
        try {
            List<FmChildProfile> knownChildren = childProfileMapper.findByUserId(userId);
            if (knownChildren != null && !knownChildren.isEmpty()) {
                sb.append("\n# 已知孩子（来自用户设置）\n");
                for (FmChildProfile cp : knownChildren) {
                    sb.append("- ").append(cp.getName());
                    if (cp.getAge() != null) sb.append("，").append(cp.getAge()).append("岁");
                    if (cp.getGender() != null && !cp.getGender().isEmpty()) sb.append("，").append(cp.getGender());
                    sb.append("\n");
                }
                sb.append("（对话中涉及这些孩子时，用上面的名字作为 children 的 key；年龄/性别缺失时可由此补齐）\n");
            }
        } catch (Exception e) {
            log.warn("查询已知孩子资料失败（跳过注入）: userId={}, cause={}", userId, e.getMessage());
        }

        sb.append("\n# 已有画像\n");
        sb.append(existingJson).append("\n\n");

        sb.append("# 本次对话\n");
        sb.append("家长: ").append(truncate(userMessage, 500)).append("\n");
        sb.append("顾问: ").append(truncate(aiResponse, 1000)).append("\n\n");

        sb.append("# 输出格式\n");
        sb.append("{\n");
        sb.append("  \"children\": { \"孩子名\": { \"age\": 数字或null, \"grade\": \"年级或null\", \"gender\": \"boy/girl/null\", \"personality\": [\"特质1\"] } },\n");
        sb.append("  \"parentingConcerns\": [\"关注点1\"],\n");
        sb.append("  \"familyStructure\": \"家庭结构或null\",\n");
        sb.append("  \"communicationStyle\": \"沟通风格标签或null\",\n");
        sb.append("  \"parentingValues\": \"价值观描述或null\",\n");
        sb.append("  \"interactionSummary\": \"本次互动简要总结或null\"\n");
        sb.append("}\n\n");

        sb.append("# 规则\n");
        sb.append("- 只提取对话中明确出现或强烈暗示的信息，不要编造\n");
        sb.append("- 已有画像中已存在的字段如果本次对话未涉及，输出 null（不要覆盖已有数据）\n");
        sb.append("- 对于数组字段（如 parentingConcerns），只输出本次新发现的关注点\n");
        sb.append("- children 字段按孩子名索引，如涉及多个孩子请分别记录\n");
        sb.append("- 【重要】children 的 key 按此优先级取名：\"当前讨论的孩子\"名称 → \"已知孩子\"列表中的名字 → 家长对话中提到的名字/昵称（如\"大宝\"\"朵朵\"）。" +
                "若对话明确涉及孩子但完全无法得知名字，用\"未命名孩子\"作 key 并照常记录年龄/性格等信息——" +
                "只有在有名字可用时才禁止用\"孩子\"\"宝宝\"泛称；绝不因缺少名字而整个丢弃 children 信息\n");
        sb.append("- 如果对话中没有可提取的任何新信息，返回 {}\n");

        return sb.toString();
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
     * 调用 DeepSeek API 进行信息提取。
     */
    private String callDeepSeekForExtraction(String prompt) throws IOException {
        String systemPrompt = "你是一个信息提取助手。只输出 JSON，不要加任何解释或 markdown 格式。";

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);
        requestBody.put("temperature", 0.3);
        requestBody.put("max_tokens", 1500);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", prompt)
        ));

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(getEffectiveApiUrl()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("画像提取 API 请求被中断");
        }

        if (response.statusCode() != 200) {
            String body = response.body();
            throw new IOException("HTTP " + response.statusCode() + ": "
                    + (body != null && body.length() > 300 ? body.substring(0, 300) : body));
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode choices = root.get("choices");
        if (choices != null && choices.size() > 0) {
            String content = choices.get(0).get("message").get("content").asText();
            content = content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            log.info("画像提取原始结果: {}", content);
            return content;
        }
        throw new IOException("画像提取 API 返回格式异常（无 choices）");
    }

    /**
     * JSON 深合并：现有画像与本次提取结果合并。
     * - 标量字段：新值非 null 时覆盖
     * - 数组字段：去重合并
     * - 对象字段（如 children）：递归合并
     * - null / 空对象：不覆盖已有数据
     */
    private String mergeJson(String existingJson, String extractedJson) {
        try {
            JsonNode existing = objectMapper.readTree(existingJson);
            JsonNode extracted = objectMapper.readTree(extractedJson);
            JsonNode merged = deepMerge(existing, extracted);
            return objectMapper.writeValueAsString(merged);
        } catch (Exception e) {
            log.warn("JSON 合并失败，直接使用提取结果", e);
            return extractedJson;
        }
    }

    private JsonNode deepMerge(JsonNode base, JsonNode overlay) {
        if (overlay == null || overlay.isNull() || overlay.isEmpty()) return base;
        if (base == null || base.isNull() || base.isEmpty()) return overlay;
        if (!base.isObject() || !overlay.isObject()) return overlay;

        // 转为 Map 遍历字段名（tools.jackson 的 ObjectNode 不提供 fields()/fieldNames()）
        Map<String, Object> baseMap = objectMapper.convertValue(base, Map.class);
        Map<String, Object> overlayMap = objectMapper.convertValue(overlay, Map.class);
        ObjectNode result = objectMapper.createObjectNode();
        Set<String> allFields = new LinkedHashSet<>();
        allFields.addAll(baseMap.keySet());
        allFields.addAll(overlayMap.keySet());

        for (String field : allFields) {
            JsonNode baseVal = base.get(field);
            JsonNode overlayVal = overlay.get(field);

            if (overlayVal == null || overlayVal.isNull()) {
                if (baseVal != null) result.set(field, baseVal);
            } else if (overlayVal.isArray() && baseVal != null && baseVal.isArray()) {
                ArrayNode merged = objectMapper.createArrayNode();
                Set<String> seen = new LinkedHashSet<>();
                for (JsonNode n : baseVal) {
                    String s = n.asText();
                    if (seen.add(s)) merged.add(s);
                }
                for (JsonNode n : overlayVal) {
                    String s = n.asText();
                    if (seen.add(s)) merged.add(s);
                }
                result.set(field, merged);
            } else if (overlayVal.isObject() && baseVal != null && baseVal.isObject()) {
                result.set(field, deepMerge(baseVal, overlayVal));
            } else {
                result.set(field, overlayVal);
            }
        }
        return result;
    }

    /** 快速校验字符串是否为合法 JSON */
    private boolean isValidJson(String json) {
        try {
            objectMapper.readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen) + "...";
    }
}
