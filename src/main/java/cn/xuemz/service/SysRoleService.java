package cn.xuemz.service;

import cn.xuemz.constants.Constants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.dto.SaveOrUpdateSysRoleAndSysRoleMenuDto;
import cn.xuemz.pojo.entity.SysRoleMenuDo;
import cn.xuemz.security.SecurityUtils;
import cn.xuemz.utils.DataVerifyUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.xuemz.mapper.SysRoleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import cn.xuemz.pojo.entity.SysRoleDo;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统角色
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
@Slf4j
@Service
public class SysRoleService extends ServiceImpl<SysRoleMapper, SysRoleDo> {

    @Resource
    private SysRoleMenuService sysRoleMenuService;

    @Resource
    private SysUserRoleService sysUserRoleService;

    /**
     * 保存或更新系统角色和系统角色菜单
     *
     * @param saveOrUpdateSysRoleAndSysRoleMenuDto 保存或更新系统角色和系统角色菜单入参
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdateSysRoleAndSysRoleMenu(SaveOrUpdateSysRoleAndSysRoleMenuDto saveOrUpdateSysRoleAndSysRoleMenuDto) {
        DataVerifyUtils.objIsBlankError(saveOrUpdateSysRoleAndSysRoleMenuDto);
        DataVerifyUtils.objIsBlankError(saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo(), saveOrUpdateSysRoleAndSysRoleMenuDto.getMenuIds());

        DataVerifyUtils.objIsBlankError(saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo().getRoleCode());
        if (saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo().getRoleCode().contains(Constants.PERMISSION_DIVISION_SYMBOL)){
            throw new BusinessException(CustomExceptionEnums.ROLE_CODE_ERROR);
        }

        boolean saveOrUpdate = saveOrUpdate(saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo());

        if (!saveOrUpdate) {
            throw new BusinessException(CustomExceptionEnums.SAVE_ROLE_MENU_FAILED);
        }
        log.info("---保存或更新系统角色成功---");
        if (!sysRoleMenuService.removeSysRoleMenuByRoleCode(saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo().getRoleCode())) {
            throw new BusinessException(CustomExceptionEnums.SAVE_ROLE_MENU_FAILED);
        }
        log.info("---删除系统角色菜单成功---");
        List<SysRoleMenuDo> sysRoleMenuDos = new ArrayList<>();
        for (Long menuId : saveOrUpdateSysRoleAndSysRoleMenuDto.getMenuIds()) {
            SysRoleMenuDo sysRoleMenuDo = new SysRoleMenuDo();
            sysRoleMenuDo.setRoleCode(saveOrUpdateSysRoleAndSysRoleMenuDto.getSysRoleDo().getRoleCode());
            sysRoleMenuDo.setMenuId(menuId);
            sysRoleMenuDos.add(sysRoleMenuDo);
        }
        if (!sysRoleMenuService.saveBatch(sysRoleMenuDos)) {
            throw new BusinessException(CustomExceptionEnums.SAVE_ROLE_MENU_FAILED);
        }
        return true;
    }

    /**
     * 根据系统角色编码删除系统角色和系统角色菜单
     *
     * @param roleCode 系统角色编码
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSysRoleAndRoleMenuAndUserRoleByRoleCode(String roleCode) {
        DataVerifyUtils.objIsBlankError(roleCode);
        boolean remove = removeById(roleCode);
        if (!remove) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_ROLE_FAILED);
        }
        if (!sysRoleMenuService.removeSysRoleMenuByRoleCode(roleCode)
                || !sysUserRoleService.removeSysUserRoleByRoleCode(roleCode)) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_ROLE_FAILED);
        }
        return true;
    }

    public List<SysRoleDo> findSysRoleList(SysRoleDo sysRoleDo) {
        boolean contains = SecurityUtils.getLoginUser().getRoleCodes().contains(Constants.SUPER_ADMIN_IDENTIFY);
        LambdaQueryWrapper<SysRoleDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataVerifyUtils.objIsNotBlank(sysRoleDo.getRoleName()), SysRoleDo::getRoleName, sysRoleDo.getRoleName())
                .ne(!contains, SysRoleDo::getRoleCode, Constants.SUPER_ADMIN_IDENTIFY)
                .ne(!contains, SysRoleDo::getRoleCode, Constants.ADMIN_IDENTIFY);
        return list(queryWrapper);
    }
}
