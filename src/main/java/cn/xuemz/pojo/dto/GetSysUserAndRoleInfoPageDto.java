package cn.xuemz.pojo.dto;

import cn.xuemz.utils.PageUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author xue_mz
 * date 2024/4/9 13:47
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GetSysUserAndRoleInfoPageDto extends PageUtil implements Serializable {

    /**
     * 账号
     */
    private String account;

    /**
     * 用户名称
     */
    private String userName;

}
