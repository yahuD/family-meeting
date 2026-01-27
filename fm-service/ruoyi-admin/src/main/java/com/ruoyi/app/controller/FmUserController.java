package com.ruoyi.app.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.app.domain.FmUser;
import com.ruoyi.app.service.IFmUserService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户信息Controller
 * 
 * @author 董巍
 * @date 2026-01-27
 */
@RestController
@RequestMapping("/fu/user")
public class FmUserController extends BaseController
{
    @Autowired
    private IFmUserService fmUserService;

    /**
     * 查询用户信息列表
     */
    @PreAuthorize("@ss.hasPermi('fu:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(FmUser fmUser)
    {
        startPage();
        List<FmUser> list = fmUserService.selectFmUserList(fmUser);
        return getDataTable(list);
    }

    /**
     * 导出用户信息列表
     */
    @PreAuthorize("@ss.hasPermi('fu:user:export')")
    @Log(title = "用户信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, FmUser fmUser)
    {
        List<FmUser> list = fmUserService.selectFmUserList(fmUser);
        ExcelUtil<FmUser> util = new ExcelUtil<FmUser>(FmUser.class);
        util.exportExcel(response, list, "用户信息数据");
    }

    /**
     * 获取用户信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('fu:user:query')")
    @GetMapping(value = "/{userId}")
    public AjaxResult getInfo(@PathVariable("userId") Long userId)
    {
        return success(fmUserService.selectFmUserByUserId(userId));
    }

    /**
     * 新增用户信息
     */
    @PreAuthorize("@ss.hasPermi('fu:user:add')")
    @Log(title = "用户信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody FmUser fmUser)
    {
        return toAjax(fmUserService.insertFmUser(fmUser));
    }

    /**
     * 修改用户信息
     */
    @PreAuthorize("@ss.hasPermi('fu:user:edit')")
    @Log(title = "用户信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody FmUser fmUser)
    {
        return toAjax(fmUserService.updateFmUser(fmUser));
    }

    /**
     * 删除用户信息
     */
    @PreAuthorize("@ss.hasPermi('fu:user:remove')")
    @Log(title = "用户信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds)
    {
        return toAjax(fmUserService.deleteFmUserByUserIds(userIds));
    }
}
