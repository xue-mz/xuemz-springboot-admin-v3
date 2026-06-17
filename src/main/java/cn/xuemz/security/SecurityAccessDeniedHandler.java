package cn.xuemz.security;

import cn.xuemz.enums.CustomExceptionEnums;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 无权限（403）统一响应
 */
@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {

    @Resource
    private SecurityResponseWriter securityResponseWriter;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        securityResponseWriter.writeFail(response, CustomExceptionEnums.ACCESS_DENIED);
    }

}
