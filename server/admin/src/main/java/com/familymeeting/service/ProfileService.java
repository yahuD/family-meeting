package com.familymeeting.service;

import com.familymeeting.web.domain.FmChildProfile;
import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmChildProfileMapper;
import com.familymeeting.web.mapper.FmUserMapper;
import com.familymeeting.web.model.ChildProfileRequest;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户资料服务（聚合用户信息 + 孩子列表）
 *
 * @author familymeeting
 */
@Service
public class ProfileService {

    @Autowired
    private FmUserMapper userMapper;

    @Autowired
    private FmChildProfileMapper childProfileMapper;

    /**
     * 获取用户完整资料（用户信息 + 孩子列表）
     */
    public Map<String, Object> getUserProfile(Long userId) {
        FmUser user = userMapper.findById(userId);
        List<FmChildProfile> children = childProfileMapper.findByUserId(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("children", children);
        return result;
    }

    /**
     * 更新用户资料
     */
    public FmUser updateProfile(Long userId, String nickname, String avatarUrl) {
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }
        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        userMapper.update(user);
        return user;
    }

    /**
     * 添加孩子资料
     */
    public FmChildProfile addChildProfile(Long userId, ChildProfileRequest request) {
        FmChildProfile profile = new FmChildProfile();
        profile.setUserId(userId);
        profile.setName(request.getName());
        profile.setAge(request.getAge() != null ? request.getAge() : 0);
        profile.setGender(request.getGender());
        profile.setAvatar(request.getAvatar() != null ? request.getAvatar() : "👦");
        childProfileMapper.insert(profile);
        return profile;
    }

    /**
     * 更新孩子资料
     */
    public FmChildProfile updateChildProfile(Long childId, Long userId, ChildProfileRequest request) {
        FmChildProfile profile = childProfileMapper.findById(childId);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return null;
        }
        profile.setName(request.getName());
        profile.setAge(request.getAge() != null ? request.getAge() : profile.getAge());
        profile.setGender(request.getGender());
        if (request.getAvatar() != null) {
            profile.setAvatar(request.getAvatar());
        }
        childProfileMapper.update(profile);
        return profile;
    }

    /**
     * 删除孩子资料
     */
    public boolean deleteChildProfile(Long childId, Long userId) {
        FmChildProfile profile = childProfileMapper.findById(childId);
        if (profile == null || !profile.getUserId().equals(userId)) {
            return false;
        }
        return childProfileMapper.delete(childId) > 0;
    }

    // ── 管理端方法 ──

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("created_at", "updated_at");
    private static final Set<String> ALLOWED_SORT_ORDERS = Set.of("ASC", "DESC");

    /**
     * 获取所有小程序用户列表（管理端）
     */
    public PageInfo<FmUser> listAllUsers(int page, int pageSize, String sortField, String sortOrder) {
        if (sortField == null || !ALLOWED_SORT_FIELDS.contains(sortField)) {
            sortField = "created_at";
        }
        if (sortOrder == null || !ALLOWED_SORT_ORDERS.contains(sortOrder.toUpperCase())) {
            sortOrder = "DESC";
        } else {
            sortOrder = sortOrder.toUpperCase();
        }
        PageHelper.startPage(page, pageSize);
        List<FmUser> list = userMapper.findAll(sortField, sortOrder);
        return new PageInfo<>(list);
    }

    /**
     * 获取用户的孩子列表（管理端）
     */
    public List<FmChildProfile> getUserChildren(Long userId) {
        return childProfileMapper.findByUserId(userId);
    }
}
