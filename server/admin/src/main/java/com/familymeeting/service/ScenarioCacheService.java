package com.familymeeting.service;

import com.familymeeting.common.core.redis.RedisCache;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 场景卡片 AI 回复缓存服务。
 * 按 (scenarioId, ageBucket) 缓存预生成的 AI 回复，实现场景卡片秒开。
 */
@Service
public class ScenarioCacheService {

    private static final Logger log = LoggerFactory.getLogger(ScenarioCacheService.class);

    private static final String CACHE_KEY_PREFIX = "scenario:cache:";
    private static final int CACHE_TTL_SECONDS = (int) TimeUnit.DAYS.toSeconds(7);

    @Autowired
    private RedisCache redisCache;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 将年龄映射到年龄桶。
     * 0=通用模式, 1=0-2岁, 2=3-5岁, 3=6-8岁, 4=9-12岁, 5=13+岁
     */
    public int getAgeBucket(Integer age) {
        if (age == null || age <= 0) return 0;
        if (age <= 2) return 1;
        if (age <= 5) return 2;
        if (age <= 8) return 3;
        if (age <= 12) return 4;
        return 5;
    }

    public String buildCacheKey(int scenarioId, int ageBucket) {
        return CACHE_KEY_PREFIX + scenarioId + ":" + ageBucket;
    }

    /**
     * 从 Redis 读取缓存的 AI 回复。
     * @return {"insights":{...}, "content":"..."} 或 null
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getCachedResponse(int scenarioId, int ageBucket) {
        String key = buildCacheKey(scenarioId, ageBucket);
        try {
            String json = redisCache.getCacheObject(key);
            if (json == null) return null;
            Map<String, Object> cached = objectMapper.readValue(json, Map.class);
            log.info("场景缓存命中: scenarioId={}, ageBucket={}", scenarioId, ageBucket);
            return cached;
        } catch (JsonProcessingException e) {
            log.warn("场景缓存 JSON 解析失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 将 AI 回复写入 Redis 缓存。
     */
    public void cacheResponse(int scenarioId, int ageBucket, Map<String, Object> insights, String content) {
        String key = buildCacheKey(scenarioId, ageBucket);
        try {
            Map<String, Object> entry = Map.of(
                "insights", insights != null ? insights : Map.of(),
                "content", content != null ? content : ""
            );
            String json = objectMapper.writeValueAsString(entry);
            redisCache.setCacheObject(key, json, CACHE_TTL_SECONDS, TimeUnit.SECONDS);
            log.info("场景缓存写入成功: scenarioId={}, ageBucket={}, contentLen={}",
                scenarioId, ageBucket, content != null ? content.length() : 0);
        } catch (JsonProcessingException e) {
            log.warn("场景缓存 JSON 序列化失败: key={}", key, e);
        }
    }

    /**
     * 获取已缓存的键列表（供管理端查询）。
     */
    @SuppressWarnings("unchecked")
    public Collection<String> getCachedKeys() {
        return redisCache.redisTemplate.keys(CACHE_KEY_PREFIX + "*");
    }

    /**
     * 清除所有场景缓存。
     */
    public void clearAll() {
        Collection<String> keys = getCachedKeys();
        if (keys != null && !keys.isEmpty()) {
            redisCache.deleteObject(keys);
            log.info("已清除所有场景缓存: count={}", keys.size());
        }
    }
}
