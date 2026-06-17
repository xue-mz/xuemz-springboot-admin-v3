package cn.xuemz.service;

import cn.xuemz.cache.redis.AccountTokenCache;
import cn.xuemz.cache.redis.LoginFailureCache;
import cn.xuemz.cache.redis.RoleCodesCache;
import cn.xuemz.cache.redis.SysUserTokenCache;
import cn.xuemz.constants.Constants;
import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.dto.GetSysUserAndRoleInfoPageDto;
import cn.xuemz.pojo.dto.SaveOrUpdateSysUserUserRoleDto;
import cn.xuemz.pojo.dto.SysUserLoginDto;
import cn.xuemz.pojo.dto.UpdateSysUserPasswordDto;
import cn.xuemz.pojo.entity.SysRoleDo;
import cn.xuemz.pojo.entity.SysUserRoleDo;
import cn.xuemz.pojo.vo.GetSysUserAndRoleInfoByTokenVo;
import cn.xuemz.pojo.vo.GetSysUserAndRoleInfoPageVo;
import cn.xuemz.security.SecurityUtils;
import cn.xuemz.utils.DataVerifyUtils;
import cn.xuemz.security.JwtTokenProvider;
import cn.xuemz.utils.PasswordUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.xuemz.mapper.SysUserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import cn.xuemz.pojo.entity.SysUserDo;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统用户
 *
 * @author xue_mz
 * date 2024/04/07 17:26
 */
@Service
public class SysUserService extends ServiceImpl<SysUserMapper, SysUserDo> {

    @Resource
    private SysUserTokenCache sysUserTokenCache;

    @Resource
    private SysUserRoleService sysUserRoleService;

    @Resource
    private PasswordUtils passwordUtils;

    @Resource
    private JwtTokenProvider jwtTokenProvider;

    @Resource
    private RoleCodesCache roleCodesCache;

    @Resource
    private AccountTokenCache accountTokenCache;

    @Resource
    private CaptchaService captchaService;

    @Resource
    private LoginFailureCache loginFailureCache;


    /**
     * 系统用户登录
     *
     * @param sysUserLoginDto 系统用户登录入参
     * @return token
     */
    public String sysUserLogin(SysUserLoginDto sysUserLoginDto) {
        DataVerifyUtils.objIsBlankError(sysUserLoginDto);
        DataVerifyUtils.objIsBlankError(sysUserLoginDto.getAccount(), sysUserLoginDto.getPassword(),
                sysUserLoginDto.getCaptchaKey(), sysUserLoginDto.getCaptchaCode());

        String account = sysUserLoginDto.getAccount();
        loginFailureCache.checkAccountLocked(account);
        captchaService.validateAndConsume(sysUserLoginDto.getCaptchaKey(), sysUserLoginDto.getCaptchaCode());

        SysUserDo sysUserDo = getStartSysUserByAccount(account);
        if (sysUserDo == null || !passwordUtils.matches(sysUserLoginDto.getPassword(), sysUserDo.getPassword())) {
            loginFailureCache.recordLoginFailure(account);
            throw new BusinessException(CustomExceptionEnums.USER_NAME_OR_PASSWORD_IS_INCORRECT);
        }

        loginFailureCache.clearLoginFailures(account);
        return getTokenBySysUser(sysUserDo);
    }

    /**
     * 根据账号获取系统用户信息
     *
     * @param account 账号
     * @return 系统用户信息
     */
    public SysUserDo getStartSysUserByAccount(String account) {
        return getSysUserByAccount(account, Constants.USER_STATE_START);
    }

    public SysUserDo getSysUserByAccount(String account, Integer state) {
        LambdaQueryWrapper<SysUserDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserDo::getAccount, account)
                .eq(DataVerifyUtils.objIsNotBlank(state), SysUserDo::getState, state).last(Constants.SQL_LIMIT_1);
        return getOne(queryWrapper);
    }

    /**
     * 根据系统用户信息获取token
     *
     * @param sysUserDo 系统用户信息
     * @return token
     */
    public String getTokenBySysUser(SysUserDo sysUserDo) {

        //判断是否启用多点登录
        if (Constants.IS_MULTI_LOGIN_LOSE == sysUserDo.getIsMultiLogin()) {
            // 禁用多点登录：踢掉该账号下已有会话（角色缓存随后会刷新，无需删除）
            invalidateAccountTokens(sysUserDo.getAccount());
        }

        String token = jwtTokenProvider.createToken(sysUserDo.getAccount());

        accountTokenCache.addToken(sysUserDo.getAccount(), token);

        sysUserTokenCache.addToken(token, sysUserDo);

        roleCodesCache.addRoleCodes(sysUserDo.getAccount(),
                sysUserRoleService.getRoleCodesByAccount(sysUserDo.getAccount()));

        return token;
    }

    /**
     * 系统用户退出登录
     */
    public void sysUserLogout() {
        logout(SecurityUtils.getCurrentAccount(), SecurityUtils.getToken());
    }

    /**
     * 更新系统用户密码
     *
     * @param updateSysUserPasswordDto 更新系统用户密码入参
     * @return 是否成功
     */
    public Boolean updateSysUserPassword(UpdateSysUserPasswordDto updateSysUserPasswordDto) {
        DataVerifyUtils.objIsBlankError(updateSysUserPasswordDto);
        DataVerifyUtils.objIsBlankError(updateSysUserPasswordDto.getAccount()
                , updateSysUserPasswordDto.getOldPassword()
                , updateSysUserPasswordDto.getNewPassword());

        if (!updateSysUserPasswordDto.getAccount().equals(SecurityUtils.getCurrentAccount())) {
            throw new BusinessException(CustomExceptionEnums.ACCOUNT_NOT_MATCH);
        }

        SysUserDo sysUserDo = getStartSysUserByAccount(updateSysUserPasswordDto.getAccount());
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.USER_NOT_EXIST, sysUserDo);

        if (!passwordUtils.matches(updateSysUserPasswordDto.getOldPassword(), sysUserDo.getPassword())) {
            throw new BusinessException(CustomExceptionEnums.OLD_PASSWORD_IS_INCORRECT);
        }

        LambdaUpdateWrapper<SysUserDo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(SysUserDo::getPassword, passwordUtils.encode(updateSysUserPasswordDto.getNewPassword()))
                .eq(SysUserDo::getAccount, updateSysUserPasswordDto.getAccount());
        if (!update(updateWrapper)) {
            throw new BusinessException(CustomExceptionEnums.UPDATE_PASSWORD_FAILED);
        }
        //登出
        logout(SecurityUtils.getCurrentAccount());
        return true;
    }

    /**
     * 通过token获取系统用户和角色信息
     *
     * @return 系统用户和角色信息
     */
    public GetSysUserAndRoleInfoByTokenVo getSysUserAndRoleInfoByToken() {
        SysUserDo sysUserDo = SecurityUtils.getCurrentUser();
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.INVALID_TOKEN, sysUserDo);
        GetSysUserAndRoleInfoByTokenVo getSysUserAndRoleInfoByTokenVo = new GetSysUserAndRoleInfoByTokenVo();
        BeanUtils.copyProperties(sysUserDo, getSysUserAndRoleInfoByTokenVo);

        List<String> roles = roleCodesCache.getRoleCodes(sysUserDo.getAccount());

        getSysUserAndRoleInfoByTokenVo.setRoles(roles);
        return getSysUserAndRoleInfoByTokenVo;
    }

    /**
     * 获取系统用户和角色信息分页
     *
     * @param getSysUserAndRoleInfoPageDto 获取系统用户和角色信息分页入参
     * @return 系统用户和角色信息分页
     */
    public IPage<GetSysUserAndRoleInfoPageVo> getSysUserAndRoleInfoPage(GetSysUserAndRoleInfoPageDto getSysUserAndRoleInfoPageDto) {
        boolean contains = SecurityUtils.getLoginUser().getRoleCodes().contains(Constants.SUPER_ADMIN_IDENTIFY);

        Page<SysUserDo> page = new Page<>(getSysUserAndRoleInfoPageDto.getPageNo(), getSysUserAndRoleInfoPageDto.getPageSize());
        LambdaQueryWrapper<SysUserDo> queryWrapper = new LambdaQueryWrapper<>();
        if (!contains) {
            List<String> privilegedAccounts = sysUserRoleService.getAccountsByRoleCodes(
                    Arrays.asList(Constants.SUPER_ADMIN_IDENTIFY, Constants.ADMIN_IDENTIFY));
            if (!privilegedAccounts.isEmpty()) {
                queryWrapper.notIn(SysUserDo::getAccount, privilegedAccounts);
            }
        }
        queryWrapper
                .like(DataVerifyUtils.objIsNotBlank(getSysUserAndRoleInfoPageDto.getUserName()), SysUserDo::getUserName, getSysUserAndRoleInfoPageDto.getUserName())
                .like(DataVerifyUtils.objIsNotBlank(getSysUserAndRoleInfoPageDto.getAccount()), SysUserDo::getAccount, getSysUserAndRoleInfoPageDto.getAccount());
        IPage<SysUserDo> userPage = page(page, queryWrapper);

        List<String> accounts = userPage.getRecords().stream()
                .map(SysUserDo::getAccount)
                .collect(Collectors.toList());
        Map<String, List<SysRoleDo>> roleMap = sysUserRoleService.getSysRoleMapByAccounts(accounts);

        return userPage.convert(sysUserDo -> {
            GetSysUserAndRoleInfoPageVo vo = new GetSysUserAndRoleInfoPageVo();
            BeanUtils.copyProperties(sysUserDo, vo);
            vo.setPassword(null);
            vo.setRoles(roleMap.getOrDefault(sysUserDo.getAccount(), Collections.emptyList()));
            return vo;
        });
    }

    /**
     * 保存或更新系统用户和用户角色
     *
     * @param saveOrUpdateSysUserUserRoleDto 保存或更新系统用户和用户角色
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdateSysUserUserRole(SaveOrUpdateSysUserUserRoleDto saveOrUpdateSysUserUserRoleDto) {
        DataVerifyUtils.objIsBlankError(saveOrUpdateSysUserUserRoleDto);
        SysUserDo sysUserDo = saveOrUpdateSysUserUserRoleDto.getSysUserDo();
        DataVerifyUtils.objIsBlankError(saveOrUpdateSysUserUserRoleDto.getSysUserDo());
        DataVerifyUtils.objIsBlankError(sysUserDo.getAccount()
                , sysUserDo.getUserName()
                , sysUserDo.getState()
                , sysUserDo.getIsMultiLogin());
        List<SysUserRoleDo> sysUserRoleDos = saveOrUpdateSysUserUserRoleDto.getSysUserRoleDos();
        List<String> targetRoleCodes = extractRoleCodes(sysUserRoleDos);
        //校验更新后的权限是否越权
        checkPermission(targetRoleCodes);

        SysUserDo sysUserByAccount = getSysUserByAccount(sysUserDo.getAccount(), null);

        boolean userSaveOrUpdateResult;
        if (DataVerifyUtils.objIsNotBlank(sysUserByAccount)) {
            //校验是否有更新该用户的权限
            checkPermission(sysUserRoleService.getRoleCodesByAccount(sysUserByAccount.getAccount()));

            LambdaUpdateWrapper<SysUserDo> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(SysUserDo::getId, sysUserByAccount.getId())
                    .set(SysUserDo::getUserName, sysUserDo.getUserName())
                    .set(SysUserDo::getState, sysUserDo.getState())
                    .set(SysUserDo::getIsMultiLogin, sysUserDo.getIsMultiLogin());
            userSaveOrUpdateResult = update(updateWrapper);
            if (userSaveOrUpdateResult && sysUserDo.getState().equals(Constants.USER_STATE_LOSE)) {
                logout(sysUserDo.getAccount());
            }
        } else {
            DataVerifyUtils.objIsBlankError(sysUserDo.getPassword());
            sysUserDo.setPassword(passwordUtils.encode(sysUserDo.getPassword()));
            userSaveOrUpdateResult = save(sysUserDo);
        }

        if (!userSaveOrUpdateResult) {
            throw new BusinessException(CustomExceptionEnums.SAVE_USER_ROLE_FAILED);
        }
        if (!sysUserRoleService.removeSysUserRoleByAccount(sysUserDo.getAccount())) {
            throw new BusinessException(CustomExceptionEnums.SAVE_USER_ROLE_FAILED);
        }
        if (DataVerifyUtils.objIsNotBlank(sysUserRoleDos)) {
            if (!sysUserRoleService.saveBatch(sysUserRoleDos)) {
                throw new BusinessException(CustomExceptionEnums.SAVE_USER_ROLE_FAILED);
            }
            roleCodesCache.addRoleCodes(sysUserDo.getAccount(), targetRoleCodes);
        } else {
            roleCodesCache.deleteRoleCodes(sysUserDo.getAccount());
        }
        return true;
    }

    /**
     * 根据账号删除系统用户和系统用户角色
     *
     * @param account 账号
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeSysUserAndSysUserRoleByAccount(String account) {
        DataVerifyUtils.objIsBlankError(account);
        LambdaQueryWrapper<SysUserDo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUserDo::getAccount, account).last(Constants.SQL_LIMIT_1);
        SysUserDo sysUserDo = getOne(queryWrapper);
        DataVerifyUtils.objIsBlankError(CustomExceptionEnums.USER_NOT_EXIST, sysUserDo);

        //权限校验
        checkPermission(sysUserRoleService.getRoleCodesByAccount(account));

        if (!remove(queryWrapper)) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_USER_FAILED);
        }
        if (!sysUserRoleService.removeSysUserRoleByAccount(account)) {
            throw new BusinessException(CustomExceptionEnums.REMOVE_USER_FAILED);
        }
        //登出
        logout(account);
        return true;
    }

    /**
     * 登出账号下所有token
     */
    public void logout(String account) {
        invalidateAccountTokens(account);
        roleCodesCache.deleteRoleCodes(account);
    }

    /**
     * 失效账号下全部 token 会话（账号 token 集合 + 各 token 用户缓存）
     */
    private void invalidateAccountTokens(String account) {
        accountTokenCache.getTokens(account).forEach(sysUserTokenCache::deleteToken);
        accountTokenCache.deleteAllTokens(account);
    }

    /**
     * 登出指定token
     */
    public void logout(String account, String token) {
        accountTokenCache.deleteToken(account, token);
        sysUserTokenCache.deleteToken(token);
        if (DataVerifyUtils.objIsBlank(accountTokenCache.getTokens(account))) {
            roleCodesCache.deleteRoleCodes(account);
        }
    }

    /**
     * 从用户角色关联列表提取角色编码
     */
    private List<String> extractRoleCodes(List<SysUserRoleDo> sysUserRoleDos) {
        if (DataVerifyUtils.objIsBlank(sysUserRoleDos)) {
            return Collections.emptyList();
        }
        return sysUserRoleDos.stream()
                .map(SysUserRoleDo::getRoleCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 校验权限
     */
    public void checkPermission(List<String> targetRoleCodes) {
        if (DataVerifyUtils.objIsBlank(targetRoleCodes)) {
            return;
        }
        List<String> currentRoleCodes = roleCodesCache.getRoleCodes(SecurityUtils.getCurrentAccount());
        if (currentRoleCodes.contains(Constants.SUPER_ADMIN_IDENTIFY)) {
            return;
        }
        if (targetRoleCodes.contains(Constants.SUPER_ADMIN_IDENTIFY)
                || targetRoleCodes.contains(Constants.ADMIN_IDENTIFY)) {
            throw new BusinessException(CustomExceptionEnums.ACCESS_DENIED);
        }
    }
}
