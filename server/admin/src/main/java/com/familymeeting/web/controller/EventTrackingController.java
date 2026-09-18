package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.web.domain.FmUserEvent;
import com.familymeeting.web.mapper.FmUserEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 小程序埋点事件旁路（PRD §6.2 / §8）
 *
 * fire-and-forget：单事件校验失败跳过该条，写库整体失败也只记日志，
 * 永不向用户侧抛错、永不 toast。
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/common/events")
public class EventTrackingController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(EventTrackingController.class);

    private static final int BATCH_MAX = 20;
    private static final Pattern EVENT_NAME = Pattern.compile("^[a-z][a-z0-9_]{1,63}$");

    @Autowired
    private FmUserEventMapper userEventMapper;

    private final tools.jackson.databind.ObjectMapper objectMapper = new tools.jackson.databind.ObjectMapper();

    /**
     * 批量上报。body: { appSource?: "parent_type", events: [{ event, props? }] }
     */
    @PostMapping
    @SuppressWarnings("unchecked")
    public AjaxResult report(@RequestBody Map<String, Object> body) {
        int accepted = 0;
        try {
            Long userId = null;
            try {
                userId = getUserId();
            } catch (Exception ignore) {
                // 未登录事件允许入库（user_id=NULL）
            }
            String appSource = body.get("appSource") instanceof String ? (String) body.get("appSource") : null;
            Object raw = body.get("events");
            if (raw instanceof List) {
                List<Map<String, Object>> events = (List<Map<String, Object>>) raw;
                List<FmUserEvent> rows = new ArrayList<>();
                for (Map<String, Object> e : events) {
                    if (rows.size() >= BATCH_MAX) {
                        break;
                    }
                    Object name = e.get("event");
                    if (!(name instanceof String) || !EVENT_NAME.matcher((String) name).matches()) {
                        continue;
                    }
                    FmUserEvent row = new FmUserEvent();
                    row.setUserId(userId);
                    row.setEvent((String) name);
                    row.setAppSource(appSource);
                    Object props = e.get("props");
                    if (props instanceof Map && !((Map<String, Object>) props).isEmpty()) {
                        String json = objectMapper.writeValueAsString(props);
                        if (json != null && json.length() <= 2000) {
                            row.setProps(json);
                        }
                    }
                    rows.add(row);
                }
                if (!rows.isEmpty()) {
                    accepted = userEventMapper.batchInsert(rows);
                }
            }
        } catch (Exception e) {
            log.warn("埋点写入失败（静默）: {}", e.getMessage());
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("accepted", accepted);
        return success(result);
    }
}
