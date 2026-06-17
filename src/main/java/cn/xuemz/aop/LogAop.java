package cn.xuemz.aop;

import cn.xuemz.config.RequestLogProperties;
import cn.xuemz.utils.LogDesensitizeUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

/**
 * 请求日志切入（仅记录日志，异常交由 GlobalExceptionHandler 统一处理）
 */
@Component
@Aspect
@Slf4j
public class LogAop {

  private static final Set<String> SKIP_DETAIL_METHODS = new HashSet<>(
      Arrays.asList("proprietorSignature", "esignDetail"));

  @Resource
  private RequestLogProperties requestLogProperties;

  @Pointcut("execution(public * cn.xuemz.controller.*.*(..))")
  public void log() {
  }

  @Around("log()")
  public Object around(ProceedingJoinPoint pjp) throws Throwable {
    if (!requestLogProperties.isEnabled()) {
      return pjp.proceed();
    }

    long startTime = System.currentTimeMillis();
    String methodName = ((MethodSignature) pjp.getSignature()).getMethod().getName();
    boolean skipDetail = SKIP_DETAIL_METHODS.contains(methodName);
    HttpServletRequest request = getRequest();

    if (request != null && !skipDetail) {
      logRequestDetail(request, methodName, pjp.getArgs());
    }

    try {
      Object result = pjp.proceed();
      if (!skipDetail && requestLogProperties.isLogResponse()) {
        log.info("请求响应 | {} | {}", methodName, LogDesensitizeUtils.maskForLog(result));
      }
      return result;
    } finally {
      if (request != null) {
        log.info("请求完成 | {} {} | method={} | {}ms",
            request.getMethod(), request.getRequestURI(), methodName,
            System.currentTimeMillis() - startTime);
      }
    }
  }

  private void logRequestDetail(HttpServletRequest request, String methodName, Object[] args) {
    if (!requestLogProperties.isLogHeaders() && !requestLogProperties.isLogParams()) {
      return;
    }

    StringBuilder sb = new StringBuilder(256);
    sb.append("请求详情 | ").append(request.getMethod()).append(' ').append(request.getRequestURI());
    sb.append(" | method=").append(methodName);

    if (requestLogProperties.isLogHeaders()) {
      sb.append(" | headers=").append(buildHeadersSummary(request));
    }
    if (requestLogProperties.isLogParams()) {
      sb.append(" | params=").append(buildParamsSummary(args));
    }
    log.info(sb.toString());
  }

  private String buildHeadersSummary(HttpServletRequest request) {
    Enumeration<String> headerNames = request.getHeaderNames();
    if (headerNames == null) {
      return "{}";
    }
    StringBuilder sb = new StringBuilder(128);
    sb.append('{');
    while (headerNames.hasMoreElements()) {
      String name = headerNames.nextElement();
      if (sb.length() > 1) {
        sb.append(',');
      }
      sb.append(name).append('=')
          .append(LogDesensitizeUtils.maskHeader(name, request.getHeader(name)));
    }
    sb.append('}');
    return sb.toString();
  }

  private String buildParamsSummary(Object[] args) {
    if (args == null || args.length == 0) {
      return "[]";
    }
    StringBuilder sb = new StringBuilder(128);
    sb.append('[');
    for (Object arg : args) {
      if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse) {
        continue;
      }
      if (arg == null) {
        continue;
      }
      if (sb.length() > 1) {
        sb.append(',');
      }
      if (arg instanceof MultipartFile file) {
        sb.append("MultipartFile[name=").append(file.getOriginalFilename())
            .append(", size=").append(file.getSize()).append(']');
      } else {
        sb.append(LogDesensitizeUtils.maskForLog(arg));
      }
    }
    sb.append(']');
    return sb.toString();
  }

  private HttpServletRequest getRequest() {
    ServletRequestAttributes attributes =
        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    return attributes != null ? attributes.getRequest() : null;
  }

}
