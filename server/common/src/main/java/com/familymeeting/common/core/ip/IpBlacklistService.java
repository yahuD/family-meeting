package com.familymeeting.common.core.ip;

import com.familymeeting.common.core.redis.RedisCache;
import com.familymeeting.common.utils.ip.IpUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * IP 黑名单管理服务
 * <p>
 * 基于 Redis 实现自动过期的 IP 黑名单。封禁的 IP 在 TTL 内无法访问任何接口。
 * 内网 IP 和本地回环地址永不被封禁。
 *
 * @author familymeeting
 */
@Component
public class IpBlacklistService {

    private static final Logger log = LoggerFactory.getLogger(IpBlacklistService.class);

    /** Redis 键前缀 */
    static final String REDIS_KEY_PREFIX = "ip_blacklist:";

    /** 默认封禁时长（小时） */
    private static final int DEFAULT_TTL_HOURS = 1;

    @Autowired
    private RedisCache redisCache;

    /**
     * 封禁指定 IP
     *
     * @param ip     客户端 IP
     * @param reason 封禁原因（攻击类型）
     */
    public void block(String ip, String reason) {
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            return;
        }

        // 内网/本地 IP 不封禁
        if (IpUtils.internalIp(ip)) {
            log.debug("跳过内网IP封禁: ip={}", ip);
            return;
        }

        String value = String.format("{\"reason\":\"%s\",\"blockedAt\":\"%s\"}",
                reason != null ? reason : "UNKNOWN",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        String key = REDIS_KEY_PREFIX + ip;
        try {
            redisCache.setCacheObject(key, value, DEFAULT_TTL_HOURS, TimeUnit.HOURS);
            log.warn("IP已加入黑名单: ip={}, reason={}, ttl={}h", ip, reason, DEFAULT_TTL_HOURS);
        } catch (Exception e) {
            log.error("封禁IP失败: ip={}, reason={}", ip, reason, e);
        }
    }

    /**
     * 检查 IP 是否在黑名单中
     *
     * @param ip 客户端 IP
     * @return true 表示已封禁
     */
    public boolean isBlocked(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }

        // 内网 IP 始终放行
        if (IpUtils.internalIp(ip)) {
            return false;
        }

        try {
            return redisCache.hasKey(REDIS_KEY_PREFIX + ip);
        } catch (Exception e) {
            log.error("检查IP黑名单异常: ip={}", ip, e);
            // Redis 不可用时放行（fail-open）
            return false;
        }
    }

    /**
     * 手动解封指定 IP
     *
     * @param ip 客户端 IP
     */
    public void unblock(String ip) {
        if (ip == null || ip.isEmpty()) {
            return;
        }
        try {
            redisCache.deleteObject(REDIS_KEY_PREFIX + ip);
            log.info("IP已手动解封: ip={}", ip);
        } catch (Exception e) {
            log.error("解封IP失败: ip={}", ip, e);
        }
    }
}
