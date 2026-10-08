package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.framework.config.ServerConfig;
import com.familymeeting.service.ObservationService;
import com.familymeeting.service.WechatService;
import com.familymeeting.web.domain.FmChildObservation;
import com.familymeeting.web.mapper.FmMessageObservationRefMapper;
import com.familymeeting.web.model.ObservationRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 孩子观察记录控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/observations")
public class ObservationController extends BaseController {

    @Autowired
    private ObservationService observationService;

    @Autowired
    private ServerConfig serverConfig;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private FmMessageObservationRefMapper observationRefMapper;

    /**
     * 创建观察记录
     */
    @PostMapping
    public AjaxResult create(@Valid @RequestBody ObservationRequest request) {
        try {
            Long userId = getUserId();

            // 内容安全检测
            String openid = getLoginUser().getUsername();
            if (!wechatService.msgSecCheck(openid, request.getContent(), 4)) {
                return error("内容含违规信息，请修改后重新提交");
            }

            FmChildObservation observation = observationService.create(userId, request);
            return success(observation);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 获取观察记录列表
     */
    @GetMapping
    public AjaxResult list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long userId = getUserId();
        List<FmChildObservation> list;
        if (date != null) {
            list = observationService.listByUserAndDate(userId, date);
        } else {
            list = observationService.listByUser(userId);
        }
        return success(list);
    }

    /**
     * 更新观察记录
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @Valid @RequestBody ObservationRequest request) {
        try {
            Long userId = getUserId();

            // 内容安全检测
            String openid = getLoginUser().getUsername();
            if (!wechatService.msgSecCheck(openid, request.getContent(), 4)) {
                return error("内容含违规信息，请修改后重新提交");
            }

            FmChildObservation observation = observationService.update(userId, id, request);
            return success(observation);
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 删除观察记录
     */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        try {
            Long userId = getUserId();
            observationService.delete(userId, id);
            return success("删除成功");
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 检查今日是否已有记录
     */
    @GetMapping("/today-check")
    public AjaxResult hasTodayRecord() {
        Long userId = getUserId();
        boolean hasRecord = observationService.hasTodayRecord(userId);
        return success(hasRecord);
    }

    /**
     * 获取当前用户被 AI 引用过的观察记录 ID 列表
     */
    @GetMapping("/referenced-ids")
    public AjaxResult getReferencedIds() {
        Long userId = getUserId();
        List<Long> ids = observationRefMapper.findReferencedObservationIds(userId);
        return success(ids);
    }

    /**
     * 上传观察记录照片
     */
    @PostMapping("/upload-image")
    public AjaxResult uploadImage(@RequestParam(value = "file", required = false) MultipartFile file) {
        // required=false + 判空：客户端偶发发出非 multipart 空请求（如微信临时文件被回收），
        // 在此拦截并给出明确提示，不再抛 MultipartException 走异常兜底
        if (file == null || file.isEmpty()) {
            logger.warn("照片上传未收到文件（可能为非 multipart 空请求）");
            return error("未收到照片文件，请重试");
        }
        try {
            Long userId = getUserId();

            // 图片安全检测
            String openid = getLoginUser().getUsername();
            if (!wechatService.imgSecCheck(openid, file.getBytes())) {
                return error("图片含违规内容，请更换后重新上传");
            }

            Map<String, String> urls = observationService.uploadImage(userId, file);
            String domain = serverConfig.getUrl();
            urls.put("imageUrl", domain + urls.get("imageUrl"));
            urls.put("thumbUrl", domain + urls.get("thumbUrl"));
            return success(urls);
        } catch (IOException e) {
            logger.error("照片上传失败", e);
            return error("照片上传失败，请稍后重试");
        } catch (Exception e) {
            logger.error("照片上传异常", e);
            return error("照片上传失败，请稍后重试");
        }
    }
}
