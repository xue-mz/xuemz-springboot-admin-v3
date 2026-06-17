package cn.xuemz.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录安全配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.login")
public class LoginProperties {

    /**
     * 最大连续登录失败次数，超过后锁定账号
     */
    private int maxFailCount = 5;

    /**
     * 失败次数统计窗口（秒），窗口过期后计数清零
     */
    private long failCountWindowSeconds = 1800;

    /**
     * 账号锁定时长（秒）
     */
    private long lockDurationSeconds = 900;

    /**
     * 验证码有效期（秒）
     */
    private long captchaExpireSeconds = 300;

}
