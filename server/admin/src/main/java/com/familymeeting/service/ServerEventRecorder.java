package com.familymeeting.service;

import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.domain.FmUserEvent;
import com.familymeeting.web.mapper.FmUserEventMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 服务端埋点兜底记录器。
 *
 * 北极星事件中发生在服务端的动作（测评提交、邀请码生成）不再单纯依赖
 * 前端旁路端点上报：旧版客户端或前端漏报时，事件仍能落库，三数不缺数。
 * 与前端上报二选一（同一事件两端不同时上报），props 口径保持一致。
 * 写入本身失败时只记日志，绝不影响主流程。
 *
 * @author familymeeting
 */
@Component
public class ServerEventRecorder {

    private static final Logger log = LoggerFactory.getLogger(ServerEventRecorder.class);

    private static final int PROPS_MAX_LENGTH = 2000;

    @Autowired
    private FmUserEventMapper userEventMapper;

    @Autowired
    private FmUserMapper userMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void record(Long userId, String event, Map<String, Object> props) {
        try {
            FmUserEvent row = new FmUserEvent();
            row.setUserId(userId);
            row.setEvent(event);
            row.setAppSource(resolveAppSource(userId));
            if (props != null && !props.isEmpty()) {
                String json = objectMapper.writeValueAsString(props);
                if (json != null && json.length() <= PROPS_MAX_LENGTH) {
                    row.setProps(json);
                }
            }
            userEventMapper.batchInsert(Collections.singletonList(row));
        } catch (Exception e) {
            log.warn("服务端埋点写入失败（忽略）: userId={}, event={}, cause={}", userId, event, e.getMessage());
        }
    }

    /** app_source 取用户档案；查不到用户（理论不可能，提交均已登录）则留空 */
    private String resolveAppSource(Long userId) {
        try {
            FmUser user = userId != null ? userMapper.findById(userId) : null;
            return user != null ? user.getAppSource() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
