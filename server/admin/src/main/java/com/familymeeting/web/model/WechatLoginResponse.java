package com.familymeeting.web.model;

import com.familymeeting.web.domain.FmChildProfile;

import java.util.List;

/**
 * 微信登录响应
 *
 * @author familymeeting
 */
public class WechatLoginResponse {

    private String token;
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String openid;
    private List<FmChildProfile> children;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }

    public List<FmChildProfile> getChildren() { return children; }
    public void setChildren(List<FmChildProfile> children) { this.children = children; }
}
