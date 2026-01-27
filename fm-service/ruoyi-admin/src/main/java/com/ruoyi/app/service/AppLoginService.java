package com.ruoyi.app.service;


import com.ruoyi.app.domain.FmUser;
import com.ruoyi.app.domain.LoginAppUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.app.service.IFmUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 登录校验方法
 *
 * @author ruoyi
 */
@Component
public class AppLoginService {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private AppTokenService appTokenService;
    @Resource
    private IFmUserService fmUserService;


    /**
     * 小程序登录
     * @param code
     * @return
     */
    public LoginAppUser login(String code) {
        FmUser soUser = fmUserService.getMpUser(code);

        // TODO 测试用例
    //    FmUser soUser = fmUserService.getRandomUser();

        //3生成token
        LoginAppUser loginAppUser = new LoginAppUser(soUser.getUserId(), soUser);
        recordLoginInfo(loginAppUser.getUserId());
        loginAppUser.setToken(appTokenService.createAppToken(loginAppUser));
        return loginAppUser;
    }

    /**
     * 记录登录信息
     *
     * @param userId 用户ID
     */
    private void recordLoginInfo(Long userId) {
        FmUser soUser = new FmUser();
        soUser.setUserId(userId);
        soUser.setLoginIp(IpUtils.getIpAddr());
        soUser.setLoginDate(DateUtils.getNowDate());
        fmUserService.updateFmUser(soUser);
    }
    
}

