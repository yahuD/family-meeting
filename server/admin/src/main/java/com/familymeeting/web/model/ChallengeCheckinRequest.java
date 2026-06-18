package com.familymeeting.web.model;

/**
 * 挑战打卡请求
 *
 * @author familymeeting
 */
public class ChallengeCheckinRequest {

    private Long userChallengeId;
    private Boolean completed;
    private String note;
    private String noteType;
    private String voiceUrl;

    public Long getUserChallengeId() { return userChallengeId; }
    public void setUserChallengeId(Long userChallengeId) { this.userChallengeId = userChallengeId; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getNoteType() { return noteType; }
    public void setNoteType(String noteType) { this.noteType = noteType; }

    public String getVoiceUrl() { return voiceUrl; }
    public void setVoiceUrl(String voiceUrl) { this.voiceUrl = voiceUrl; }
}
