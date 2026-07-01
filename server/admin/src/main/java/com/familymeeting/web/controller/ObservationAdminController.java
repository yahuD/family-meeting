package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.common.core.page.TableDataInfo;
import com.familymeeting.service.ObservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 观察记录管理端控制器
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/observations/admin")
public class ObservationAdminController extends BaseController {

    @Autowired
    private ObservationService observationService;

    /**
     * 分页查询所有观察记录
     */
    @GetMapping("/list")
    public TableDataInfo list(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long childProfileId) {
        startPage();
        return getDataTable(observationService.adminList(userId, date, childProfileId));
    }

    /**
     * 删除指定观察记录
     */
    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        try {
            observationService.adminDelete(id);
            return success("删除成功");
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /**
     * 统计数据
     */
    @GetMapping("/stats")
    public AjaxResult stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalRecords", observationService.adminCountAll());
        data.put("todayRecords", observationService.adminCountToday());
        return success(data);
    }
}
