package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.framework.config.ServerConfig;
import com.familymeeting.service.ObservationService;
import com.familymeeting.web.domain.FmChildObservation;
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

    /**
     * 创建观察记录
     */
    @PostMapping
    public AjaxResult create(@Valid @RequestBody ObservationRequest request) {
        try {
            Long userId = getUserId();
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
     * 上传观察记录照片
     */
    @PostMapping("/upload-image")
    public AjaxResult uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            Long userId = getUserId();
            Map<String, String> urls = observationService.uploadImage(userId, file);
            String domain = serverConfig.getUrl();
            urls.put("imageUrl", domain + urls.get("imageUrl"));
            urls.put("thumbUrl", domain + urls.get("thumbUrl"));
            return success(urls);
        } catch (IOException e) {
            return error("照片上传失败: " + e.getMessage());
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }
}
