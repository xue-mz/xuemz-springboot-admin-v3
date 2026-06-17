package cn.xuemz.security;

import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.result.ReturnData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 安全相关 JSON 响应
 */
@Component
public class SecurityResponseWriter {

    @Resource
    private ObjectMapper objectMapper;

    public void writeFail(HttpServletResponse response, CustomExceptionEnums exceptionEnum) throws IOException {
        writeFail(response, new BusinessException(exceptionEnum));
    }

    public void writeFail(HttpServletResponse response, BusinessException exception) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ReturnData<Void> body = ReturnData.fail(exception);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

}
