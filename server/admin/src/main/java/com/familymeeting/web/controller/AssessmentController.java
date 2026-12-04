package com.familymeeting.web.controller;

import com.familymeeting.common.annotation.Anonymous;
import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.AssessmentService;
import com.familymeeting.service.PartnerSourceService;
import com.familymeeting.service.WechatService;
import com.familymeeting.web.model.AssessmentSubmitRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户自助测评控制器（育儿风格探索）
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/assessments")
public class AssessmentController extends BaseController {

    @Autowired
    private AssessmentService assessmentService;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private PartnerSourceService partnerSourceService;

    /**
     * 提交测评
     */
    @PostMapping
    public AjaxResult submit(@Valid @RequestBody AssessmentSubmitRequest request) {
        try {
            Long userId = getUserId();
            Map<String, Object> result = assessmentService.submit(userId, request);
            return success(result);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取当前用户最新测评结果（未测过 data 为 null）
     */
    @GetMapping("/latest")
    public AjaxResult latest(@RequestParam(defaultValue = AssessmentService.TYPE_PARENTING_STYLE) String type) {
        Long userId = getUserId();
        return success(assessmentService.getLatest(userId, type));
    }

    /**
     * 测评海报小程序码（PNG 图片）— 供结果页分享海报绘制，也供管理端下载号主归因码。
     * scene 支持归因短码（poster=默认海报 / bd_001 / pub_001 等），默认 poster。
     * 非空 scene 必须是默认海报或号主表已占用，防止匿名枚举未知码。
     * app 参数仅为兼容旧调用保留，统一出家晤码。
     */
    @GetMapping("/poster-qrcode")
    @Anonymous
    public ResponseEntity<byte[]> posterQrcode(@RequestParam(required = false) String scene,
                                               @RequestParam(required = false) String app) {
        if (scene != null && !scene.isBlank() && !partnerSourceService.isValidScene(scene)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        byte[] qrcode = wechatService.getPosterQrcode(scene);
        if (qrcode == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "image/png")
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(qrcode);
    }

    // ── 管理端 ──

    /**
     * 管理端：指定用户最新测评结果 + 累计测评次数
     */
    @GetMapping("/admin/latest/{userId}")
    public AjaxResult adminLatest(@PathVariable Long userId) {
        return success(assessmentService.getLatestForAdmin(userId));
    }

    /**
     * 管理端：批量查询多用户最新主导风格（用户列表页风格列）
     */
    @GetMapping("/admin/styles")
    public AjaxResult adminStyles(@RequestParam String userIds) {
        List<Long> ids = new ArrayList<>();
        for (String part : userIds.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                try {
                    ids.add(Long.parseLong(trimmed));
                } catch (NumberFormatException ignored) {
                    // 跳过非法 ID
                }
            }
        }
        return success(assessmentService.getStylesByUserIds(ids));
    }

    /**
     * 管理端：测评总览列表（每用户最新一条，支持风格/来源筛选）
     */
    @GetMapping("/admin/list")
    public AjaxResult adminList(
            @RequestParam(required = false) String style,
            @RequestParam(required = false) String appSource,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return success(assessmentService.listAllForAdmin(style, appSource, page, pageSize));
    }

    /**
     * 管理端：风格分布统计
     */
    @GetMapping("/admin/stats")
    public AjaxResult adminStats() {
        return success(assessmentService.getAdminStats());
    }
}
