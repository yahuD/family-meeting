package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.AiChatService;
import com.familymeeting.system.domain.SysConfig;
import com.familymeeting.system.mapper.SysConfigMapper;
import com.familymeeting.system.service.ISysConfigService;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 分享控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/shares")
public class ShareController extends BaseController {

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private SysConfigMapper sysConfigMapper;

    /**
     * 记录分享（小程序端每次分享成功时调用）
     * 同一用户当天多次分享只记录一次，
     * 奖励次数以分享时的配置快照为准，当天不受后续规则变更影响
     */
    @PostMapping("/record")
    public AjaxResult recordShare() {
        Long userId = getUserId();
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            return error("用户不存在");
        }

        int rewardCount = aiChatService.getShareRewardCount();

        // 今日已分享过，不重复计数，但仍返回奖励信息
        boolean alreadyShared = userMapper.hasSharedToday(userId);
        if (!alreadyShared) {
            userMapper.recordShare(userId, rewardCount);
        } else {
            // 已分享过，使用快照中的奖励次数
            rewardCount = user.getLastShareReward() != null ? user.getLastShareReward() : rewardCount;
        }

        int dailyLimit = aiChatService.getDailyLimit();
        int effectiveLimit = dailyLimit + rewardCount;

        Map<String, Object> data = new HashMap<>();
        data.put("sharedToday", true);
        data.put("rewardCount", rewardCount);
        data.put("dailyLimit", dailyLimit);
        data.put("effectiveLimit", effectiveLimit);
        data.put("message", "今日分享成功，额外获得 " + rewardCount + " 次对话机会");
        return success(data);
    }

    /**
     * 查询用户当日分享状态和剩余对话次数
     */
    @GetMapping("/status")
    public AjaxResult shareStatus() {
        Long userId = getUserId();
        FmUser user = userMapper.findById(userId);
        boolean sharedToday = userMapper.hasSharedToday(userId);
        int rewardCount = aiChatService.getShareRewardCount();
        int dailyLimit = aiChatService.getDailyLimit();
        int effectiveLimit = dailyLimit;
        if (sharedToday && user != null) {
            int storedReward = user.getLastShareReward() != null ? user.getLastShareReward() : rewardCount;
            effectiveLimit += storedReward;
        }
        int todayUsed = aiChatService.getTodayUsedCount(userId);
        int remaining;
        if (dailyLimit <= 0) {
            remaining = -1; // sentinel: 无每日限制
        } else {
            remaining = Math.max(0, effectiveLimit - todayUsed);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("sharedToday", sharedToday);
        data.put("rewardCount", rewardCount);
        data.put("dailyLimit", dailyLimit);
        data.put("effectiveLimit", effectiveLimit);
        data.put("todayUsed", todayUsed);
        data.put("remaining", remaining);
        return success(data);
    }

    // ── 管理端接口 ──

    /**
     * 获取分享奖励配置（管理端）
     */
    @GetMapping("/admin/config")
    public AjaxResult getShareConfig() {
        int rewardCount = aiChatService.getShareRewardCount();
        Map<String, Object> data = new HashMap<>();
        data.put("rewardCount", rewardCount);
        return success(data);
    }

    /**
     * 更新分享奖励配置（管理端）
     */
    @PutMapping("/admin/config")
    public AjaxResult updateShareConfig(@RequestBody Map<String, Integer> body) {
        Integer rewardCount = body.get("rewardCount");
        if (rewardCount == null || rewardCount < 0) {
            return error("奖励次数必须为非负整数");
        }

        String configKey = aiChatService.getShareRewardConfigKey();
        SysConfig query = new SysConfig();
        query.setConfigKey(configKey);
        SysConfig existing = sysConfigMapper.selectConfig(query);

        SysConfig config = new SysConfig();
        config.setConfigKey(configKey);
        config.setConfigValue(String.valueOf(rewardCount));
        config.setUpdateBy(getUsername());

        if (existing != null) {
            config.setConfigId(existing.getConfigId());
            sysConfigService.updateConfig(config);
        } else {
            config.setConfigName("每日分享奖励对话次数");
            config.setConfigType("Y");
            config.setCreateBy(getUsername());
            sysConfigService.insertConfig(config);
        }

        sysConfigService.resetConfigCache();
        return success("更新成功");
    }
}
