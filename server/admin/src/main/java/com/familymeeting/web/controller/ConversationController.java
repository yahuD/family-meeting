package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.ConversationService;
import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.model.ConversationListResponse;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 对话控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/conversations")
public class ConversationController extends BaseController {

    @Autowired
    private ConversationService conversationService;

    /**
     * 获取对话列表
     */
    @GetMapping
    public AjaxResult list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = getUserId();
        ConversationListResponse data = conversationService.listConversations(userId, page, pageSize);
        return success(data);
    }

    /**
     * 获取对话详情（含消息列表）
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id) {
        Long userId = getUserId();
        Map<String, Object> data = conversationService.getConversationDetail(id, userId);
        if (data == null) {
            return error("对话不存在");
        }
        return success(data);
    }

    /**
     * 软删除对话
     */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        Long userId = getUserId();
        boolean result = conversationService.deleteConversation(id, userId);
        return result ? success("删除成功") : error("删除失败，对话不存在");
    }

    /**
     * 更新对话标题
     */
    @PutMapping("/{id}")
    public AjaxResult updateTitle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long userId = getUserId();
        String title = body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return error("标题不能为空");
        }
        boolean result = conversationService.updateTitle(id, userId, title.trim());
        return result ? success("更新成功") : error("更新失败，对话不存在");
    }

    // ── 管理端接口 ──

    /**
     * 获取所有对话列表（管理端）
     */
    @GetMapping("/admin/list")
    public AjaxResult adminList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageInfo<FmConversation> pageInfo = conversationService.listAllConversations(page, pageSize);
        return success(pageInfo);
    }

    /**
     * 获取对话消息（管理端）
     */
    @GetMapping("/admin/{id}/messages")
    public AjaxResult adminMessages(@PathVariable Long id) {
        List<FmMessage> messages = conversationService.getConversationMessages(id);
        return success(messages);
    }

    /**
     * 获取指定用户的对话列表（管理端）
     */
    @GetMapping("/admin/by-user/{userId}")
    public AjaxResult adminUserConversations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        ConversationListResponse data = conversationService.listConversations(userId, page, pageSize);
        return success(data);
    }
}
