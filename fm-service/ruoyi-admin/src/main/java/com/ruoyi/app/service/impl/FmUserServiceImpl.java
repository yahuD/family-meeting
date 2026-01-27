package com.ruoyi.app.service.impl;

import java.util.HashMap;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.app.mapper.FmUserMapper;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.app.domain.FmUser;
import com.ruoyi.app.service.IFmUserService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * 用户信息Service业务层处理
 * 
 * @author 董巍
 * @date 2026-01-27
 */
@Service
public class FmUserServiceImpl implements IFmUserService 
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${app.appid}")
    private String appid;
    @Value("${app.secret}")
    private String secret;
    @Autowired
    private FmUserMapper fmUserMapper;

    /**
     * 查询用户信息
     * 
     * @param userId 用户信息主键
     * @return 用户信息
     */
    @Override
    public FmUser selectFmUserByUserId(Long userId)
    {
        return fmUserMapper.selectFmUserByUserId(userId);
    }

    /**
     * 查询用户信息列表
     * 
     * @param fmUser 用户信息
     * @return 用户信息
     */
    @Override
    public List<FmUser> selectFmUserList(FmUser fmUser)
    {
        return fmUserMapper.selectFmUserList(fmUser);
    }

    /**
     * 新增用户信息
     * 
     * @param fmUser 用户信息
     * @return 结果
     */
    @Override
    public int insertFmUser(FmUser fmUser)
    {
        return fmUserMapper.insertFmUser(fmUser);
    }

    /**
     * 修改用户信息
     * 
     * @param fmUser 用户信息
     * @return 结果
     */
    @Override
    public int updateFmUser(FmUser fmUser)
    {
        return fmUserMapper.updateFmUser(fmUser);
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户信息主键
     * @return 结果
     */
    @Override
    public int deleteFmUserByUserIds(Long[] userIds)
    {
        return fmUserMapper.deleteFmUserByUserIds(userIds);
    }

    /**
     * 删除用户信息信息
     * 
     * @param userId 用户信息主键
     * @return 结果
     */
    @Override
    public int deleteFmUserByUserId(Long userId)
    {
        return fmUserMapper.deleteFmUserByUserId(userId);
    }

    /**
     * 小程序登录，小游戏登录
     *
     * @param code
     * @return
     */
    @Override
    public FmUser getMpUser(String code) {
        JSONObject jsonObject;

        //1根据code执行小程序登录获取 openId
        String url = "https://api.weixin.qq.com/sns/jscode2session?appid={0}&secret={1}&js_code={2}&grant_type=authorization_code";
        String replaceUrl = url.replace("{0}", appid).replace("{1}", secret).replace("{2}", code);
        jsonObject = JSONObject.parseObject(HttpUtils.sendGet(replaceUrl));
        logger.info("获取小程序授权信息：{}", jsonObject);
        if (jsonObject.get("errcode") != null) {
            throw new ServiceException(String.format("获取公众号/小程序授权信息失败，错误编码：%s，错误信息：%s", jsonObject.get("errcode"), jsonObject.get("errmsg")));
        }
        return getFmUser(jsonObject);
    }

    private FmUser getFmUser(HashMap<String, Object> userJsonObject) {
        String openid = (String) userJsonObject.get("openid");

        //2根据openId判断用户是否存在 不存在自动注册 openId对应数据库表user_name
        FmUser fmUser = getUserByOpenid(openid);
        if (fmUser == null) {
            fmUser = new FmUser();

            String randomString = StringUtils.getRandomString(6);

            fmUser.setNickName(randomString);

            fmUser.setOpenid(openid);
            
            insertFmUser(fmUser);
        }
        
        return fmUser;
    }

    @Override
    public FmUser getUserByOpenid(String openid) {
        return fmUserMapper.getUserByOpenid(openid);
    }
}
