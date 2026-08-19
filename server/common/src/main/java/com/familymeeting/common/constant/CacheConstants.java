package com.familymeeting.common.constant;

/**
 * 缓存的key 常量
 * 
 * @author ruoyi
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * IP 黑名单 redis key
     */
    public static final String IP_BLACKLIST_KEY = "ip_blacklist:";

    /**
     * 风格日记周报缓存 key (style_diary:{userId}:{weekStart})
     */
    public static final String STYLE_DIARY_KEY = "style_diary:";

    /**
     * 风格日记生成中标记 key (style_diary:pending:{userId}:{weekStart})，防并发重复调用 AI
     */
    public static final String STYLE_DIARY_PENDING_KEY = "style_diary:pending:";

    /**
     * 风格预言缓存 key (style_oracle:{userId}:{primaryStyle}:{childAge})
     */
    public static final String STYLE_ORACLE_KEY = "style_oracle:";

    /**
     * 场景多视角缓存 key (scenario:perspective:{scenarioId}:{selectedOption}:{perspective})
     */
    public static final String SCENARIO_PERSPECTIVE_KEY = "scenario:perspective:";

    /**
     * 场景风格穿越缓存 key (scenario:whatif:{scenarioId}:{selectedOption}:{alternativeOption})
     */
    public static final String SCENARIO_WHATIF_KEY = "scenario:whatif:";

    /**
     * 双人剧场 AI 结果缓存 key (duet:scene:{styleA}:{styleB}:{scenarioId})，TTL 30 天
     */
    public static final String DUET_SCENE_KEY = "duet:scene:";

    /**
     * 海报小程序码缓存 key (poster_qrcode:poster)，TTL 30 天
     */
    public static final String POSTER_QRCODE_KEY = "poster_qrcode:";
}
