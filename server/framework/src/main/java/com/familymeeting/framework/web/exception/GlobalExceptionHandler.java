package com.familymeeting.framework.web.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import com.familymeeting.common.constant.HttpStatus;
import com.familymeeting.common.core.domain.AjaxResult;
import com.familymeeting.common.core.ip.IpBlacklistService;
import com.familymeeting.common.core.text.Convert;
import com.familymeeting.common.exception.DemoModeException;
import com.familymeeting.common.exception.ServiceException;
import com.familymeeting.common.utils.StringUtils;
import com.familymeeting.common.utils.html.EscapeUtil;
import com.familymeeting.common.utils.ip.AttackDetector;
import com.familymeeting.common.utils.ip.IpUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 全局异常处理器
 * 
 * @author ruoyi
 */
@RestControllerAdvice
public class GlobalExceptionHandler
{
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Autowired
    private IpBlacklistService ipBlacklistService;

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public AjaxResult handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());
        return AjaxResult.error(HttpStatus.FORBIDDEN, "没有权限，请联系管理员授权");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public AjaxResult handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
        return AjaxResult.error(e.getMessage());
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException e, HttpServletRequest request)
    {
        log.error(e.getMessage(), e);
        Integer code = e.getCode();
        return StringUtils.isNotNull(code) ? AjaxResult.error(code, e.getMessage()) : AjaxResult.error(e.getMessage());
    }

    /**
     * 请求路径中缺少必需的路径变量
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public AjaxResult handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求路径中缺少必需的路径变量'{}',变量名={}", requestURI, e.getVariableName(), e);
        return AjaxResult.error("请求路径不完整");
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public AjaxResult handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        String rawValue = Convert.toStr(e.getValue());

        // 检测攻击特征：如果参数值包含 JNDI/SQL注入等高置信度特征，封禁 IP
        if (StringUtils.isNotEmpty(rawValue)) {
            String attackType = AttackDetector.detect(rawValue);
            if (attackType != null) {
                String ip = IpUtils.getIpAddr(request);
                if (!IpUtils.internalIp(ip)) {
                    ipBlacklistService.block(ip, attackType);
                    log.warn("检测到攻击请求并封禁IP: ip={}, attackType={}, uri={}, param={}",
                            ip, attackType, requestURI, EscapeUtil.clean(rawValue));
                }
            }
        }

        String value = rawValue;
        if (StringUtils.isNotEmpty(value))
        {
            value = EscapeUtil.clean(value);
        }
        // 记录详细错误信息到日志（供内部审计），但只返回通用错误给客户端，防止信息泄露
        log.error("请求参数类型不匹配'{}',参数名={},要求类型={},实际值={}", requestURI, e.getName(), e.getRequiredType().getName(), value, e);
        return AjaxResult.error("请求参数格式错误");
    }

    /**
     * JSON 反序列化异常（请求体格式/类型错误）
     * Jackson 异常消息中可能直接包含攻击 payload，需要检测并封禁 IP
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public AjaxResult handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        String msg = e.getMessage();

        // 检测 Jackson 异常消息中的攻击特征（如 "1 union select..." 等 SQL 注入 payload）
        if (msg != null) {
            String attackType = AttackDetector.detect(msg);
            if (attackType != null) {
                String ip = IpUtils.getIpAddr(request);
                if (!IpUtils.internalIp(ip)) {
                    ipBlacklistService.block(ip, attackType);
                    log.warn("检测到攻击请求并封禁IP(JSON): ip={}, attackType={}, uri={}",
                            ip, attackType, requestURI);
                }
            }
        }

        log.error("请求参数格式异常'{}'", requestURI, e);
        return AjaxResult.error("请求参数格式错误");
    }

    /**
     * 上传大小超限（MaxUploadSizeExceededException 是 MultipartException 子类，优先于下方处理器匹配）
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public AjaxResult handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.warn("请求地址'{}',上传内容超过大小限制", requestURI);
        return AjaxResult.error(HttpStatus.BAD_REQUEST, "上传内容过大，请压缩后重试");
    }

    /**
     * 文件上传异常（请求非 multipart 格式 / multipart 解析失败等）
     * 多为客户端偶发异常（如微信临时文件被回收后发出空 POST），属客户端错误，
     * 以 WARN 记录并返回 400，不再混入「未知异常」ERROR 日志
     */
    @ExceptionHandler(MultipartException.class)
    public AjaxResult handleMultipartException(MultipartException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.warn("请求地址'{}',文件上传请求异常: {}", requestURI, e.getMessage());
        return AjaxResult.error(HttpStatus.BAD_REQUEST, "上传请求格式不正确，请重试");
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleRuntimeException(RuntimeException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();

        // 兜底攻击检测：扫描异常消息
        String msg = e.getMessage();
        if (msg != null) {
            String attackType = AttackDetector.detect(msg);
            if (attackType != null) {
                String ip = IpUtils.getIpAddr(request);
                if (!IpUtils.internalIp(ip)) {
                    ipBlacklistService.block(ip, attackType);
                    log.warn("检测到攻击请求并封禁IP(Runtime): ip={}, attackType={}, uri={}",
                            ip, attackType, requestURI);
                }
            }
        }

        log.error("请求地址'{}',发生未知异常.", requestURI, e);
        return AjaxResult.error("服务器内部错误，请稍后重试");
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return AjaxResult.error("服务器内部错误，请稍后重试");
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public AjaxResult handleBindException(BindException e)
    {
        log.error(e.getMessage(), e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return AjaxResult.error(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValidException(MethodArgumentNotValidException e)
    {
        log.error(e.getMessage(), e);
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return AjaxResult.error(message);
    }

    /**
     * 演示模式异常
     */
    @ExceptionHandler(DemoModeException.class)
    public AjaxResult handleDemoModeException(DemoModeException e)
    {
        return AjaxResult.error("演示模式，不允许操作");
    }
}
