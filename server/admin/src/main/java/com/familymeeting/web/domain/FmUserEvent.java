package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 小程序埋点事件实体 (fm_user_events)
 *
 * 北极星三数（测后回访/复测/分享）从 0 到 1。fire-and-forget：
 * 写入失败只记日志，绝不影响业务主流程，绝不对用户报错。
 *
 * @author familymeeting
 */
public class FmUserEvent {

    private Long id;
    private Long userId;
    private String event;
    private String props;
    private String appSource;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }

    public String getProps() { return props; }
    public void setProps(String props) { this.props = props; }

    public String getAppSource() { return appSource; }
    public void setAppSource(String appSource) { this.appSource = appSource; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
