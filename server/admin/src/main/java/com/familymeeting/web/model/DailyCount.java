package com.familymeeting.web.model;

/**
 * 每日统计数量 DTO
 */
public class DailyCount {
    private String date;
    private long count;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
