package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 小程序用户实体 (fm_users)
 *
 * @author familymeeting
 */
public class FmUser {

    private Long id;
    private String openid;
    private String unionid;
    private String appSource;
    private String sourceChannel;
    private String nickname;
    private String avatarUrl;
    private Integer shareCount;
    private LocalDate lastShareDate;
    private Integer lastShareReward;
    private String seedStatus;
    private LocalDateTime seedJoinedAt;
    private String seedApplicationNote;
    private LocalDateTime lastLoginAt;
    private Integer wxReviewFlag;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }

    public String getUnionid() { return unionid; }
    public void setUnionid(String unionid) { this.unionid = unionid; }

    public String getAppSource() { return appSource; }
    public void setAppSource(String appSource) { this.appSource = appSource; }

    public String getSourceChannel() { return sourceChannel; }
    public void setSourceChannel(String sourceChannel) { this.sourceChannel = sourceChannel; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Integer getShareCount() { return shareCount; }
    public void setShareCount(Integer shareCount) { this.shareCount = shareCount; }

    public LocalDate getLastShareDate() { return lastShareDate; }
    public void setLastShareDate(LocalDate lastShareDate) { this.lastShareDate = lastShareDate; }

    public Integer getLastShareReward() { return lastShareReward; }
    public void setLastShareReward(Integer lastShareReward) { this.lastShareReward = lastShareReward; }

    public String getSeedStatus() { return seedStatus; }
    public void setSeedStatus(String seedStatus) { this.seedStatus = seedStatus; }

    public LocalDateTime getSeedJoinedAt() { return seedJoinedAt; }
    public void setSeedJoinedAt(LocalDateTime seedJoinedAt) { this.seedJoinedAt = seedJoinedAt; }

    public String getSeedApplicationNote() { return seedApplicationNote; }
    public void setSeedApplicationNote(String seedApplicationNote) { this.seedApplicationNote = seedApplicationNote; }

    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public Integer getWxReviewFlag() { return wxReviewFlag; }
    public void setWxReviewFlag(Integer wxReviewFlag) { this.wxReviewFlag = wxReviewFlag; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
