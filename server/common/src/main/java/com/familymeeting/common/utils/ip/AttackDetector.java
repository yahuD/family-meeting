package com.familymeeting.common.utils.ip;

import java.util.regex.Pattern;

/**
 * 攻击特征检测工具
 * <p>
 * 检测请求参数中是否包含高置信度攻击特征（JNDI注入、SQL注入探测、命令注入等）。
 * 这些特征绝不可能出现在正常用户请求中，匹配后可用于触发 IP 黑名单封禁。
 *
 * @author familymeeting
 */
public class AttackDetector {

    /** 攻击类型常量 */
    public static final String TYPE_JNDI_INJECTION = "JNDI_INJECTION";
    public static final String TYPE_SQL_INJECTION = "SQL_INJECTION";
    public static final String TYPE_PATH_TRAVERSAL = "PATH_TRAVERSAL";
    public static final String TYPE_COMMAND_INJECTION = "COMMAND_INJECTION";

    /**
     * 高置信度攻击特征正则
     * 这些模式绝不可能出现在正常用户请求中，误杀概率极低
     */
    private static final PatternRule[] PATTERNS = {
        // ── JNDI / Log4Shell 注入 ──
        new PatternRule(Pattern.compile("\\$\\{jndi:", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),
        new PatternRule(Pattern.compile("\\$\\{lower:", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),
        new PatternRule(Pattern.compile("\\$\\{upper:", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),
        new PatternRule(Pattern.compile("\\$\\{java\\.", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),
        new PatternRule(Pattern.compile("rmi://", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),
        new PatternRule(Pattern.compile("ldaps?://", Pattern.CASE_INSENSITIVE), TYPE_JNDI_INJECTION),

        // ── SQL 注入探测特征 ──
        new PatternRule(Pattern.compile("\\bSLEEP\\s*\\(\\s*\\d", Pattern.CASE_INSENSITIVE), TYPE_SQL_INJECTION),
        new PatternRule(Pattern.compile("\\bBENCHMARK\\s*\\(\\s*\\d", Pattern.CASE_INSENSITIVE), TYPE_SQL_INJECTION),
        new PatternRule(Pattern.compile("UNION\\s+(ALL\\s+)?SELECT\\b", Pattern.CASE_INSENSITIVE), TYPE_SQL_INJECTION),
        new PatternRule(Pattern.compile("'\\s*OR\\s+'1'\\s*=\\s*'1", Pattern.CASE_INSENSITIVE), TYPE_SQL_INJECTION),
        new PatternRule(Pattern.compile("\\bEXEC\\s*\\(.*xp_cmdshell", Pattern.CASE_INSENSITIVE), TYPE_SQL_INJECTION),

        // ── 路径遍历 ──
        new PatternRule(Pattern.compile("(?:[.][.][\\\\/]){2,}"), TYPE_PATH_TRAVERSAL),

        // ── Shell 命令注入探测 ──
        new PatternRule(Pattern.compile("[;&|`]\\s*(?:cat|ls|dir|wget|curl|ping|nslookup|cmd\\.exe|/bin/(?:ba)?sh|powershell|whoami)\\b", Pattern.CASE_INSENSITIVE), TYPE_COMMAND_INJECTION),
        new PatternRule(Pattern.compile("java\\.lang\\.(?:Runtime|ProcessBuilder)", Pattern.CASE_INSENSITIVE), TYPE_COMMAND_INJECTION),
    };

    private AttackDetector() {
        // 工具类，禁止实例化
    }

    /**
     * 检查字符串值是否包含攻击特征
     *
     * @param value 待检测的字符串值
     * @return 匹配的攻击类型，如果未匹配则返回 null
     */
    public static String detect(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        for (PatternRule rule : PATTERNS) {
            if (rule.pattern.matcher(value).find()) {
                return rule.attackType;
            }
        }
        return null;
    }

    /**
     * 批量检查多个字符串值
     *
     * @param values 待检测的字符串值数组
     * @return 第一个匹配的攻击类型，如果全部未匹配则返回 null
     */
    public static String detectAny(String... values) {
        if (values == null) return null;
        for (String value : values) {
            String result = detect(value);
            if (result != null) return result;
        }
        return null;
    }

    /**
     * 内部规则记录
     */
    private record PatternRule(Pattern pattern, String attackType) {}
}
