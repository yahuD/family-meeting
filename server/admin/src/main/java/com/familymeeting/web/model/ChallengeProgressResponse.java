package com.familymeeting.web.model;

import com.familymeeting.web.domain.FmChallengeCheckin;
import com.familymeeting.web.domain.FmUserChallenge;

import java.util.List;

/**
 * 挑战进度响应
 *
 * @author familymeeting
 */
public class ChallengeProgressResponse {

    private FmUserChallenge challenge;
    private List<FmChallengeCheckin> checkins;
    private Double progress;

    public FmUserChallenge getChallenge() { return challenge; }
    public void setChallenge(FmUserChallenge challenge) { this.challenge = challenge; }

    public List<FmChallengeCheckin> getCheckins() { return checkins; }
    public void setCheckins(List<FmChallengeCheckin> checkins) { this.checkins = checkins; }

    public Double getProgress() { return progress; }
    public void setProgress(Double progress) { this.progress = progress; }
}
