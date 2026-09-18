package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.MicroActionService;
import com.familymeeting.service.WechatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 「今晚行动」微行动闭环控制器 — 父母型格
 *
 * 路径挂在 /v1/scenarios/micro-actions/* 下（PRD §6.2）。
 * 文案红线：对用户只出现"今晚行动 / 试过了吗"，不出现"打卡/任务"。
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/scenarios/micro-actions")
public class MicroActionController extends BaseController {

    @Autowired
    private MicroActionService microActionService;

    @Autowired
    private WechatService wechatService;

    /**
     * 今日行动 + 昨日待回一下
     */
    @GetMapping("/pending")
    public AjaxResult pending() {
        Long userId = getUserId();
        return success(microActionService.getPendingView(userId));
    }

    /**
     * 提交"试过了吗"。重复提交返回业务码 40901，前端静默刷新。
     */
    @PostMapping("/{id}/checkin")
    public AjaxResult checkin(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Long userId = getUserId();
            String status = (String) body.get("status");
            String reaction = (String) body.get("reaction");
            String note = (String) body.get("note");

            Map<String, Object> result = microActionService.checkin(userId, id, status, reaction, note);

            // 可选一句话走异步乐观审核，不阻塞响应（PRD Story 2）
            if (note != null && !note.trim().isEmpty()) {
                String openid = getLoginUser().getUsername();
                wechatService.msgSecCheckAsync(openid, note.trim(), 2);
            }
            return success(result);
        } catch (IllegalStateException e) {
            return AjaxResult.error(40901, "已反馈过");
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(400, e.getMessage());
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 最近 N 天行为轨迹（days ∈ {3,7}，默认 7）
     */
    @GetMapping("/trajectory")
    public AjaxResult trajectory(@RequestParam(defaultValue = "7") int days) {
        try {
            Long userId = getUserId();
            return success(microActionService.getTrajectory(userId, days));
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(400, e.getMessage());
        }
    }
}
