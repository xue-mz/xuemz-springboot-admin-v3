package cn.xuemz.mapper;

import cn.xuemz.pojo.entity.SysRoleDo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.xuemz.pojo.entity.SysUserRoleDo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import cn.xuemz.pojo.vo.SysUserRoleDetailVo;

import java.util.List;

/**
 * 系统用户角色
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRoleDo> {

    /**
     * 根据账号获取系统角色列表
     *
     * @param account 账号
     * @return 系统角色列表
     */
    @Select("SELECT r.* FROM `sys_user_role` ur LEFT JOIN sys_role r ON ur.role_code = r.role_code WHERE ur.account = #{account}")
    List<SysRoleDo> getRoleByAccount(@Param("account") String account);

    /**
     * 根据账号列表批量获取系统角色
     *
     * @param accounts 账号列表
     * @return 账号与角色关联列表
     */
    @Select("<script>" +
            "SELECT ur.account AS account, r.role_code AS roleCode, r.role_name AS roleName, r.role_status AS roleStatus " +
            "FROM sys_user_role ur LEFT JOIN sys_role r ON ur.role_code = r.role_code " +
            "WHERE ur.account IN " +
            "<foreach collection='accounts' item='account' open='(' separator=',' close=')'>" +
            "#{account}" +
            "</foreach>" +
            "</script>")
    List<SysUserRoleDetailVo> getRoleByAccounts(@Param("accounts") List<String> accounts);
}
