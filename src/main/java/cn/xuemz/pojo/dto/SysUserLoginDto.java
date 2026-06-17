package cn.xuemz.pojo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统用户登录入参
 *
 * @author xue_mz
 * date 2024/4/7 17:33
 */
@Data
public class SysUserLoginDto implements Serializable {

    /**
     * 账号
     */
    private String account;
    /**
     * 密码
     */
    private String password;

    /**
     * 验证码标识
     */
    private String captchaKey;

    /**
     * 验证码
     */
    private String captchaCode;

}
