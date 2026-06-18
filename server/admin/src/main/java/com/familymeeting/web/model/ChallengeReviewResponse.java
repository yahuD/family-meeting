package com.familymeeting.web.model;

import java.util.List;

/**
 * 挑战回顾响应
 *
 * @author familymeeting
 */
public class ChallengeReviewResponse {

    private String review;
    private List<String> highlights;
    private String suggestion;

    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
