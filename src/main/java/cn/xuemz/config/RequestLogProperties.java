package cn.xuemz.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 请求日志 AOP 配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "xuemz.log.request")
public class RequestLogProperties {

    /**
     * 是否记录请求日志
     */
    private boolean enabled = true;

    /**
     * 是否记录请求 Header（生产环境建议关闭）
     */
    private boolean logHeaders = false;

    /**
     * 是否记录请求参数（生产环境建议关闭，避免 JSON 序列化开销）
     */
    private boolean logParams = true;

    /**
     * 是否记录响应体（生产环境建议关闭）
     */
    private boolean logResponse = false;

}
