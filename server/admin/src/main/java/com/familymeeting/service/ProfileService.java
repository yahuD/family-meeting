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
import com.familymeeting.web.mapper.FmStyleDiaryMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.mapper.FmWeeklyReportMapper;
import com.familymeeting.web.model.ChildProfileRequest;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户资料服务（聚合用户信息 + 孩子列表）
 *
 * @author familymeeting
 */
@Service
public class ProfileService {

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
    private FmStyleDiaryMapper styleDiaryMapper;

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

        // 6e. 风格日记（父母型格）
        counts.put("styleDiary", styleDiaryMapper.deleteByUserId(userId));

        // 7. AI 用户画像
        counts.put("aiUserProfile", aiUserProfileMapper.deleteByUserId(userId));

        // 8. 孩子资料
        counts.put("childProfiles", childProfileMapper.deleteByUserId(userId));

        // 9. 重置用户分享计数
        userMapper.resetShareCount(userId);

        return counts;
    }
}
