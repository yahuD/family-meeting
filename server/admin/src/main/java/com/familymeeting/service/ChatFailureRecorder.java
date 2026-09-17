package com.familymeeting.service;

import com.familymeeting.web.mapper.FmChatFailureMapper;
import com.familymeeting.web.model.ChatStreamRequest;
import com.familymeeting.web.domain.FmChatFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 对话失败留痕记录器。
 *
 * 记录消息持久化之前或降级路径上的失败（AI API 失败回退 mock、回放异常等），
 * 使"某些场景无法生成"类现象在生产库里可查询、可归因。
 * 写入本身失败时只记日志，绝不影响主流程。
 *
 * @author familymeeting
 */
@Component
public class ChatFailureRecorder {

    private static final Logger log = LoggerFactory.getLogger(ChatFailureRecorder.class);

    @Autowired
    private FmChatFailureMapper failureMapper;

    public void record(Long userId, ChatStreamRequest request, String stage, String error) {
        try {
            FmChatFailure failure = new FmChatFailure();
            failure.setUserId(userId);
            if (request != null) {
                failure.setScenarioId(request.getScenarioId());
                failure.setChildAge(request.getChildAge());
            }
            failure.setStage(stage);
            failure.setError(abbreviate(error));
            failureMapper.insert(failure);
            log.warn("对话失败留痕: userId={}, stage={}, scenarioId={}, error={}",
                    userId, stage, failure.getScenarioId(), failure.getError());
        } catch (Exception e) {
            log.warn("对话失败留痕写入失败（忽略）: userId={}, stage={}, cause={}", userId, stage, e.getMessage());
        }
    }

    private String abbreviate(String text) {
        if (text == null) return null;
        return text.length() <= 1000 ? text : text.substring(0, 1000);
    }
}
