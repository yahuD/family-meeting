package com.ruoyi.app.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.app.domain.FmUser;
import com.ruoyi.app.domain.FmGreetingCard;
import com.ruoyi.app.domain.LoginAppUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.app.utils.SecurityUtils;
import com.ruoyi.app.service.AppLoginService;
import com.ruoyi.app.service.IFmGreetingCardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@Api("APP登录管理")
@RestController
@RequestMapping("/app")
public class AppController extends BaseController {
    @Autowired
    private AppLoginService appLoginService;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private IFmGreetingCardService fmGreetingCardService;



    @ApiOperation("微信小程序登录")
    @GetMapping("/login")
    public AjaxResult login(@RequestParam(value="code") String code){
        AjaxResult ajax = AjaxResult.success();
        // 生成令牌
        LoginAppUser loginAppUser = appLoginService.login(code);
        ajax.put(Constants.TOKEN, loginAppUser.getToken());
        ajax.put("userInfo", loginAppUser.getAppUser());
        return ajax;
    }



    @ApiOperation("根据token获取用户信息")
    @GetMapping("/userInfo")
    @Anonymous
    public AjaxResult userInfo() {
        FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
        AjaxResult ajax = AjaxResult.success();
        ajax.put("fmUser", fmUser);
        return ajax;
    }

    @ApiOperation("获取问候卡片数据")
    @PostMapping("/getGreetingCard")
    public AjaxResult getGreetingCard() {
        FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
        FmGreetingCard greetingCard = fmGreetingCardService.selectGreetingCardByUserId(fmUser.getUserId());
        
        AjaxResult ajax = AjaxResult.success();
        if (greetingCard != null) {
            // 生成问候语
            String greeting = getGreetingByTime();
            ajax.put("hasData", true);
            ajax.put("greeting", greeting);
            ajax.put("familyName", greetingCard.getFamilyName());
            ajax.put("nextMeeting", greetingCard.getNextMeeting());
            ajax.put("meetingCount", greetingCard.getMeetingCount());
        } else {
            // 无数据时返回提示
            ajax.put("hasData", false);
            ajax.put("message", "请创建家庭并设定第一次家庭会议的时间");
        }
        return ajax;
    }

    /**
     * 根据当前时间生成问候语
     * @return 问候语
     */
    private String getGreetingByTime() {
        int hour = java.time.LocalDateTime.now().getHour();
        if (hour >= 6 && hour < 12) {
            return "早上好";
        } else if (hour >= 12 && hour < 18) {
            return "下午好";
        } else {
            return "晚上好";
        }
    }
}

