package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.PartnerSourceService;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * 公众号合作号主归因管理控制器（管理端 /v1/partners/admin/*）
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/partners")
public class PartnerSourceController extends BaseController {

    /** 归因来源码白名单：字母数字/短横线/下划线，长度 1-32（对齐 getwxacodeunlimit scene 限制） */
    private static final Pattern SOURCE_CHANNEL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    @Autowired
    private PartnerSourceService partnerSourceService;

    @Autowired
    private FmUserMapper userMapper;

    /** 号主列表（含每号注册数 / 测评完成数）；status 可选：active/paused/ended，all 或空=全部 */
    @GetMapping("/admin/list")
    public AjaxResult adminList(@RequestParam(required = false) String status) {
        try {
            return success(partnerSourceService.listForAdmin(status));
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 已登录用户归因补写：捕获到新来源码时静默上报。
     * 解决「已登录用户扫码进入不再触发登录 → 归因永不落库」的缺口
     * （登录链路只在未登录→登录时写 source_channel，已登录用户扫新码不重登）。
     * 来源码须命中号主表。
     * COALESCE 语义：仅当用户当前 source_channel 为空时才补写，不覆盖已有来源。
     */
    @PostMapping("/attribution")
    public AjaxResult reportAttribution(@RequestBody Map<String, String> body) {
        Long userId = getUserId();
        if (userId == null) {
            return error("未登录");
        }
        String raw = body.get("sourceChannel");
        if (raw == null || raw.isBlank()) {
            return error("来源码不能为空");
        }
        String sourceChannel = raw.trim();
        if (!SOURCE_CHANNEL_PATTERN.matcher(sourceChannel).matches()) {
            return error("来源码格式非法");
        }
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            return error("用户不存在");
        }
        if (!partnerSourceService.isValidScene(sourceChannel)) {
            return error("来源码无效");
        }
        if (user.getSourceChannel() == null) {
            userMapper.updateSourceChannelIfNull(user.getOpenid(), sourceChannel);
            logger.info("已登录用户归因补写: userId={}, sourceChannel={}", userId, sourceChannel);
        }
        return success();
    }

    /** 归因总览统计：合作号主数 / 合作中 / 累计注册 / 累计测评完成 */
    @GetMapping("/admin/stats")
    public AjaxResult adminStats() {
        return success(partnerSourceService.stats());
    }

    /** 新增号主：按合作形态自动分配归因短码，targetApps=目标小程序多选（数组） */
    @PostMapping("/admin")
    public AjaxResult create(@RequestBody Map<String, Object> body) {
        try {
            return success(partnerSourceService.create(
                    (String) body.get("partnerName"),
                    (String) body.get("channelType"),
                    (String) body.get("remark"),
                    body.get("targetApps")));
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /** 更新号主名称/备注/目标小程序 */
    @PutMapping("/admin/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            partnerSourceService.update(id, (String) body.get("partnerName"), (String) body.get("remark"),
                    body.get("targetApps"));
            return success();
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /** 启用/停用号主 */
    @PostMapping("/admin/{id}/status")
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            partnerSourceService.updateStatus(id, (String) body.get("status"));
            return success();
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
