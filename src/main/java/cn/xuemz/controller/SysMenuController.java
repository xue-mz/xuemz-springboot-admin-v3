package cn.xuemz.controller;

import jakarta.annotation.Resource;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import cn.xuemz.constants.Constants;
import cn.xuemz.pojo.entity.SysMenuDo;
import cn.xuemz.service.SysMenuService;
import cn.xuemz.result.ReturnData;

import java.util.List;

/**
 * 系统菜单控制器
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
@RestController
@RequestMapping("sysMenu")
public class SysMenuController {

    @Resource
    private SysMenuService sysMenuService;


    /**
     * 保存单条系统菜单
     *
     * @param sysMenuDo 系统菜单
     * @return 是否成功
     */
    @PostMapping(value = "/addSysMenu")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> addSysMenu(@RequestBody SysMenuDo sysMenuDo) {
        return ReturnData.ok(sysMenuService.save(sysMenuDo));
    }

    /**
     * 根据id更新单条系统菜单
     *
     * @param sysMenuDo 系统菜单
     * @return 是否成功
     */
    @PostMapping(value = "/updateSysMenuById")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> updateSysMenuById(@RequestBody SysMenuDo sysMenuDo) {
        return ReturnData.ok(sysMenuService.updateById(sysMenuDo));
    }

    /**
     * 根据系统菜单id删除系统菜单和系统角色菜单
     *
     * @param menuId 系统菜单id
     * @return 是否成功
     */
    @PostMapping(value = "/removeSysMenuAndSysRoleMenuByMenuId")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> removeSysMenuAndSysRoleMenuByMenuId(@RequestParam(value = "menuId") String menuId) {
        return ReturnData.ok(sysMenuService.removeSysMenuAndSysRoleMenuByMenuId(menuId));
    }

    /**
     * 获取系统菜单树
     *
     * @return 系统菜单树
     */
    @PostMapping("/sysMenuTree")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<SysMenuDo>> sysMenuTree() {
        return ReturnData.ok(sysMenuService.sysMenuTree());
    }

    /**
     * 根据token获取系统菜单树
     *
     * @return 系统菜单树
     */
    @PostMapping("/sysMenuTreeByToken")
    public ReturnData<List<SysMenuDo>> sysMenuTreeByToken() {
        return ReturnData.ok(sysMenuService.sysMenuTreeByToken());
    }

    /**
     * 根据角色编码获取系统菜单id列表
     *
     * @param roleCode 角色编码
     * @return 系统菜单id列表
     */
    @PostMapping("/getMenuIdByRoleCode")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<Long>> getMenuIdByRoleCode(@RequestParam("roleCode") String roleCode) {
        return ReturnData.ok(sysMenuService.getMenuIdByRoleCode(roleCode));
    }
}
