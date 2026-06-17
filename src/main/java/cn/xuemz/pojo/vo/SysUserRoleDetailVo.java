package cn.xuemz.pojo.vo;

import cn.xuemz.pojo.entity.SysRoleDo;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户账号与角色关联查询结果
 */
@Data
public class SysUserRoleDetailVo implements Serializable {

    private String account;

    private String roleCode;

    private String roleName;

    private String roleStatus;

    public SysRoleDo toSysRoleDo() {
        SysRoleDo sysRoleDo = new SysRoleDo();
        sysRoleDo.setRoleCode(roleCode);
        sysRoleDo.setRoleName(roleName);
        sysRoleDo.setRoleStatus(roleStatus);
        return sysRoleDo;
    }

}
