package cn.xuemz.controller;

import jakarta.annotation.Resource;

import cn.xuemz.constants.Constants;
import cn.xuemz.pojo.dto.SaveOrUpdateSysRoleAndSysRoleMenuDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import cn.xuemz.pojo.entity.SysRoleDo;
import cn.xuemz.service.SysRoleService;
import cn.xuemz.result.ReturnData;

import java.util.List;

/**
 * 系统角色控制器
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
@RestController
@RequestMapping("sysRole")
public class SysRoleController {

    @Resource
    private SysRoleService sysRoleService;


    /**
     * 保存或更新系统角色和系统角色菜单
     *
     * @param saveOrUpdateSysRoleAndSysRoleMenuDto 保存或更新系统角色和系统角色菜单入参
     * @return 是否成功
     */
    @PostMapping("/saveOrUpdateSysRoleAndSysRoleMenu")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> saveOrUpdateSysRoleAndSysRoleMenu(@RequestBody SaveOrUpdateSysRoleAndSysRoleMenuDto saveOrUpdateSysRoleAndSysRoleMenuDto) {
        return ReturnData.ok(sysRoleService.saveOrUpdateSysRoleAndSysRoleMenu(saveOrUpdateSysRoleAndSysRoleMenuDto));
    }

    /**
     * 根据系统角色编码删除系统角色和角色菜单和用户角色
     *
     * @param roleCode 系统角色编码
     * @return 是否成功
     */
    @PostMapping(value = "/removeSysRoleAndRoleMenuAndUserRoleByRoleCode")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> removeSysRoleAndRoleMenuAndUserRoleByRoleCode(@RequestParam(value = "roleCode") String roleCode) {
        return ReturnData.ok(sysRoleService.removeSysRoleAndRoleMenuAndUserRoleByRoleCode(roleCode));
    }

    /**
     * 查询系统角色列表
     *
     * @param sysRoleDo 系统角色
     * @return 系统角色列表
     */
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "','" + Constants.ADMIN_IDENTIFY + "')")
    @PostMapping(value = "findSysRoleList")
    public ReturnData<List<SysRoleDo>> findSysRoleList(@RequestBody SysRoleDo sysRoleDo) {
        return ReturnData.ok(sysRoleService.findSysRoleList(sysRoleDo));
    }
}
