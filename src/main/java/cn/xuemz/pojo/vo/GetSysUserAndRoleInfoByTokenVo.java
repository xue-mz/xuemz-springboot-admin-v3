package cn.xuemz.pojo.vo;

import cn.xuemz.pojo.entity.SysUserDo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @author xue_mz
 * date 2024/4/8 11:40
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class GetSysUserAndRoleInfoByTokenVo extends SysUserDo implements Serializable {

    /**
     * 系统角色列表
     */
    private List<String> roles;

}
