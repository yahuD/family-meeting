package com.familymeeting.web.controller;

import com.familymeeting.common.core.controller.BaseController;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.service.PartnerSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 公众号合作号主归因管理控制器（管理端 /v1/partners/admin/*）
 *
 * @author familymeeting
 */
@RestController
@RequestMapping("/v1/partners")
public class PartnerSourceController extends BaseController {

    @Autowired
    private PartnerSourceService partnerSourceService;

    /** 号主列表（含每号注册数 / 测评完成数） */
    @GetMapping("/admin/list")
    public AjaxResult adminList() {
        return success(partnerSourceService.listForAdmin());
    }

    /** 归因总览统计：合作号主数 / 合作中 / 累计注册 / 累计测评完成 */
    @GetMapping("/admin/stats")
    public AjaxResult adminStats() {
        return success(partnerSourceService.stats());
    }

    /** 新增号主：按合作形态自动分配归因短码 */
    @PostMapping("/admin")
    public AjaxResult create(@RequestBody Map<String, Object> body) {
        try {
            return success(partnerSourceService.create(
                    (String) body.get("partnerName"),
                    (String) body.get("channelType"),
                    (String) body.get("remark")));
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /** 更新号主名称/备注 */
    @PutMapping("/admin/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            partnerSourceService.update(id, (String) body.get("partnerName"), (String) body.get("remark"));
            return success();
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }

    /** 启用/停用号主 */
    @PostMapping("/admin/{id}/status")
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            partnerSourceService.updateStatus(id, (String) body.get("status"));
            return success();
        } catch (RuntimeException e) {
            return error(e.getMessage());
        }
    }
}
