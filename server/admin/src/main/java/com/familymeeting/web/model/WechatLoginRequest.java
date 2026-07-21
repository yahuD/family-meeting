package com.familymeeting.web.model;

/**
 * 微信登录请求
 *
 * @author familymeeting
 */
public class WechatLoginRequest {

    private String code;
    /** 来源小程序: family_meeting=家晤, parent_type=父母型格 */
    private String appSource;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getAppSource() { return appSource; }
    public void setAppSource(String appSource) { this.appSource = appSource; }
}
