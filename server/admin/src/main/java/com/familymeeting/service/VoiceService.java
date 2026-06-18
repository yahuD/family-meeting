package com.familymeeting.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 语音服务（目前为模拟实现）
 *
 * @author familymeeting
 */
@Service
public class VoiceService {

    private static final Logger log = LoggerFactory.getLogger(VoiceService.class);

    // 模拟存储转写结果
    private final Map<String, String> transcriptStore = new ConcurrentHashMap<>();

    /**
     * 转写音频文件
     * 模拟实现：返回模拟的转写文本
     */
    public String transcribe(MultipartFile file, int duration) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("音频文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        log.info("收到语音转写请求: file={}, duration={}s", originalFilename, duration);

        // 模拟转写结果
        String transcript = "（模拟语音转写结果）这段语音记录了您对孩子成长的观察与感悟。"
                + "我们建议您将这些观察整理为文字笔记，以便更好地追踪孩子的成长轨迹。";

        log.info("语音转写完成: transcript length={}", transcript.length());
        return transcript;
    }
}
