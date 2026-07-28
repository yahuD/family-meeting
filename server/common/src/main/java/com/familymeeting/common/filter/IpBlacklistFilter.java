package com.familymeeting.common.filter;

import com.familymeeting.common.core.ip.IpBlacklistService;
import com.familymeeting.common.utils.ip.IpUtils;
import com.familymeeting.common.utils.spring.SpringUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * IP 黑名单拦截过滤器
 * <p>
 * 在所有业务 Filter 之前执行，检查请求 IP 是否在 Redis 黑名单中。
 * 命中黑名单的请求直接返回 HTTP 403，不进入后续过滤链和 Controller。
 *
 * @author familymeeting
 */
public class IpBlacklistFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(IpBlacklistFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String ip = IpUtils.getIpAddr(req);

        IpBlacklistService blacklistService = SpringUtils.getBean(IpBlacklistService.class);
        if (blacklistService.isBlocked(ip)) {
            HttpServletResponse resp = (HttpServletResponse) response;
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.setContentType("application/json; charset=UTF-8");
            resp.getWriter().write("{\"code\":403,\"msg\":\"请求被拒绝\"}");
            log.warn("拦截黑名单IP请求: ip={}, method={}, uri={}", ip, req.getMethod(), req.getRequestURI());
            return;
        }

        chain.doFilter(request, response);
    }
}
