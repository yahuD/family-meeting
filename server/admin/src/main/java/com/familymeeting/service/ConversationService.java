package com.familymeeting.service;

import com.familymeeting.web.domain.FmConversation;
import com.familymeeting.web.domain.FmMessage;
import com.familymeeting.web.mapper.FmConversationMapper;
import com.familymeeting.web.mapper.FmMessageMapper;
import com.familymeeting.web.model.ConversationListResponse;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对话服务
 *
 * @author familymeeting
 */
@Service
public class ConversationService {

    @Autowired
    private FmConversationMapper conversationMapper;

    @Autowired
    private FmMessageMapper messageMapper;

    /**
     * 获取对话列表（分页）
     */
    public ConversationListResponse listConversations(Long userId, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<FmConversation> list = conversationMapper.findByUserId(userId);
        PageInfo<FmConversation> pageInfo = new PageInfo<>(list);

        ConversationListResponse response = new ConversationListResponse();
        response.setList(list);
        response.setTotal(pageInfo.getTotal());
        response.setHasMore(pageInfo.getPageNum() * pageInfo.getPageSize() < pageInfo.getTotal());
        return response;
    }

    /**
     * 获取对话详情（包含消息列表）
     */
    public Map<String, Object> getConversationDetail(Long conversationId, Long userId) {
        FmConversation conversation = conversationMapper.findById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            return null;
        }
        List<FmMessage> messages = messageMapper.findByConversationId(conversationId);

        Map<String, Object> result = new HashMap<>();
        result.put("conversation", conversation);
        result.put("messages", messages);
        return result;
    }

    /**
     * 软删除对话
     */
    public boolean deleteConversation(Long conversationId, Long userId) {
        FmConversation conversation = conversationMapper.findById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            return false;
        }
        return conversationMapper.softDelete(conversationId) > 0;
    }

    /**
     * 更新对话标题
     */
    public boolean updateTitle(Long conversationId, Long userId, String title) {
        FmConversation conversation = conversationMapper.findById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            return false;
        }
        return conversationMapper.updateTitle(conversationId, title) > 0;
    }

    // ── 管理端方法 ──

    /**
     * 获取所有对话列表（管理端）
     */
    public PageInfo<FmConversation> listAllConversations(int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<FmConversation> list = conversationMapper.findAll();
        return new PageInfo<>(list);
    }

    /**
     * 获取对话消息列表（管理端，不校验用户归属）
     */
    public List<FmMessage> getConversationMessages(Long conversationId) {
        return messageMapper.findByConversationId(conversationId);
    }
}
