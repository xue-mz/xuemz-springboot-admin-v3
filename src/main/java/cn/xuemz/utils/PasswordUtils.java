package cn.xuemz.utils;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 密码工具：BCrypt
 */
@Component
public class PasswordUtils {

    @Resource
    private PasswordEncoder passwordEncoder;

    /**
     * 使用 BCrypt 对明文密码加密
     *
     * @param rawPassword 明文密码
     * @return BCrypt 哈希值（以 $2a$ / $2b$ / $2y$ 开头）
     */
    public String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * 校验密码是否匹配
     *
     * @param rawPassword     用户输入的明文密码
     * @param encodedPassword 数据库中存储的密码哈希
     * @return 匹配返回 true，否则 false；
     */
    public boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }


}
