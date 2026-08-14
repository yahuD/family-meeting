package com.familymeeting.service;

import com.familymeeting.web.domain.FmSavedInsight;
import com.familymeeting.web.mapper.FmSavedInsightMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 收藏洞察服务
 *
 * @author familymeeting
 */
@Service
public class InsightService {

    @Autowired
    private FmSavedInsightMapper insightMapper;

    /**
     * 保存洞察
     */
    public FmSavedInsight saveInsight(Long userId, Long messageId, String content) {
        FmSavedInsight insight = new FmSavedInsight();
        insight.setUserId(userId);
        insight.setMessageId(messageId);
        insight.setContent(content);
        insight.setSource("ai-chat");
        insightMapper.insert(insight);
        return insight;
    }

    /**
     * 获取洞察列表（分页）
     */
    public PageInfo<FmSavedInsight> listInsights(Long userId, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<FmSavedInsight> list = insightMapper.findByUserId(userId);
        return new PageInfo<>(list);
    }

    /**
     * 删除洞察
     */
    public boolean deleteInsight(Long insightId, Long userId) {
        FmSavedInsight insight = insightMapper.findById(insightId);
        if (insight == null || !insight.getUserId().equals(userId)) {
            return false;
        }
        return insightMapper.delete(insightId) > 0;
    }

    /**
     * 管理端：收藏洞察列表（分页，JOIN 用户昵称，可按用户筛选）
     */
    public PageInfo<Map<String, Object>> listInsightsForAdmin(Long userId, int page, int pageSize) {
        PageHelper.startPage(page, pageSize);
        List<Map<String, Object>> list = insightMapper.findAllForAdmin(userId);
        return new PageInfo<>(list);
    }
}
