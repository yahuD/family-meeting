package com.familymeeting.service;

import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.domain.FmMicroAction;
import com.familymeeting.web.domain.FmScenarioRecord;
import com.familymeeting.web.mapper.FmMicroActionMapper;
import com.familymeeting.web.mapper.FmScenarioRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 「今晚行动」微行动闭环服务（PRD: docs/parent-type/action-loop-prd.md v1.1）
 *
 * 职责：
 * 1. 训练反馈生成后落一条行动记录（microAction 快照）
 * 2. 次日打卡（两选一 + 可选一句话），missed 查询时派生不落库
 * 3. 近 7 天行为事实 → 注入场景反馈 prompt（断点 2：数据飞轮）
 *
 * 合规红线（PRD §6.4）：对外文案禁用"打卡/任务/成就/坚持"；missed 不做惩罚文案。
 *
 * @author familymeeting
 */
@Service
@Transactional
public class MicroActionService {

    private static final Logger log = LoggerFactory.getLogger(MicroActionService.class);

    public static final String CONFIG_KEY_ENABLED = "familymeeting.microAction.enabled";
    public static final String CONFIG_KEY_RADAR_ACTION_SOURCE = "familymeeting.radar.actionConversion";

    private static final Set<String> CHECKIN_STATUS = Set.of("done", "not_done");
    private static final Set<String> REACTIONS = Set.of("effective", "not_effective");
    private static final int NOTE_MAX = 200;
    private static final int ACTION_TEXT_MAX = 200;

    private static final Map<String, String> CATEGORY_LABELS = Map.of(
            "emotion", "情绪冲突", "rule", "规则执行", "study", "学习习惯",
            "habit", "生活习惯", "social", "社交冲突", "independence", "自主独立");

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MD_FMT = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private FmMicroActionMapper microActionMapper;

    @Autowired
    private ISysConfigService sysConfigService;

    /** 总开关：缺省/读取异常视为开启（与 sys_config 默认值 true 一致，回滚时显式置 false） */
    public boolean isEnabled() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_ENABLED);
            return v == null || v.isEmpty() || !"false".equalsIgnoreCase(v.trim());
        } catch (Exception e) {
            log.warn("读取微行动开关失败，默认开启", e);
            return true;
        }
    }

    /**
     * 训练反馈成功后创建行动记录。失败只记日志、返回 null——绝不影响训练主流程（PRD Story 1）。
     *
     * @param microActionText AI 反馈中的 microAction（已 30 字内，仍做长度防御）
     */
    public Map<String, Object> createFromFeedback(Long userId, FmScenarioRecord record, String microActionText) {
        if (!isEnabled()) {
            return null;
        }
        if (microActionText == null || microActionText.trim().isEmpty()) {
            return null;
        }
        try {
            String text = microActionText.trim();
            if (text.length() > ACTION_TEXT_MAX) {
                text = text.substring(0, ACTION_TEXT_MAX);
            }
            FmMicroAction action = new FmMicroAction();
            action.setUserId(userId);
            action.setScenarioRecordId(record.getId());
            action.setScenarioId(record.getScenarioId());
            action.setScenarioCategory(record.getScenarioCategory());
            action.setActionText(text);
            action.setActionSource("scenario");
            microActionMapper.insert(action);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", action.getId());
            result.put("actionText", text);
            return result;
        } catch (Exception e) {
            log.warn("微行动创建失败（忽略，不影响训练主流程）: userId={}, recordId={}",
                    userId, record.getId(), e);
            return null;
        }
    }

    /**
     * 今日行动 + 昨日待回一下（首页行动卡与打卡弹层数据源）。
     */
    public Map<String, Object> getPendingView(Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enabled", isEnabled());
        result.put("todayActions", Collections.emptyList());
        result.put("yesterdayUncheckin", Collections.emptyList());
        if (!Boolean.TRUE.equals(result.get("enabled"))) {
            return result;
        }

        LocalDate today = LocalDate.now();
        String since = today.minusDays(1).atStartOfDay().format(DATETIME_FMT);
        List<Map<String, Object>> rows = microActionMapper.findSinceWithScenarioTitle(userId, since);

        List<Map<String, Object>> todayActions = new ArrayList<>();
        List<Map<String, Object>> yesterdayUncheckin = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            LocalDate day = toLocalDateTime(row.get("created_at")).toLocalDate();
            Map<String, Object> item = toItem(row);
            if (today.equals(day)) {
                todayActions.add(item);
            } else if ("pending".equals(row.get("status"))) {
                yesterdayUncheckin.add(item);
            }
        }
        // 今日多条时优先展示最新（首页卡一次只显 1 条，昨日待打卡优先于今日——由前端决定顺序）
        result.put("todayActions", todayActions);
        result.put("yesterdayUncheckin", yesterdayUncheckin);
        return result;
    }

    /**
     * 提交"试过了吗"。
     *
     * @throws IllegalArgumentException 参数越界（400 语义）
     * @throws IllegalStateException    已反馈过（40901 语义，Controller 映射）
     * @throws RuntimeException         记录不存在或无权操作
     */
    public Map<String, Object> checkin(Long userId, Long id, String status, String reaction, String note) {
        if (status == null || !CHECKIN_STATUS.contains(status)) {
            throw new IllegalArgumentException("status 无效，仅接受 done / not_done");
        }
        String trimmedNote = note != null ? note.trim() : null;
        if (trimmedNote != null && trimmedNote.isEmpty()) {
            trimmedNote = null;
        }
        if (trimmedNote != null && trimmedNote.length() > NOTE_MAX) {
            throw new IllegalArgumentException("一句话不能超过 " + NOTE_MAX + " 字");
        }
        String finalReaction = null;
        if ("done".equals(status)) {
            if (reaction == null || !REACTIONS.contains(reaction)) {
                throw new IllegalArgumentException("做了时必须选择反应 effective / not_effective");
            }
            finalReaction = reaction;
        }
        // not_done 不追问反应与原因——不制造愧疚（PRD Story 2）

        Map<String, Object> own = microActionMapper.findOwnStatus(id, userId);
        if (own == null) {
            throw new RuntimeException("行动记录不存在或无权操作");
        }
        int rows = microActionMapper.checkin(id, userId, status, finalReaction, trimmedNote);
        if (rows == 0) {
            throw new IllegalStateException("已反馈过");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("ok", true);
        result.put("trajectory", getTrajectory(userId, 7));
        return result;
    }

    /**
     * 最近 N 天行为轨迹（days ∈ {3,7}）。missed = pending 且日期 < 今天，查询时派生。
     */
    public Map<String, Object> getTrajectory(Long userId, int days) {
        if (days != 3 && days != 7) {
            throw new IllegalArgumentException("days 仅支持 3 或 7");
        }
        LocalDate today = LocalDate.now();
        String since = today.minusDays(days - 1L).atStartOfDay().format(DATETIME_FMT);
        List<Map<String, Object>> rows = microActionMapper.findSinceWithScenarioTitle(userId, since);

        // 按日期分桶（同日多条取"最强"状态：done > not_done > missed/pending）
        Map<LocalDate, Map<String, Object>> byDate = new HashMap<>();
        for (Map<String, Object> row : rows) {
            LocalDate day = toLocalDateTime(row.get("created_at")).toLocalDate();
            byDate.put(day, mergeDay(byDate.get(day), row));
        }

        List<Map<String, Object>> dayList = new ArrayList<>();
        int doneCount = 0;
        int totalCount = 0;
        for (int i = 0; i < days; i++) {
            LocalDate day = today.minusDays(days - 1L - i);
            Map<String, Object> bucket = byDate.get(day);
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("date", day.format(DATE_FMT));
            if (bucket == null) {
                d.put("state", "empty");
            } else {
                String state = (String) bucket.get("state");
                d.put("state", state);
                d.put("reaction", bucket.get("reaction"));
                d.put("category", bucket.get("category"));
                if (!"pending".equals(state)) {
                    totalCount++;
                    if ("done".equals(state)) doneCount++;
                }
            }
            dayList.add(d);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", dayList);
        result.put("doneCount", doneCount);
        result.put("totalCount", totalCount);
        result.put("streakDone", computeStreakDone(today, byDate, rows));
        return result;
    }

    /**
     * 断点 2：近 7 天已打卡行为事实注入主反馈 prompt（PRD §5.2）。
     * 只注入 submitChoice 实时路径；what-if/perspective 跨用户缓存严禁注入本数据。
     * 任何异常返回 null → 调用方省略本段，绝不阻塞反馈生成。
     */
    public String buildRecentBehaviorSection(Long userId) {
        try {
            if (!isEnabled()) {
                return null;
            }
            String since = LocalDate.now().minusDays(6).atStartOfDay().format(DATETIME_FMT);
            List<Map<String, Object>> rows = microActionMapper.findSinceWithScenarioTitle(userId, since);

            List<String> lines = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                if ("pending".equals(row.get("status"))) {
                    continue;
                }
                if (lines.size() >= 5) {
                    break;
                }
                LocalDate day = toLocalDateTime(row.get("created_at")).toLocalDate();
                String category = CATEGORY_LABELS.getOrDefault((String) row.get("scenario_category"),
                        (String) row.get("scenario_category"));
                String action = abbreviate((String) row.get("action_text"), 40);
                String outcome;
                if ("not_done".equals(row.get("status"))) {
                    outcome = "没做";
                } else {
                    outcome = "effective".equals(row.get("reaction")) ? "做了，反应=顺" : "做了，反应=不顺";
                }
                lines.add("- " + day.format(MD_FMT) + " " + category + "：「" + action + "」→ " + outcome);
            }
            if (lines.isEmpty()) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("\n\n【近 7 天行动（用户自报事实，非推断）】\n");
            sb.append(String.join("\n", lines)).append("\n");
            sb.append("规则：若当前场景与上述同类别——做过且顺，analysis 先肯定该具体话术再深化；")
              .append("做过但不顺，换一个不同机制而不是重复建议；没做，不评判不自责化（禁用\"懒/坚持不够\"）。")
              .append("无数据时省略本段。只引用列出的事实。");
            return sb.toString();
        } catch (Exception e) {
            log.warn("近 7 天行为注入段构建失败，降级为无行为反馈: userId={}", userId, e);
            return null;
        }
    }

    /** 雷达"行动转化"是否切换为真实打卡数据源（配置 checkin_first；默认/异常 = tried） */
    public boolean isRadarCheckinFirst() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_RADAR_ACTION_SOURCE);
            return v != null && "checkin_first".equalsIgnoreCase(v.trim());
        } catch (Exception e) {
            log.warn("读取雷达行动转化配置失败，回退 tried", e);
            return false;
        }
    }

    /**
     * checkin_first 模式（PRD §7.4）：近 28 天 done ÷（done+not_done+missed）× 10。
     * missed = pending 且行动日 < 今天。分母为 0 返回 null，调用方回退 tried 公式。
     */
    public Double computeCheckinFirstConversion(Long userId) {
        try {
            String since = LocalDate.now().minusDays(27).atStartOfDay().format(DATETIME_FMT);
            List<Map<String, Object>> rows = microActionMapper.findSinceWithScenarioTitle(userId, since);
            LocalDate today = LocalDate.now();
            int done = 0;
            int denom = 0;
            for (Map<String, Object> row : rows) {
                String status = (String) row.get("status");
                if ("done".equals(status)) {
                    done++;
                    denom++;
                } else if ("not_done".equals(status)) {
                    denom++;
                } else if ("pending".equals(status)
                        && toLocalDateTime(row.get("created_at")).toLocalDate().isBefore(today)) {
                    denom++;
                }
            }
            if (denom == 0) {
                return null;
            }
            return Math.min(10.0, (double) done / denom * 10);
        } catch (Exception e) {
            log.warn("雷达 checkin_first 计算失败，回退 tried: userId={}", userId, e);
            return null;
        }
    }

    // ── 私有 ──

    /** 同日多条合并：done(顺) > done(不顺) > not_done > pending/missed */
    private Map<String, Object> mergeDay(Map<String, Object> current, Map<String, Object> row) {
        String status = (String) row.get("status");
        LocalDate today = LocalDate.now();
        LocalDate day = toLocalDateTime(row.get("created_at")).toLocalDate();
        String state;
        if ("pending".equals(status)) {
            state = day.isBefore(today) ? "missed" : "pending";
        } else {
            state = status;
        }
        int rank = stateRank(state);
        if (current != null && (int) current.get("rank") >= rank) {
            return current;
        }
        Map<String, Object> merged = new HashMap<>();
        merged.put("state", state);
        merged.put("reaction", row.get("reaction"));
        merged.put("category", row.get("scenario_category"));
        merged.put("rank", rank);
        return merged;
    }

    private int stateRank(String state) {
        switch (state) {
            case "done": return 3;
            case "not_done": return 2;
            case "missed": return 1;
            default: return 0;
        }
    }

    /** 截至今日的连续 done 自然日数（今日尚无 done 则从昨日起算） */
    private int computeStreakDone(LocalDate today, Map<LocalDate, Map<String, Object>> byDate,
                                  List<Map<String, Object>> rows) {
        LocalDate cursor = today;
        if (!hasDoneOn(byDate, today)) {
            cursor = today.minusDays(1);
        }
        int streak = 0;
        while (hasDoneOn(byDate, cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private boolean hasDoneOn(Map<LocalDate, Map<String, Object>> byDate, LocalDate day) {
        Map<String, Object> bucket = byDate.get(day);
        return bucket != null && "done".equals(bucket.get("state"));
    }

    private Map<String, Object> toItem(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", row.get("id"));
        item.put("actionText", row.get("action_text"));
        item.put("scenarioTitle", row.get("scenario_title"));
        item.put("scenarioCategory", row.get("scenario_category"));
        item.put("status", row.get("status"));
        item.put("createdAt", toLocalDateTime(row.get("created_at")).format(DATETIME_FMT));
        return item;
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof LocalDateTime) {
            return (LocalDateTime) value;
        }
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toLocalDateTime();
        }
        if (value instanceof java.util.Date) {
            return LocalDateTime.ofInstant(((java.util.Date) value).toInstant(),
                    java.time.ZoneId.systemDefault());
        }
        if (value != null) {
            return LocalDateTime.parse(value.toString().replace(" ", "T"));
        }
        throw new IllegalArgumentException("created_at 无法解析: " + value);
    }

    private String abbreviate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "…";
    }
}
