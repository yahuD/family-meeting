package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.VoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 语音控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/api/v1/voice")
public class VoiceController extends BaseController {

    @Autowired
    private VoiceService voiceService;

    /**
     * 语音转写
     */
    @PostMapping("/transcribe")
    public AjaxResult transcribe(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "duration", defaultValue = "0") int duration) {
        try {
            String transcript = voiceService.transcribe(file, duration);
            Map<String, Object> data = new HashMap<>();
            data.put("transcript", transcript);
            data.put("duration", duration);
            return success(data);
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        } catch (Exception e) {
            logger.error("语音转写失败", e);
            return error("语音转写失败，请稍后重试");
        }
    }
}
