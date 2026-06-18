package com.familymeeting.web.model;

/**
 * 孩子资料请求
 *
 * @author familymeeting
 */
public class ChildProfileRequest {

    private String name;
    private Integer age;
    private String gender;
    private String avatar;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}
