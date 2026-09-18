package com.familymeeting.service;

import com.familymeeting.common.constant.CacheConstants;
import com.familymeeting.common.core.redis.RedisCache;
import com.familymeeting.web.config.WechatProperties;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 微信服务 — access_token 管理 + 内容安全检测
 */
@Service
public class WechatService {

    private static final Logger log = LoggerFactory.getLogger(WechatService.class);

    private static final String TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";
    private static final String MSG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/msg_sec_check?access_token=%s";
    private static final String IMG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/img_sec_check?access_token=%s";
    private static final String GET_UNLIMITED_URL = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=%s";

    private static final String REDIS_KEY_ACCESS_TOKEN = "wechat:access_token";
    private static final int TOKEN_EXPIRE_SECONDS = 7000; // 提前200秒过期，实际7200秒
    private static final int QRCODE_EXPIRE_DAYS = 30; // 海报小程序码缓存 30 天

    /** 归因 scene 白名单：字母数字/短横线/下划线，长度 1-32（对齐 getwxacodeunlimit scene 限制） */
    private static final Pattern POSTER_SCENE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    @Autowired
    private WechatProperties wechatProperties;

    @Autowired
    private RedisCache redisCache;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取微信 access_token（带 Redis 缓存），默认家晤小程序
     */
    public String getAccessToken() {
        return getAccessToken("family_meeting");
    }

    /**
     * 获取微信 access_token（带 Redis 缓存），按小程序来源区分。
     * family_meeting=家晤（默认，内容安全检测等），parent_type=父母型格（小程序码等）。
     * 不同小程序的 token 必须用各自的 appid/secret 换取，且 Redis key 隔离。
     */
    public String getAccessToken(String appSource) {
        boolean isParentType = "parent_type".equals(appSource);
        String redisKey = isParentType ? REDIS_KEY_ACCESS_TOKEN + ":parent_type" : REDIS_KEY_ACCESS_TOKEN;
        String appid = isParentType ? wechatProperties.getParentTypeAppid() : wechatProperties.getAppid();
        String secret = isParentType ? wechatProperties.getParentTypeSecret() : wechatProperties.getSecret();

        String cached = redisCache.getCacheObject(redisKey);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }

        String url = String.format(TOKEN_URL, appid, secret);
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);

            if (result.containsKey("errcode")) {
                log.error("获取 access_token 失败: appSource={}, result={}", appSource, result);
                return null;
            }

            String token = (String) result.get("access_token");
            Integer expiresIn = (Integer) result.get("expires_in");
            int ttl = expiresIn != null ? expiresIn - 200 : TOKEN_EXPIRE_SECONDS;
            redisCache.setCacheObject(redisKey, token, ttl, TimeUnit.SECONDS);
            log.info("access_token 已刷新: appSource={}, 有效期 {} 秒", appSource, ttl);
            return token;
        } catch (Exception e) {
            log.error("获取 access_token 异常: appSource={}", appSource, e);
            return null;
        }
    }

    /**
     * 文本内容安全检测
     *
     * @param openid  用户 openid
     * @param content 待检测文本
     * @param scene   场景: 1=资料 2=评论 3=论坛 4=社交日志
     * @return true=通过, false=违规
     */
    public boolean msgSecCheck(String openid, String content, int scene) {
        log.info("内容安全检测开始: openid={}, scene={}, contentLen={}", openid, scene, content.length());
        String token = getAccessToken();
        if (token == null) {
            log.warn("access_token 不可用，跳过内容安全检测");
            return true;
        }

        String url = String.format(MSG_SEC_CHECK_URL, token);
        try {
            Map<String, Object> body = Map.of(
                "openid", openid,
                "scene", scene,
                "version", 2,
                "content", content
            );
            String json = objectMapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);

            int errcode = ((Number) result.getOrDefault("errcode", 0)).intValue();
            if (errcode == 0) {
                Object traceId = result.get("trace_id");
                log.info("内容安全检测通过: openid={}, scene={}, traceId={}, contentLen={}", openid, scene, traceId, content.length());
                return true;
            }

            // 87014 = 内容确实违规，其他错误码（token过期、频率限制等）应放行
            if (errcode == 87014) {
                String label = result.getOrDefault("result", Map.of()).toString();
                log.warn("内容安全检测不通过（内容违规）: openid={}, scene={}, errcode={}, label={}, content={}",
                    openid, scene, errcode, label, truncate(content, 80));
                return false;
            }

            // API 自身错误（40001 token无效、45011 频率限制等）— 放行，不阻塞用户
            log.warn("内容安全检测 API 返回非违规错误码: openid={}, scene={}, errcode={}, result={}",
                openid, scene, errcode, result);
            return true;
        } catch (Exception e) {
            log.error("内容安全检测异常", e);
            return true; // 异常时放行，避免阻塞正常功能
        }
    }

    /**
     * 异步内容安全检测 — 乐观通过策略，不阻塞主流程。
     * 审核不通过时记录日志，后续可扩展为标记消息/通知管理员。
     */
    @Async
    public void msgSecCheckAsync(String openid, String content, int scene) {
        if (!msgSecCheck(openid, content, scene)) {
            log.warn("异步内容安全检测不通过: openid={}, scene={}, content={}",
                openid, scene, truncate(content, 80));
        }
    }

    /**
     * 图片内容安全检测
     *
     * @param openid    用户 openid
     * @param imageData 图片文件字节数据
     * @return true=通过, false=违规
     */
    public boolean imgSecCheck(String openid, byte[] imageData) {
        log.info("图片安全检测开始: openid={}, size={}b", openid, imageData.length);
        String token = getAccessToken();
        if (token == null) {
            log.warn("access_token 不可用，跳过图片安全检测");
            return true;
        }

        String url = String.format(IMG_SEC_CHECK_URL, token);
        try {
            // 手动构建 multipart/form-data
            String boundary = "----WechatImgSecCheck" + System.currentTimeMillis();
            byte[] body = buildMultipartBody(boundary, "media", imageData, openid);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);

            int errcode = ((Number) result.getOrDefault("errcode", 0)).intValue();
            if (errcode == 0) {
                log.info("图片安全检测通过: openid={}, size={}b", openid, imageData.length);
                return true;
            }

            log.warn("图片安全检测不通过: openid={}, errcode={}, result={}", openid, errcode,
                result.getOrDefault("result", ""));
            return false;
        } catch (Exception e) {
            log.error("图片安全检测异常", e);
            return true;
        }
    }

    /**
     * 生成默认海报小程序码（scene=poster），兼容既有调用。
     */
    public byte[] getPosterQrcode() {
        return getPosterQrcode("poster");
    }

    /**
     * 生成测评海报小程序码（父母型格端），兼容既有调用。
     *
     * @param scene 归因来源短码；非法值回退 poster
     * @return 小程序码 PNG 字节数组；失败返回 null
     */
    public byte[] getPosterQrcode(String scene) {
        return getPosterQrcode(scene, "parent_type");
    }

    /**
     * 生成归因/海报小程序码，带 Redis 缓存 30 天，按目标小程序分别生成——
     * 码所属小程序必须与 access_token 的 appid 匹配，同一 scene 两端各一张码图。
     * scene 支持归因短码（poster=默认海报 / bd_001 / pub_001 等），缓存 key 按端+scene 隔离。
     *
     * @param scene 归因来源短码；非法值回退 poster
     * @param app   目标小程序：parent_type=父母型格(缺省,落地 pages/index/index) / family_meeting=家晤(落地 pages/chat/chat)
     * @return 小程序码 PNG 字节数组；失败返回 null
     */
    public byte[] getPosterQrcode(String scene, String app) {
        boolean fam = "family_meeting".equals(app);
        String safeScene = (scene == null || scene.isBlank()) ? "poster" : scene.trim();
        if (!POSTER_SCENE_PATTERN.matcher(safeScene).matches()) {
            log.warn("非法 scene 参数，回退 poster: {}", safeScene);
            safeScene = "poster";
        }
        // v2：落地页为各自 tabBar 首页；父母型格沿用 poster:v2 老 key（存量缓存不失效），家晤新起 fam:v2 key
        String cacheKey = CacheConstants.POSTER_QRCODE_KEY + (fam ? "fam:v2:" : "poster:v2:") + safeScene;
        String cached = redisCache.getCacheObject(cacheKey);
        if (cached != null && !cached.isEmpty()) {
            return Base64.getDecoder().decode(cached);
        }

        String appSource = fam ? "family_meeting" : "parent_type";
        String token = getAccessToken(appSource);
        if (token == null) {
            log.error("生成海报小程序码失败: {} access_token 不可用", appSource);
            return null;
        }

        String url = String.format(GET_UNLIMITED_URL, token);
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("scene", safeScene);
            // tabBar 首页：扫码进入显示底部 tabbar（父母型格=探索首页 / 家晤=对话首页）
            body.put("page", fam ? "pages/chat/chat" : "pages/index/index");
            body.put("width", 1000); // 高清源图，前端缩放绘制到海报时保持锐利可扫
            String json = objectMapper.writeValueAsString(body);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            byte[] data = response.body();
            // getUnlimited 成功返回图片二进制；失败返回 JSON 错误（以 { 开头）
            if (isJsonError(data)) {
                log.error("生成海报小程序码失败: {}",
                    new String(data, java.nio.charset.StandardCharsets.UTF_8));
                return null;
            }

            redisCache.setCacheObject(cacheKey,
                Base64.getEncoder().encodeToString(data), QRCODE_EXPIRE_DAYS, TimeUnit.DAYS);
            log.info("海报小程序码已生成并缓存，大小 {} 字节", data.length);
            return data;
        } catch (Exception e) {
            log.error("生成海报小程序码异常", e);
            return null;
        }
    }

    /** 微信接口成功返回图片二进制，失败返回 JSON 错误（以 { 开头） */
    private boolean isJsonError(byte[] data) {
        return data != null && data.length > 0 && data[0] == '{';
    }

    private byte[] buildMultipartBody(String boundary, String fieldName, byte[] fileData, String openid) {
        String lineEnd = "\r\n";
        String twoHyphens = "--";

        try {
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();

            // part header
            String header = twoHyphens + boundary + lineEnd
                + "Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"image.jpg\"" + lineEnd
                + "Content-Type: image/jpeg" + lineEnd + lineEnd;
            bos.write(header.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            bos.write(fileData);
            bos.write((lineEnd + twoHyphens + boundary + twoHyphens + lineEnd)
                .getBytes(java.nio.charset.StandardCharsets.UTF_8));

            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("构建 multipart body 失败", e);
        }
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "null";
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "...";
    }
}
