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

    /** 目标小程序取值：parent_type=父母型格 / family_meeting=家晤 / both=两端共用（对齐 channel_type 语义） */
    private static final String APP_PARENT_TYPE = "parent_type";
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
     * 号主列表（含每号注册数 / 测评完成数，scene_code 与 ref_code 两个码的归因合并计数；
     * 另附 countsByApp 分端明细：{parent_type:{register,assessed}, family_meeting:{...}}）。
     */
    public List<Map<String, Object>> listForAdmin() {
        Map<String, Long> register = aggregateCodeCount(partnerSourceMapper.countRegisterBySourceChannel());
        Map<String, Long> assessed = aggregateCodeCount(partnerSourceMapper.countAssessedBySourceChannel());

        List<Map<String, Object>> result = new ArrayList<>();
        for (FmPartnerSource s : partnerSourceMapper.findAll()) {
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

            Map<String, Object> countsByApp = new LinkedHashMap<>();
            for (String app : List.of(APP_PARENT_TYPE, APP_FAMILY_MEETING)) {
                long appReg = 0, appAss = 0;
                if (s.getSceneCode() != null) {
                    appReg += register.getOrDefault(s.getSceneCode() + "|" + app, 0L);
                    appAss += assessed.getOrDefault(s.getSceneCode() + "|" + app, 0L);
                }
                if (s.getRefCode() != null) {
                    appReg += register.getOrDefault(s.getRefCode() + "|" + app, 0L);
                    appAss += assessed.getOrDefault(s.getRefCode() + "|" + app, 0L);
                }
                Map<String, Object> one = new LinkedHashMap<>();
                one.put("register", appReg);
                one.put("assessed", appAss);
                countsByApp.put(app, one);
            }
            m.put("countsByApp", countsByApp);
            result.add(m);
        }
        return result;
    }

    /**
     * 归因总览统计：合作号主数 / 合作中 / 累计注册 / 累计测评完成。
     */
    public Map<String, Object> stats() {
        List<Map<String, Object>> rows = listForAdmin();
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
     * scene 是否可用于生成归因码（不限端）：默认海报 poster 或号主表已占用（任意状态，含已暂停/结束以支持预览）。
     */
    public boolean isValidScene(String scene) {
        return isValidScene(scene, null);
    }

    /**
     * scene 对某目标小程序是否有效：poster 海报码仅属父母型格；号主码需 target_apps 覆盖该端。
     *
     * @param app parent_type / family_meeting；null=不限端（任意端有效即可）
     */
    public boolean isValidScene(String scene, String app) {
        if (scene == null || scene.isBlank()) {
            return false;
        }
        if ("poster".equals(scene)) {
            return !APP_FAMILY_MEETING.equals(app);
        }
        return app == null
            ? partnerSourceMapper.existsByCode(scene) != null
            : partnerSourceMapper.existsByCodeForApp(scene, app) != null;
    }

    /** 归一化目标端取值：非 family_meeting 一律按 parent_type（与存量语义一致） */
    public static String normalizeApp(String app) {
        return APP_FAMILY_MEETING.equals(app) ? APP_FAMILY_MEETING : APP_PARENT_TYPE;
    }

    // ── 私有方法 ──

    /**
     * 归一化目标小程序多选（JSON 数组或单值字符串）为存储值：
     * 双选=both / 单选=该值 / 空=报错 / null 缺省=parent_type（兼容旧调用与存量语义）。
     */
    private String normalizeTargetApps(Object raw) {
        if (raw == null) {
            return APP_PARENT_TYPE;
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
        boolean pt = apps.contains(APP_PARENT_TYPE);
        boolean fm = apps.contains(APP_FAMILY_MEETING);
        if (apps.size() > (pt ? 1 : 0) + (fm ? 1 : 0)) {
            throw new RuntimeException("目标小程序非法: " + apps);
        }
        if (pt && fm) {
            return "both";
        }
        if (pt) {
            return APP_PARENT_TYPE;
        }
        if (fm) {
            return APP_FAMILY_MEETING;
        }
        throw new RuntimeException("至少选择一个目标小程序");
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
     * 聚合分端计数行（code/app/cnt）为双键 map：
     * "code"=不分端的总数，"code|app"=分端数。
     */
    private Map<String, Long> aggregateCodeCount(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object code = row.get("code");
            Object cnt = row.get("cnt");
            if (code == null || cnt == null) {
                continue;
            }
            long count = ((Number) cnt).longValue();
            String key = String.valueOf(code);
            map.merge(key, count, Long::sum);
            Object app = row.get("app");
            if (app != null) {
                map.merge(key + "|" + app, count, Long::sum);
            }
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
