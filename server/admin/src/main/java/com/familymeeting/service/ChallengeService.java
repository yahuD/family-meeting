package com.familymeeting.service;

import com.familymeeting.web.domain.FmChallengeCheckin;
import com.familymeeting.web.domain.FmChallengeTemplate;
import com.familymeeting.web.domain.FmUserChallenge;
import com.familymeeting.web.mapper.FmChallengeCheckinMapper;
import com.familymeeting.web.mapper.FmChallengeTemplateMapper;
import com.familymeeting.web.mapper.FmUserChallengeMapper;
import com.familymeeting.web.model.ChallengeCheckinRequest;
import com.familymeeting.web.model.ChallengeEnrollRequest;
import com.familymeeting.web.model.ChallengeProgressResponse;
import com.familymeeting.web.model.ChallengeReviewResponse;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;

/**
 * 挑战服务
 *
 * @author familymeeting
 */
@Service
public class ChallengeService {

    private static final Logger log = LoggerFactory.getLogger(ChallengeService.class);

    @Autowired
    private FmChallengeTemplateMapper templateMapper;

    @Autowired
    private FmUserChallengeMapper userChallengeMapper;

    @Autowired
    private FmChallengeCheckinMapper checkinMapper;

    /**
     * 获取所有激活的挑战模板（用户端）
     */
    public List<FmChallengeTemplate> getTemplates() {
        return templateMapper.findActive();
    }

    /**
     * 获取所有挑战模板（管理端）
     */
    public List<FmChallengeTemplate> getAllTemplates() {
        return templateMapper.findAll();
    }

    /**
     * 创建挑战模板
     */
    public FmChallengeTemplate createTemplate(FmChallengeTemplate template) {
        template.setStatus(template.getStatus() != null ? template.getStatus() : "active");
        templateMapper.insert(template);
        log.info("创建挑战模板: {}", template.getTitle());
        return templateMapper.findById(template.getId());
    }

    /**
     * 更新挑战模板
     */
    public FmChallengeTemplate updateTemplate(Long id, FmChallengeTemplate template) {
        FmChallengeTemplate existing = templateMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("挑战模板不存在");
        }
        template.setId(id);
        templateMapper.update(template);
        log.info("更新挑战模板: id={}", id);
        return templateMapper.findById(id);
    }

    /**
     * 删除挑战模板
     */
    public void deleteTemplate(Long id) {
        FmChallengeTemplate existing = templateMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("挑战模板不存在");
        }
        templateMapper.delete(id);
        log.info("删除挑战模板: id={}", id);
    }

    /**
     * 切换模板状态
     */
    public void toggleTemplateStatus(Long id) {
        FmChallengeTemplate template = templateMapper.findById(id);
        if (template == null) {
            throw new RuntimeException("挑战模板不存在");
        }
        template.setStatus("active".equals(template.getStatus()) ? "inactive" : "active");
        templateMapper.update(template);
        log.info("切换模板状态: id={}, status={}", id, template.getStatus());
    }

    /**
     * 获取所有挑战记录（管理端）
     */
    public PageInfo<FmUserChallenge> getAllRecords(int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<FmUserChallenge> list = userChallengeMapper.findAll();
        return new PageInfo<>(list);
    }

    /**
     * 获取某条挑战记录的打卡详情（管理端）
     */
    public List<FmChallengeCheckin> getRecordCheckins(Long userChallengeId) {
        return checkinMapper.findByUserChallengeId(userChallengeId);
    }

    /**
     * 获取当前进行中的挑战及打卡记录
     */
    public ChallengeProgressResponse getCurrentChallenge(Long userId) {
        LocalDate today = LocalDate.now();
        FmUserChallenge challenge = userChallengeMapper.findCurrentByUserId(userId, today);

        ChallengeProgressResponse response = new ChallengeProgressResponse();
        if (challenge == null) {
            return response;
        }

        List<FmChallengeCheckin> checkins = checkinMapper.findByUserChallengeId(challenge.getId());
        double progress = challenge.getTotalDays() != null && challenge.getTotalDays() > 0
                ? (double) challenge.getCheckedDays() / challenge.getTotalDays() * 100
                : 0;

        response.setChallenge(challenge);
        response.setCheckins(checkins);
        response.setProgress(Math.round(progress * 10.0) / 10.0);
        return response;
    }

    /**
     * 报名挑战
     */
    @Transactional
    public FmUserChallenge enroll(Long userId, ChallengeEnrollRequest request) {
        // 检查是否已有本周进行中的挑战
        LocalDate today = LocalDate.now();
        FmUserChallenge existing = userChallengeMapper.findCurrentByUserId(userId, today);
        if (existing != null) {
            throw new RuntimeException("您本周已有一个进行中的挑战：「" + existing.getTitle() + "」");
        }

        // 获取模板
        FmChallengeTemplate template = templateMapper.findById(request.getTemplateId());
        if (template == null || !"active".equals(template.getStatus())) {
            throw new RuntimeException("挑战模板不存在或已禁用");
        }

        // 计算本周起止日期（周一到周日）
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        String title = (request.getCustomTitle() != null && !request.getCustomTitle().trim().isEmpty())
                ? request.getCustomTitle().trim()
                : template.getTitle();

        FmUserChallenge challenge = new FmUserChallenge();
        challenge.setUserId(userId);
        challenge.setTemplateId(template.getId());
        challenge.setTitle(title);
        challenge.setWeekStart(weekStart);
        challenge.setWeekEnd(weekEnd);
        challenge.setTotalDays(7);
        challenge.setCheckedDays(0);
        challenge.setStatus("active");
        userChallengeMapper.insert(challenge);

        log.info("用户 {} 报名挑战: {}", userId, title);
        return challenge;
    }

    /**
     * 每日打卡
     */
    @Transactional
    public FmChallengeCheckin checkin(Long userId, ChallengeCheckinRequest request) {
        FmUserChallenge challenge = userChallengeMapper.findById(request.getUserChallengeId());
        if (challenge == null || !challenge.getUserId().equals(userId)) {
            throw new RuntimeException("挑战记录不存在");
        }
        if (!"active".equals(challenge.getStatus())) {
            throw new RuntimeException("该挑战已结束，无法打卡");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(challenge.getWeekStart()) || today.isAfter(challenge.getWeekEnd())) {
            throw new RuntimeException("当前不在挑战周期内（" + challenge.getWeekStart() + " 至 " + challenge.getWeekEnd() + "）");
        }

        // 检查今天是否已打卡
        FmChallengeCheckin existing = checkinMapper.findByChallengeAndDate(request.getUserChallengeId(), today);
        if (existing != null) {
            throw new RuntimeException("今日已打卡，请明天继续加油！");
        }

        // 生成AI鼓励语（模拟）
        String encouragement = generateEncouragement(challenge.getTitle(), request);

        // 创建打卡记录
        FmChallengeCheckin checkin = new FmChallengeCheckin();
        checkin.setUserChallengeId(request.getUserChallengeId());
        checkin.setUserId(userId);
        checkin.setCheckinDate(today);
        checkin.setCompleted(request.getCompleted() != null ? (request.getCompleted() ? 1 : 0) : 1);
        checkin.setNote(request.getNote());
        checkin.setNoteType(request.getNoteType() != null ? request.getNoteType() : "text");
        checkin.setVoiceUrl(request.getVoiceUrl());
        checkin.setAiEncouragement(encouragement);
        checkinMapper.insert(checkin);

        // 更新挑战打卡天数
        challenge.setCheckedDays(challenge.getCheckedDays() + 1);
        userChallengeMapper.update(challenge);

        log.info("用户 {} 完成打卡: challengeId={}, date={}", userId, challenge.getId(), today);
        return checkin;
    }

    /**
     * 获取历史挑战记录
     */
    public PageInfo<FmUserChallenge> getHistory(Long userId, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<FmUserChallenge> list = userChallengeMapper.findByUserId(userId);
        return new PageInfo<>(list);
    }

    /**
     * 生成AI周回顾
     */
    @Transactional
    public ChallengeReviewResponse generateReview(Long userId, Long challengeId) {
        FmUserChallenge challenge = userChallengeMapper.findById(challengeId);
        if (challenge == null || !challenge.getUserId().equals(userId)) {
            throw new RuntimeException("挑战记录不存在");
        }

        List<FmChallengeCheckin> checkins = checkinMapper.findByUserChallengeId(challengeId);

        // 模拟AI生成的周回顾
        ChallengeReviewResponse review = new ChallengeReviewResponse();

        int completedDays = (int) checkins.stream().filter(c -> c.getCompleted() == 1).count();
        review.setReview("本周您坚持了「" + challenge.getTitle() + "」挑战，" +
                "共完成 " + completedDays + " / 7 天。您在亲子教育中的持续努力非常值得肯定。" +
                "以下是您的成长亮点和后续建议：");

        review.setHighlights(Arrays.asList(
                "坚持打卡 " + completedDays + " 天，展现了良好的自律能力",
                "记录了真实的亲子互动感受，有助于自我反思",
                "在挑战过程中体现了对孩子成长的用心关注"
        ));

        review.setSuggestion("建议下周继续保持这一良好习惯。如果遇到困难的日子，" +
                "可以先从较小的目标开始，比如每天专注陪伴孩子5分钟，" +
                "逐步建立信心。记住，养育孩子是一场马拉松，不是短跑。");

        // 保存AI回顾到挑战记录并标记完成
        challenge.setAiReview(review.getReview());
        challenge.setStatus("completed");
        userChallengeMapper.update(challenge);

        log.info("用户 {} 生成挑战回顾: challengeId={}", userId, challengeId);
        return review;
    }

    /**
     * 模拟生成每日鼓励语
     */
    private String generateEncouragement(String challengeTitle, ChallengeCheckinRequest request) {
        boolean completed = request.getCompleted() == null || request.getCompleted();
        if (!completed) {
            return "没关系，每个人都有状态不好的时候。今天的觉察本身就是一种进步，明天又是崭新的一天。加油！";
        }

        String note = request.getNote();
        if (note != null && !note.trim().isEmpty()) {
            return "太棒了！你完成了今天的「" + challengeTitle + "」挑战，还记录了自己的感受。"
                    + "这种自我觉察的习惯，正是成为更好父母的关键。坚持下去，你会看到改变！";
        }
        return "恭喜完成今天的「" + challengeTitle + "」打卡！每一小步的坚持，都在为亲子关系添砖加瓦。"
                + "你已经比昨天的自己更好了，明天继续加油！";
    }
}
