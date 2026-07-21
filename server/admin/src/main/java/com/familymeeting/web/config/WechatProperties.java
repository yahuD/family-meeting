package com.familymeeting.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "wechat.miniapp")
public class WechatProperties {

    /** 家晤小程序 AppID */
    private String appid;
    /** 家晤小程序 Secret */
    private String secret;

    /** 父母型格小程序 AppID */
    private String parentTypeAppid;
    /** 父母型格小程序 Secret */
    private String parentTypeSecret;

    public String getAppid() { return appid; }
    public void setAppid(String appid) { this.appid = appid; }
    public String getSecret() { return secret; }
    public void setSecret(String secret) { this.secret = secret; }

    public String getParentTypeAppid() { return parentTypeAppid; }
    public void setParentTypeAppid(String parentTypeAppid) { this.parentTypeAppid = parentTypeAppid; }
    public String getParentTypeSecret() { return parentTypeSecret; }
    public void setParentTypeSecret(String parentTypeSecret) { this.parentTypeSecret = parentTypeSecret; }
}
