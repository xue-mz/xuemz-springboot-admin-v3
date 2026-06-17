package cn.xuemz.pojo.dto;

import lombok.Data;

/**
 * 更新系统用户密码入参
 *
 * @author xue_mz
 * date 2024/4/7 20:18
 */
@Data
public class UpdateSysUserPasswordDto {

    /**
     * 账号
     */
    private String account;
    /**
     * 旧密码
     */
    private String oldPassword;
    /**
     * 新密码
     */
    private String newPassword;

}
