package cn.xuemz.config;

import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.result.ReturnData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局统一异常处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ReturnData<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMsg());
        return ReturnData.fail(e);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ReturnData<Void> handleAuthenticationException(AuthenticationException e) {
        log.warn("认证异常: {}", e.getMessage());
        return ReturnData.fail(CustomExceptionEnums.INVALID_TOKEN);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ReturnData<Void> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("权限异常: {}", e.getMessage());
        return ReturnData.fail(CustomExceptionEnums.ACCESS_DENIED);
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
    })
    public ReturnData<Void> handleBadRequest(Exception e) {
        log.warn("请求参数异常: {}", e.getMessage());
        return ReturnData.fail(CustomExceptionEnums.INVALID_ARGUMENTS_0003);
    }

    @ExceptionHandler(Exception.class)
    public ReturnData<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return ReturnData.fail(CustomExceptionEnums.API_ERROR_CODE_9999);
    }

}
