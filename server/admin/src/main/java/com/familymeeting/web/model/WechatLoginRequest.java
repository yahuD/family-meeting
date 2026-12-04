package com.familymeeting.web.model;

/**
 * 微信登录请求
 *
 * @author familymeeting
 */
public class WechatLoginRequest {

    private String code;
    /** 来源小程序: family_meeting=家晤（parent_type 为已下线历史值，登录将被拒绝） */
    private String appSource;
    /** 公众号合作归因来源短码: poster / bd_001 / pub_001 等（新用户注册或老用户首次归因时落库） */
    private String sourceChannel;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getAppSource() { return appSource; }
    public void setAppSource(String appSource) { this.appSource = appSource; }

    public String getSourceChannel() { return sourceChannel; }
    public void setSourceChannel(String sourceChannel) { this.sourceChannel = sourceChannel; }
}
