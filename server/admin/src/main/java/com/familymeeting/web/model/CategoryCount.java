package com.familymeeting.web.model;

/**
 * 分类统计 DTO
 */
public class CategoryCount {
    private String name;
    private long count;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
