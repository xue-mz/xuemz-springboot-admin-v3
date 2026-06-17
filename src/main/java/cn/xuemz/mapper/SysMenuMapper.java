package cn.xuemz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.xuemz.pojo.entity.SysMenuDo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统菜单
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
public interface SysMenuMapper extends BaseMapper<SysMenuDo> {

    /**
     * 根据账号获取系统菜单列表
     *
     * @param account 账号
     * @return 系统菜单列表
     */
    @Select("SELECT " +
            "m.* " +
            "FROM " +
            "sys_user_role ur " +
            "LEFT JOIN sys_role_menu rm ON ur.role_code = rm.role_code " +
            "LEFT JOIN sys_menu m ON rm.menu_id = m.menu_id " +
            "WHERE " +
            "ur.account = #{account}")
    List<SysMenuDo> getMenuBySysUserAccount(@Param("account") String account);

    /**
     * 根据角色编码获取系统菜单列表
     *
     * @param roleCode 角色编码
     * @return 系统菜单列表
     */
    @Select("SELECT " +
            "m.* " +
            "FROM " +
            "sys_role_menu rm " +
            "LEFT JOIN sys_menu m ON rm.menu_id = m.menu_id " +
            "WHERE " +
            "rm.role_code = #{roleCode} ")
    List<SysMenuDo> getSysMenuByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 根据角色编码获取系统菜单id列表
     *
     * @param roleCode 角色编码
     * @return 系统菜单id列表
     */
    @Select("SELECT " +
            "m.menu_id " +
            "FROM " +
            "sys_role_menu rm " +
            "LEFT JOIN sys_menu m ON rm.menu_id = m.menu_id " +
            "WHERE " +
            "rm.role_code = #{roleCode} and m.parent_id != 0 ")
    List<Long> getMenuIdByRoleCode(@Param("roleCode") String roleCode);
}
