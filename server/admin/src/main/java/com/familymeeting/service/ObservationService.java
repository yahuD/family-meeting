package com.familymeeting.service;

import com.familymeeting.common.config.FamilyMeetingConfig;
import com.familymeeting.common.constant.Constants;
import com.familymeeting.common.utils.file.FileUploadUtils;
import com.familymeeting.common.utils.file.MimeTypeUtils;
import com.familymeeting.common.utils.uuid.IdUtils;
import com.familymeeting.web.domain.FmChildObservation;
import com.familymeeting.web.mapper.FmChildObservationMapper;
import com.familymeeting.web.model.ObservationRequest;
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 孩子观察记录服务
 *
 * @author familymeeting
 */
@Service
public class ObservationService {

    private static final Logger log = LoggerFactory.getLogger(ObservationService.class);

    @Autowired
    private FmChildObservationMapper observationMapper;

    /**
     * 创建观察记录
     */
    @Transactional
    public FmChildObservation create(Long userId, ObservationRequest request) {
        FmChildObservation observation = new FmChildObservation();
        observation.setUserId(userId);
        observation.setChildProfileId(request.getChildProfileId());
        observation.setContent(request.getContent());
        observation.setMood(request.getMood());
        observation.setObservedAt(request.getObservedAt() != null ? request.getObservedAt() : LocalDate.now());
        observation.setImageUrl(request.getImageUrl());
        observation.setThumbUrl(request.getThumbUrl());

        observationMapper.insert(observation);
        log.info("创建观察记录: userId={}, observedAt={}, len={}", userId, observation.getObservedAt(), request.getContent().length());
        return observationMapper.findById(observation.getId());
    }

    /**
     * 获取用户所有观察记录（按日期倒序）
     */
    public List<FmChildObservation> listByUser(Long userId) {
        return observationMapper.findByUserId(userId);
    }

    /**
     * 获取指定日期的观察记录
     */
    public List<FmChildObservation> listByUserAndDate(Long userId, LocalDate date) {
        return observationMapper.findByUserIdAndDate(userId, date);
    }

    /**
     * 获取近期观察记录（用于 AI 上下文）
     */
    public List<FmChildObservation> listRecent(Long userId, int days) {
        LocalDate since = LocalDate.now().minusDays(days);
        return observationMapper.findRecentByUserId(userId, since);
    }

    /**
     * 更新观察记录
     */
    @Transactional
    public FmChildObservation update(Long userId, Long id, ObservationRequest request) {
        FmChildObservation existing = observationMapper.findById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new RuntimeException("观察记录不存在");
        }
        existing.setContent(request.getContent());
        existing.setMood(request.getMood());
        existing.setChildProfileId(request.getChildProfileId());
        existing.setObservedAt(request.getObservedAt() != null ? request.getObservedAt() : existing.getObservedAt());
        existing.setImageUrl(request.getImageUrl());
        existing.setThumbUrl(request.getThumbUrl());
        observationMapper.update(existing);
        return observationMapper.findById(id);
    }

    /**
     * 删除观察记录
     */
    @Transactional
    public void delete(Long userId, Long id) {
        FmChildObservation existing = observationMapper.findById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new RuntimeException("观察记录不存在");
        }
        observationMapper.delete(id, userId);
        log.info("删除观察记录: id={}, userId={}", id, userId);
    }

    /**
     * 查询指定日期范围内的观察记录
     */
    public List<FmChildObservation> listBetween(Long userId, LocalDate start, LocalDate end) {
        return observationMapper.findBetween(userId, start, end);
    }

    /**
     * 检查指定日期是否已有记录（用于前端判断"今日已记录"）
     */
    public boolean hasTodayRecord(Long userId) {
        return observationMapper.countByUserAndDate(userId, LocalDate.now()) > 0;
    }

    /**
     * 上传观察记录照片，生成缩略图
     *
     * @param userId 用户ID
     * @param file   上传的图片文件
     * @return {imageUrl, thumbUrl}
     */
    public Map<String, String> uploadImage(Long userId, MultipartFile file) throws IOException {
        try {
            FileUploadUtils.assertAllowed(file, MimeTypeUtils.IMAGE_EXTENSION);
        } catch (Exception e) {
            throw new IOException(e.getMessage(), e);
        }

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = IdUtils.fastSimpleUUID();
        String ext = FileUploadUtils.getExtension(file);
        String fileName = uuid + "." + ext;
        String thumbName = uuid + "_thumb." + ext;

        String relativeDir = "observations/" + userId + "/" + dateStr;
        String baseDir = FamilyMeetingConfig.getProfile() + "/" + relativeDir;
        Path basePath = Paths.get(baseDir);
        Files.createDirectories(basePath);

        // 保存原图
        Path originalPath = basePath.resolve(fileName);
        file.transferTo(originalPath.toFile());

        // 生成缩略图 (200x200)
        Thumbnails.of(originalPath.toFile())
                .size(200, 200)
                .keepAspectRatio(true)
                .toFile(basePath.resolve(thumbName).toFile());

        String prefix = Constants.RESOURCE_PREFIX + "/" + relativeDir;
        Map<String, String> result = new HashMap<>();
        result.put("imageUrl", prefix + "/" + fileName);
        result.put("thumbUrl", prefix + "/" + thumbName);

        log.info("上传观察照片: userId={}, file={}, size={}", userId, fileName, file.getSize());
        return result;
    }

    // ── 管理端方法 ──

    public List<FmChildObservation> adminList(Long userId, LocalDate date, Long childProfileId) {
        return observationMapper.adminList(userId, date, childProfileId);
    }

    public void adminDelete(Long id) {
        FmChildObservation existing = observationMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("观察记录不存在");
        }
        observationMapper.deleteById(id);
        log.info("管理端删除观察记录: id={}", id);
    }

    public int adminCountAll() {
        return observationMapper.countAll();
    }

    public int adminCountToday() {
        return observationMapper.countToday(LocalDate.now());
    }
}
