package cn.xuemz.service;

import cn.xuemz.utils.DataVerifyUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.xuemz.mapper.SysRoleMenuMapper;
import org.springframework.stereotype.Service;
import cn.xuemz.pojo.entity.SysRoleMenuDo;

import java.util.List;

/**
 * 系统角色菜单
 *
 * @author xue_mz
 * date 2024/04/08 15:37
 */
@Service
public class SysRoleMenuService extends ServiceImpl<SysRoleMenuMapper, SysRoleMenuDo> {

    /**
     * 根据角色编码删除系统角色菜单
     *
     * @param roleCode 角色编码
     * @return 是否成功
     */
    public Boolean removeSysRoleMenuByRoleCode(String roleCode) {
        DataVerifyUtils.objIsBlankError(roleCode);
        LambdaQueryWrapper<SysRoleMenuDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleMenuDo::getRoleCode, roleCode);
        return baseMapper.delete(queryWrapper) >= 0;
    }

    /**
     * 根据系统菜单id列表删除系统角色菜单
     *
     * @param menuIds 系统菜单id列表
     * @return 是否成功
     */
    public Boolean removeSysRoleMenuByMenuIds(List<Long> menuIds) {
        DataVerifyUtils.objIsBlankError(menuIds);
        LambdaQueryWrapper<SysRoleMenuDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysRoleMenuDo::getMenuId, menuIds);
        return baseMapper.delete(queryWrapper) >= 0;
    }

}
