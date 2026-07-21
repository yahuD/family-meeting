package com.familymeeting.web.domain;

import java.time.LocalDateTime;

/**
 * 双人匹配记录实体 (fm_match_records)
 *
 * @author familymeeting
 */
public class FmMatchRecord {

    private Long id;
    private String inviteCode;
    private Long userAId;
    private Long userBId;
    private String userAStyle;
    private String userBStyle;
    private String matchReport;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime matchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public Long getUserAId() { return userAId; }
    public void setUserAId(Long userAId) { this.userAId = userAId; }

    public Long getUserBId() { return userBId; }
    public void setUserBId(Long userBId) { this.userBId = userBId; }

    public String getUserAStyle() { return userAStyle; }
    public void setUserAStyle(String userAStyle) { this.userAStyle = userAStyle; }

    public String getUserBStyle() { return userBStyle; }
    public void setUserBStyle(String userBStyle) { this.userBStyle = userBStyle; }

    public String getMatchReport() { return matchReport; }
    public void setMatchReport(String matchReport) { this.matchReport = matchReport; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getMatchedAt() { return matchedAt; }
    public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
}
