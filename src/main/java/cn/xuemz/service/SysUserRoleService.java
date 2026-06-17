package cn.xuemz.service;

import cn.xuemz.pojo.entity.SysRoleDo;
import cn.xuemz.pojo.vo.SysUserRoleDetailVo;
import cn.xuemz.utils.DataVerifyUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.xuemz.mapper.SysUserRoleMapper;
import org.springframework.stereotype.Service;
import cn.xuemz.pojo.entity.SysUserRoleDo;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统用户角色
 *
 * @author xue_mz
 * date 2024/04/08 14:27
 */
@Service
public class SysUserRoleService extends ServiceImpl<SysUserRoleMapper, SysUserRoleDo> {

    /**
     * 根据账号列表批量获取系统角色，按账号分组
     *
     * @param accounts 账号列表
     * @return key 为账号，value 为角色列表
     */
    public Map<String, List<SysRoleDo>> getSysRoleMapByAccounts(List<String> accounts) {
        if (accounts == null || accounts.isEmpty()) {
            return Collections.emptyMap();
        }
        return baseMapper.getRoleByAccounts(accounts).stream()
                .filter(detail -> detail.getRoleCode() != null)
                .collect(Collectors.groupingBy(
                        SysUserRoleDetailVo::getAccount,
                        Collectors.mapping(SysUserRoleDetailVo::toSysRoleDo, Collectors.toList())
                ));
    }

    /**
     * 根据账号获取角色编码列表
     *
     * @param account 账号
     * @return 角色编码列表
     */
    public List<String> getRoleCodesByAccount(String account) {
        if (account == null || account.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysUserRoleDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserRoleDo::getAccount, account);
        return list(queryWrapper).stream()
                .map(SysUserRoleDo::getRoleCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 根据角色编码列表获取关联账号（去重）
     *
     * @param roleCodes 角色编码列表
     * @return 账号列表
     */
    public List<String> getAccountsByRoleCodes(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysUserRoleDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysUserRoleDo::getRoleCode, roleCodes);
        return list(queryWrapper).stream()
                .map(SysUserRoleDo::getAccount)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 根据账号删除系统用户角色
     *
     * @param account 账号
     * @return 是否成功
     */
    public Boolean removeSysUserRoleByAccount(String account) {
        DataVerifyUtils.objIsBlankError(account);
        LambdaQueryWrapper<SysUserRoleDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserRoleDo::getAccount, account);
        return baseMapper.delete(queryWrapper) >= 0;
    }

    /**
     * 根据角色编码删除系统用户角色
     *
     * @param roleCode 角色编码
     * @return 是否成功
     */
    public boolean removeSysUserRoleByRoleCode(String roleCode) {
        DataVerifyUtils.objIsBlankError(roleCode);
        LambdaQueryWrapper<SysUserRoleDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserRoleDo::getRoleCode, roleCode);
        return baseMapper.delete(queryWrapper) >= 0;
    }
}
