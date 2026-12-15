package com.familymeeting.service;

import com.familymeeting.web.domain.FmPartnerSource;
import com.familymeeting.web.mapper.FmPartnerSourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 公众号合作号主归因管理服务。
 *
 * <p>职责：号主 CRUD（自动分配 scene_code/ref_code 短码）、每号注册/测评完成统计、scene 有效性校验。</p>
 *
 * @author familymeeting
 */
@Service
public class PartnerSourceService {

    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String SCENE_PREFIX = "bd_";   // 形态B 小程序码 scene
    private static final String REF_PREFIX = "pub_";    // 形态A 图文卡片 ref

    private static final List<String> CHANNEL_TYPES = List.of("scene", "ref", "both");
    private static final List<String> STATUSES = List.of("active", "paused", "ended");

    /** 目标小程序仅保留家晤；parent_type/both 为已下线父母型格的历史取值，写入时统一收敛 */
    private static final String APP_FAMILY_MEETING = "family_meeting";

    @Autowired
    private FmPartnerSourceMapper partnerSourceMapper;

    /**
     * 新增号主，按合作形态自动分配归因短码（bd_001 / pub_001，取最小未占用）。
     */
    public Map<String, Object> create(String partnerName, String channelType, String remark, Object targetApps) {
        if (partnerName == null || partnerName.isBlank()) {
            throw new RuntimeException("号主名称不能为空");
        }
        String type = channelType != null ? channelType : "both";
        if (!CHANNEL_TYPES.contains(type)) {
            throw new RuntimeException("合作形态非法: " + type);
        }

        FmPartnerSource source = new FmPartnerSource();
        source.setPartnerName(partnerName.trim());
        source.setChannelType(type);
        source.setTargetApps(normalizeTargetApps(targetApps));
        source.setRemark(remark);
        source.setStatus("active");
        if ("scene".equals(type) || "both".equals(type)) {
            source.setSceneCode(nextCode(partnerSourceMapper.findAllSceneCodes(), SCENE_PREFIX));
        }
        if ("ref".equals(type) || "both".equals(type)) {
            source.setRefCode(nextCode(partnerSourceMapper.findAllRefCodes(), REF_PREFIX));
        }
        partnerSourceMapper.insert(source);
        return toMap(source);
    }

    /**
     * 号主列表（含每号注册数 / 测评完成数，scene_code 与 ref_code 两个码的归因合并计数）。
     *
     * @param status 状态筛选：active/paused/ended；null、空串或 all 表示不筛选
     */
    public List<Map<String, Object>> listForAdmin(String status) {
        String filter = null;
        if (status != null && !status.isBlank() && !"all".equals(status)) {
            if (!STATUSES.contains(status)) {
                throw new RuntimeException("状态非法: " + status);
            }
            filter = status;
        }
        Map<String, Long> register = aggregateCodeCount(partnerSourceMapper.countRegisterBySourceChannel());
        Map<String, Long> assessed = aggregateCodeCount(partnerSourceMapper.countAssessedBySourceChannel());

        List<Map<String, Object>> result = new ArrayList<>();
        for (FmPartnerSource s : partnerSourceMapper.findAll(filter)) {
            Map<String, Object> m = toMap(s);
            long reg = 0, ass = 0;
            if (s.getSceneCode() != null) {
                reg += register.getOrDefault(s.getSceneCode(), 0L);
                ass += assessed.getOrDefault(s.getSceneCode(), 0L);
            }
            if (s.getRefCode() != null) {
                reg += register.getOrDefault(s.getRefCode(), 0L);
                ass += assessed.getOrDefault(s.getRefCode(), 0L);
            }
            m.put("registerCount", reg);
            m.put("assessedCount", ass);
            result.add(m);
        }
        return result;
    }

    /**
     * 归因总览统计：合作号主数 / 合作中 / 累计注册 / 累计测评完成。
     */
    public Map<String, Object> stats() {
        List<Map<String, Object>> rows = listForAdmin(null);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalPartners", rows.size());
        stats.put("activePartners", rows.stream().filter(r -> "active".equals(r.get("status"))).count());
        long totalRegister = 0, totalAssessed = 0;
        for (Map<String, Object> r : rows) {
            totalRegister += ((Number) r.getOrDefault("registerCount", 0)).longValue();
            totalAssessed += ((Number) r.getOrDefault("assessedCount", 0)).longValue();
        }
        stats.put("totalRegister", totalRegister);
        stats.put("totalAssessed", totalAssessed);
        return stats;
    }

    /**
     * 更新号主启用/停用状态。
     */
    public void updateStatus(Long id, String status) {
        if (status == null || !STATUSES.contains(status)) {
            throw new RuntimeException("状态非法: " + status);
        }
        if (partnerSourceMapper.updateStatus(id, status) == 0) {
            throw new RuntimeException("号主不存在");
        }
    }

    /**
     * 更新号主名称/备注/目标小程序。
     */
    public void update(Long id, String partnerName, String remark, Object targetApps) {
        if (partnerName == null || partnerName.isBlank()) {
            throw new RuntimeException("号主名称不能为空");
        }
        if (partnerSourceMapper.update(id, partnerName.trim(), remark, normalizeTargetApps(targetApps)) == 0) {
            throw new RuntimeException("号主不存在");
        }
    }

    /**
     * scene 是否可用于生成归因码：默认海报 poster 或号主表已占用（任意状态，含已暂停/结束以支持预览）。
     */
    public boolean isValidScene(String scene) {
        if (scene == null || scene.isBlank()) {
            return false;
        }
        if ("poster".equals(scene)) {
            return true;
        }
        return partnerSourceMapper.existsByCode(scene) != null;
    }

    // ── 私有方法 ──

    /**
     * 归一化目标小程序：仅剩家晤。兼容旧 admin 提交的 null / parent_type / both，
     * 一律落 family_meeting；未知值报错。
     */
    private String normalizeTargetApps(Object raw) {
        if (raw == null) {
            return APP_FAMILY_MEETING;
        }
        List<String> apps = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o != null) {
                    apps.add(String.valueOf(o).trim());
                }
            }
        } else {
            apps.add(String.valueOf(raw).trim());
        }
        apps.removeIf(String::isBlank);
        if (apps.isEmpty()) {
            throw new RuntimeException("至少选择一个目标小程序");
        }
        for (String app : apps) {
            if (!"parent_type".equals(app) && !"both".equals(app) && !APP_FAMILY_MEETING.equals(app)) {
                throw new RuntimeException("目标小程序非法: " + app);
            }
        }
        return APP_FAMILY_MEETING;
    }

    /** 分配下一个最短可用短码：bd_001..bd_999 取最小未占用 */
    private String nextCode(List<String> existing, String prefix) {
        Set<Integer> used = new HashSet<>();
        for (String code : existing) {
            if (code != null && code.startsWith(prefix)) {
                try {
                    used.add(Integer.parseInt(code.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // 非数字后缀的脏数据跳过
                }
            }
        }
        for (int i = 1; i <= 999; i++) {
            if (!used.contains(i)) {
                return String.format("%s%03d", prefix, i);
            }
        }
        throw new RuntimeException("归因码已用尽（超过999个）");
    }

    /**
     * 按归因码聚合计数行（code/cnt）。
     */
    private Map<String, Long> aggregateCodeCount(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object code = row.get("code");
            Object cnt = row.get("cnt");
            if (code == null || cnt == null) {
                continue;
            }
            map.merge(String.valueOf(code), ((Number) cnt).longValue(), Long::sum);
        }
        return map;
    }

    private Map<String, Object> toMap(FmPartnerSource s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("partnerName", s.getPartnerName());
        m.put("sceneCode", s.getSceneCode());
        m.put("refCode", s.getRefCode());
        m.put("channelType", s.getChannelType());
        m.put("targetApps", s.getTargetApps());
        m.put("status", s.getStatus());
        m.put("remark", s.getRemark());
        m.put("createdAt", s.getCreatedAt() != null ? s.getCreatedAt().format(DATETIME_FORMAT) : "");
        return m;
    }
}
