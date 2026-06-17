package cn.xuemz.security;

import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * JWT 配置（同时作为 Redis 会话缓存 TTL 的唯一配置源）
 */
@Data
@Component
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    /**
     * HS256 签名密钥最小长度（256 bit = 32 字节）
     */
    private static final int MIN_SECRET_BYTES = 32;

    private String secret;

    private long expirationMs;

    @PostConstruct
    public void validate() {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT 密钥未配置，请设置环境变量 JWT_SECRET 或 security.jwt.secret");
        }
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT 密钥长度不足，HS256 至少需要 " + MIN_SECRET_BYTES + " 字节（256 bit），当前为 "
                            + secretBytes.length + " 字节");
        }
        Keys.hmacShaKeyFor(secretBytes);
    }

    /**
     * Redis 缓存过期时间（秒），与 JWT 过期时间保持一致
     */
    public long getExpirationSeconds() {
        return TimeUnit.MILLISECONDS.toSeconds(expirationMs);
    }

}
