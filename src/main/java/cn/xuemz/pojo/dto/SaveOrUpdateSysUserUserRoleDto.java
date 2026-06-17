package cn.xuemz.pojo.dto;

import cn.xuemz.pojo.entity.SysUserDo;
import cn.xuemz.pojo.entity.SysUserRoleDo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author xue_mz
 * date 2024/4/9 14:25
 */
@Data
public class SaveOrUpdateSysUserUserRoleDto implements Serializable {

    /**
     * 系统用户
     */
    private SysUserDo sysUserDo;
    /**
     * 系统用户角色列表
     */
    List<SysUserRoleDo> sysUserRoleDos;

}
