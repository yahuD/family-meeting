package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.system.domain.SysConfig;
import com.familymeeting.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * App全局配置控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/app")
public class AppConfigController extends BaseController {

    @Autowired
    private ISysConfigService configService;

    private static final String AI_CHAT_KEY = "app.ai_chat_enabled";

    /**
     * 获取小程序功能开关 — 公开访问，无需登录
     */
    @GetMapping("/config")
    @Anonymous
    public AjaxResult getConfig() {
        String val = configService.selectConfigByKey(AI_CHAT_KEY);
        boolean enabled = !"false".equalsIgnoreCase(val);
        return success(Map.of("aiChatEnabled", enabled));
    }

    /**
     * 管理端 — 获取 AI 开关详情（含 configId）
     */
    @GetMapping("/admin/ai-chat-switch")
    public AjaxResult getAiChatSwitch() {
        SysConfig query = new SysConfig();
        query.setConfigKey(AI_CHAT_KEY);
        List<SysConfig> list = configService.selectConfigList(query);
        if (list.isEmpty()) {
            return success(Map.of("configId", 0, "configValue", "true"));
        }
        SysConfig cfg = list.get(0);
        return success(Map.of(
            "configId", cfg.getConfigId(),
            "configValue", cfg.getConfigValue()
        ));
    }

    /**
     * 管理端 — 更新 AI 开关
     */
    @PutMapping("/admin/ai-chat-switch")
    public AjaxResult updateAiChatSwitch(@RequestBody Map<String, Object> body) {
        Long configId = body.get("configId") != null
            ? Long.valueOf(body.get("configId").toString()) : null;
        String configValue = body.get("configValue") != null
            ? body.get("configValue").toString() : "true";

        SysConfig cfg = new SysConfig();
        cfg.setConfigId(configId);
        cfg.setConfigKey(AI_CHAT_KEY);
        cfg.setConfigValue(configValue);
        configService.updateConfig(cfg);

        // 刷新缓存，让小程序侧即时生效
        configService.resetConfigCache();

        return success("ok");
    }
}
