package com.familymeeting.service;

import com.familymeeting.web.domain.FmChildProfile;
import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.AiUserProfileMapper;
import com.familymeeting.web.mapper.FmAssessmentResultMapper;
import com.familymeeting.web.mapper.FmChildObservationMapper;
import com.familymeeting.web.mapper.FmChildProfileMapper;
import com.familymeeting.web.mapper.FmConversationMapper;
import com.familymeeting.web.mapper.FmMessageFeedbackMapper;
import com.familymeeting.web.mapper.FmMessageMapper;
import com.familymeeting.web.mapper.FmMessageObservationRefMapper;
import com.familymeeting.web.mapper.FmSavedInsightMapper;
import com.familymeeting.web.mapper.FmMatchRecordMapper;
import com.familymeeting.web.mapper.FmScenarioRecordMapper;
import com.familymeeting.web.mapper.FmStrategyCollectionMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.mapper.FmWeeklyReportMapper;
import com.familymeeting.web.model.ChildProfileRequest;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.familymeeting.web.domain.FmAssessmentResult;
import com.familymeeting.web.domain.FmMatchRecord;
import com.familymeeting.web.domain.FmScenarioRecord;
import com.familymeeting.web.domain.FmStrategyCollection;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户资料服务（聚合用户信息 + 孩子列表）
 *
 * @author familymeeting
 */
@Service
public class ProfileService {

    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String ASSESSMENT_TYPE = "parenting_style";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private FmChildProfileMapper childProfileMapper;

    @Autowired
    private FmConversationMapper conversationMapper;

    @Autowired
    private FmMessageMapper messageMapper;

    @Autowired
    private FmSavedInsightMapper savedInsightMapper;

    @Autowired
    private FmChildObservationMapper childObservationMapper;

    @Autowired
    private FmWeeklyReportMapper weeklyReportMapper;

    @Autowired
    private FmScenarioRecordMapper scenarioRecordMapper;

    @Autowired
    private FmStrategyCollectionMapper strategyCollectionMapper;

    @Autowired
    private FmMatchRecordMapper matchRecordMapper;

    @Autowired
    private com.familymeeting.web.mapper.FmMicroActionMapper microActionMapper;

    @Autowired
    private com.familymeeting.web.mapper.FmUserEventMapper userEventMapper;

    @Autowired
    private FmMessageFeedbackMapper messageFeedbackMapper;

    @Autowired
    private FmMessageObservationRefMapper messageObservationRefMapper;

    @Autowired
    private AiUserProfileMapper aiUserProfileMapper;

    @Autowired
    private FmAssessmentResultMapper assessmentResultMapper;

    @Autowired
    private MicroActionService microActionService;

    /**
     * 获取用户完整资料（用户信息 + 孩子列表）
     */
    public Map<String, Object> getUserProfile(Long userId) {
        FmUser user = userMapper.findById(userId);
        List<FmChildProfile> children = childProfileMapper.findByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("children", children);

        // 开放平台绑定后，unionid 为空的老用户需要重新登录以补全 unionid
        if (user.getUnionid() == null || user.getUnionid().isEmpty()) {
            result.put("needsUnionidUpdate", true);
        }

        // 超过一天未登录，提示需要刷新登录状态（也会顺带更新 last_login_at）
        if (user.getLastLoginAt() == null
                || java.time.Duration.between(user.getLastLoginAt(), java.time.LocalDateTime.now()).toDays() >= 1) {
            result.put("needsLoginDateUpdate", true);
        }

        return result;
    }

    /**
     * 更新用户资料
     */
    public FmUser updateProfile(Long userId, String nickname, String avatarUrl) {
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }
        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        userMapper.update(user);
        return user;
    }

    /**
     * 添加孩子资料
     */
    public FmChildProfile addChildProfile(Long userId, ChildProfileRequest request) {
        FmChildProfile profile = new FmChildProfile();
        profile.setUserId(userId);
        profile.setName(request.getName());
        profile.setAge(request.getAge() != null ? request.getAge() : 0);
        profile.setGender(request.getGender());
        profile.setAvatar(request.getAvatar() != null ? request.getAvatar() : "👦");
        childProfileMapper.insert(profile);
        return profile;
    }

    /**
     * 更新孩子资料
     */
    public FmChildProfile updateChildProfile(Long childId, Long userId, ChildProfileRequest request) {
        FmChildProfile profile = childProfileMapper.findById(childId);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return null;
        }
        profile.setName(request.getName());
        profile.setAge(request.getAge() != null ? request.getAge() : profile.getAge());
        profile.setGender(request.getGender());
        if (request.getAvatar() != null) {
            profile.setAvatar(request.getAvatar());
        }
        childProfileMapper.update(profile);
        return profile;
    }

    /**
     * 删除孩子资料
     */
    public boolean deleteChildProfile(Long childId, Long userId) {
        FmChildProfile profile = childProfileMapper.findById(childId);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return false;
        }
        return childProfileMapper.delete(childId) > 0;
    }

    // ── 管理端方法 ──

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("created_at", "updated_at");
    private static final Set<String> ALLOWED_SORT_ORDERS = Set.of("ASC", "DESC");

    /**
     * 获取所有小程序用户列表（管理端）
     */
    public PageInfo<FmUser> listAllUsers(int page, int pageSize, String sortField, String sortOrder, String appSource, Integer wxReviewFlag, String unionid) {
        if (sortField == null || !ALLOWED_SORT_FIELDS.contains(sortField)) {
            sortField = "created_at";
        }
        if (sortOrder == null || !ALLOWED_SORT_ORDERS.contains(sortOrder.toUpperCase())) {
            sortOrder = "DESC";
        } else {
            sortOrder = sortOrder.toUpperCase();
        }
        PageHelper.startPage(page, pageSize);
        List<FmUser> list = userMapper.findAll(sortField, sortOrder, appSource, wxReviewFlag, unionid);
        return new PageInfo<>(list);
    }

    /**
     * 获取用户的孩子列表（管理端）
     */
    public List<FmChildProfile> getUserChildren(Long userId) {
        return childProfileMapper.findByUserId(userId);
    }

    /**
     * 标记/取消标记疑似微信审核用户（管理端）
     */
    public void markWxReview(Long userId, boolean flag) {
        if (userMapper.findById(userId) == null) {
            throw new RuntimeException("用户不存在");
        }
        userMapper.updateWxReviewFlag(userId, flag ? 1 : 0);
    }

    /**
     * 获取用户成长雷达数据（7 维度聚合）。
     * 数据来源：评估 + 场景训练 + 策略收藏 + 伴侣匹配。
     */
    public Map<String, Object> getRadarData(Long userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> dimensions = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        // ── 1. 风格觉察 — 来自评估 ──
        FmAssessmentResult assessment = assessmentResultMapper.findLatestByUserAndType(userId, ASSESSMENT_TYPE);
        double styleAwareness = 0;
        if (assessment != null) {
            result.put("hasAssessment", true);
            result.put("assessedAt", assessment.getCreatedAt() != null
                    ? assessment.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : "");

            Map<String, Integer> scores = parseScoresJson(assessment.getScoresJson());
            if (scores != null && scores.size() >= 2) {
                List<Integer> sortedScores = scores.values().stream()
                        .sorted(Comparator.reverseOrder()).toList();
                int first = sortedScores.get(0);
                int second = sortedScores.get(1);
                int diff = first - second;

                double bonus;
                if (diff <= 1) bonus = 0;
                else if (diff <= 3) bonus = 2;
                else if (diff <= 5) bonus = 3;
                else bonus = 5;

                styleAwareness = Math.min(10, 5 + bonus);
            }
        } else {
            result.put("hasAssessment", false);
        }
        dimensions.put("styleAwareness", styleAwareness);

        // ── 2-4. 场景实践 / 情绪智慧 / 边界建立 — 近 4 周滚动平均 ──
        LocalDate fourWeeksAgo = today.minusWeeks(4);
        String since = fourWeeksAgo.atStartOfDay().format(DATETIME_FORMAT);
        List<FmScenarioRecord> recentRecords = scenarioRecordMapper.findByUserSince(userId, since);

        double scenarioPractice = 0;
        double emotionalWisdom = 0;
        double boundarySetting = 0;

        if (!recentRecords.isEmpty()) {
            Map<LocalDate, List<FmScenarioRecord>> byWeek = recentRecords.stream()
                    .collect(Collectors.groupingBy(r -> {
                        LocalDate d = r.getCreatedAt().toLocalDate();
                        return d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    }));

            double avgTotal = byWeek.values().stream().mapToInt(List::size).average().orElse(0);
            double avgEmotion = byWeek.values().stream()
                    .mapToInt(w -> (int) w.stream()
                            .filter(r -> "emotion".equals(r.getScenarioCategory())).count())
                    .average().orElse(0);
            double avgRule = byWeek.values().stream()
                    .mapToInt(w -> (int) w.stream()
                            .filter(r -> "rule".equals(r.getScenarioCategory())).count())
                    .average().orElse(0);

            scenarioPractice = Math.min(10, avgTotal / 7.0 * 10);
            emotionalWisdom = Math.min(10, avgEmotion / 5.0 * 10);
            boundarySetting = Math.min(10, avgRule / 5.0 * 10);
        }
        dimensions.put("scenarioPractice", round1(scenarioPractice));
        dimensions.put("emotionalWisdom", round1(emotionalWisdom));
        dimensions.put("boundarySetting", round1(boundarySetting));

        // ── 5-6. 策略沉淀 / 行动转化 — 累计数据 ──
        List<FmStrategyCollection> collections = strategyCollectionMapper.findByUser(userId, null);
        int totalCollections = collections.size();
        long triedCount = collections.stream()
                .filter(c -> c.getTried() != null && c.getTried() == 1).count();

        double strategyCollection = Math.min(10, totalCollections / 50.0 * 10);
        double actionConversion = totalCollections > 0
                ? Math.min(10, (double) triedCount / totalCollections * 10) : 0;
        // 配置 checkin_first → 真实打卡数据（近28天 done÷(done+not_done+missed)×10）；分母0/异常回退 tried（PRD action-loop §7.4）
        if (microActionService.isRadarCheckinFirst()) {
            Double real = microActionService.computeCheckinFirstConversion(userId);
            if (real != null) {
                actionConversion = real;
            }
        }
        dimensions.put("strategyCollection", round1(strategyCollection));
        dimensions.put("actionConversion", round1(actionConversion));

        // ── 7. 伴侣共鸣 — 来自匹配状态 ──
        double partnerResonance = 0;
        FmMatchRecord matched = matchRecordMapper.findMatchedByUserId(userId);
        if (matched != null) {
            partnerResonance = (matched.getMatchReport() != null && !matched.getMatchReport().isEmpty()) ? 10 : 7;
        } else {
            FmMatchRecord pending = matchRecordMapper.findPendingSentByUserId(userId);
            if (pending != null) {
                partnerResonance = 2;
            }
        }
        dimensions.put("partnerResonance", partnerResonance);

        // ── 组装返回 ──
        FmUser user = userMapper.findById(userId);
        result.put("dimensions", dimensions);
        result.put("avatarUrl", user != null ? user.getAvatarUrl() : null);
        result.put("generatedAt", LocalDateTime.now().format(DATETIME_FORMAT));
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> parseScoresJson(String scoresJson) {
        if (scoresJson == null || scoresJson.isEmpty()) return null;
        try {
            return objectMapper.readValue(scoresJson, new TypeReference<Map<String, Integer>>() {});
        } catch (Exception e) {
            return null;
        }
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    /**
     * 一键清空指定用户的所有业务数据（管理端）
     * 保留用户账号，删除对话/消息/打卡/观察/周报/画像/孩子等全部业务数据
     */
    @Transactional
    public Map<String, Integer> clearUserBusinessData(Long userId) {
        Map<String, Integer> counts = new HashMap<>();

        // 1. 获取该用户所有对话ID和消息ID，用于级联清理
        List<FmConversation> conversations =
            conversationMapper.findByUserId(userId);
        List<Long> conversationIds = conversations.stream()
            .map(FmConversation::getId)
            .collect(java.util.stream.Collectors.toList());

        List<Long> messageIds = new java.util.ArrayList<>();
        if (!conversationIds.isEmpty()) {
            messageIds = conversationIds.stream()
                .flatMap(cid -> messageMapper.findByConversationId(cid).stream())
                .map(m -> m.getId())
                .collect(java.util.stream.Collectors.toList());
        }

        // 1a. 删除消息-观察引用
        if (!messageIds.isEmpty()) {
            counts.put("messageObservationRefs",
                messageObservationRefMapper.deleteByMessageIds(messageIds));
        }

        // 1b. 删除消息反馈
        counts.put("messageFeedback", messageFeedbackMapper.deleteByUserId(userId));

        // 1c. 删除消息
        int msgCount = 0;
        for (Long cid : conversationIds) {
            msgCount += messageMapper.deleteByConversationId(cid);
        }
        counts.put("messages", msgCount);

        // 1d. 删除对话
        counts.put("conversations", conversationMapper.deleteByUserId(userId));

        // 2. 收藏洞察
        counts.put("savedInsights", savedInsightMapper.deleteByUserId(userId));

        // 3. 孩子观察
        counts.put("childObservations", childObservationMapper.deleteByUserId(userId));

        // 4. 周报
        counts.put("weeklyReports", weeklyReportMapper.deleteByUserId(userId));

        // 5. 测评记录
        counts.put("assessments", assessmentResultMapper.deleteByUserId(userId));

        // 6. 场景训练记录（父母型格）+ 微行动（先删子表）+ 埋点事件
        counts.put("microActions", microActionMapper.deleteByUserId(userId));
        counts.put("userEvents", userEventMapper.deleteByUserId(userId));
        counts.put("scenarioRecords", scenarioRecordMapper.deleteByUserId(userId));

        // 6c. 策略收藏（父母型格）
        counts.put("strategyCollections", strategyCollectionMapper.deleteByUserId(userId));

        // 6d. 双人匹配记录（父母型格）
        counts.put("matchRecords", matchRecordMapper.deleteByUserId(userId));

        // 7. AI 用户画像
        counts.put("aiUserProfile", aiUserProfileMapper.deleteByUserId(userId));

        // 8. 孩子资料
        counts.put("childProfiles", childProfileMapper.deleteByUserId(userId));

        // 9. 重置用户分享计数
        userMapper.resetShareCount(userId);

        return counts;
    }
}
