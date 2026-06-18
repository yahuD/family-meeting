package com.familymeeting.web.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 挑战打卡记录实体 (fm_challenge_checkins)
 *
 * @author familymeeting
 */
public class FmChallengeCheckin {

    private Long id;
    private Long userChallengeId;
    private Long userId;
    private LocalDate checkinDate;
    private Integer completed;
    private String note;
    private String noteType;
    private String voiceUrl;
    private String aiEncouragement;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserChallengeId() { return userChallengeId; }
    public void setUserChallengeId(Long userChallengeId) { this.userChallengeId = userChallengeId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDate getCheckinDate() { return checkinDate; }
    public void setCheckinDate(LocalDate checkinDate) { this.checkinDate = checkinDate; }

    public Integer getCompleted() { return completed; }
    public void setCompleted(Integer completed) { this.completed = completed; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getNoteType() { return noteType; }
    public void setNoteType(String noteType) { this.noteType = noteType; }

    public String getVoiceUrl() { return voiceUrl; }
    public void setVoiceUrl(String voiceUrl) { this.voiceUrl = voiceUrl; }

    public String getAiEncouragement() { return aiEncouragement; }
    public void setAiEncouragement(String aiEncouragement) { this.aiEncouragement = aiEncouragement; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
