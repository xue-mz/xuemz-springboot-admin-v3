package cn.xuemz.pojo.dto;

import cn.xuemz.pojo.entity.SysRoleDo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author xue_mz
 * date 2024/4/8 17:00
 */
@Data
public class SaveOrUpdateSysRoleAndSysRoleMenuDto implements Serializable {

    /**
     * 角色信息
     */
    private SysRoleDo sysRoleDo;

    /**
     * 菜单id信息
     */
    private List<Long> menuIds;

}
