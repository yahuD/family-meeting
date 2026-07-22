package com.familymeeting.service;

import com.familymeeting.web.domain.FmUser;
import com.familymeeting.web.mapper.FmUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 种子用户服务
 *
 * @author familymeeting
 */
@Service
public class SeedService {

    @Autowired
    private FmUserMapper userMapper;

    /**
     * 用户提交种子用户申请
     */
    public void apply(Long userId, String note) {
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getSeedStatus() != null) {
            throw new RuntimeException("已申请过，请勿重复申请");
        }
        int rows = userMapper.applySeed(userId, note != null ? note : "");
        if (rows == 0) {
            throw new RuntimeException("申请失败，请稍后重试");
        }
    }

    /**
     * 获取当前用户的种子用户状态
     */
    public Map<String, Object> getStatus(Long userId) {
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("seedStatus", user.getSeedStatus());
        result.put("seedJoinedAt", user.getSeedJoinedAt());
        result.put("seedApplicationNote", user.getSeedApplicationNote());
        return result;
    }

    /**
     * 管理端：获取申请列表
     */
    public List<FmUser> listApplicants(String seedStatus) {
        return userMapper.findSeedApplicants(seedStatus);
    }

    /**
     * 管理端：统计各状态数量
     */
    public Map<String, Long> countByStatus() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("applied", userMapper.countBySeedStatus("applied"));
        counts.put("approved", userMapper.countBySeedStatus("approved"));
        counts.put("rejected", userMapper.countBySeedStatus("rejected"));
        return counts;
    }

    /**
     * 管理端：审核操作
     */
    public void review(Long userId, boolean approved) {
        FmUser user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!"applied".equals(user.getSeedStatus())) {
            throw new RuntimeException("该用户当前不在待审核状态");
        }
        if (approved) {
            userMapper.updateSeedStatus(userId, "approved", LocalDateTime.now());
        } else {
            userMapper.updateSeedStatus(userId, "rejected", null);
        }
    }
}
