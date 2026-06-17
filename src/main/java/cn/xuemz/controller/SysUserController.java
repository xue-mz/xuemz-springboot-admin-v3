package cn.xuemz.controller;

import jakarta.annotation.Resource;

import cn.xuemz.constants.Constants;
import cn.xuemz.pojo.dto.GetSysUserAndRoleInfoPageDto;
import cn.xuemz.pojo.dto.SaveOrUpdateSysUserUserRoleDto;
import cn.xuemz.pojo.dto.SysUserLoginDto;
import cn.xuemz.pojo.dto.UpdateSysUserPasswordDto;
import cn.xuemz.pojo.vo.CaptchaVo;
import cn.xuemz.pojo.vo.GetSysUserAndRoleInfoByTokenVo;
import cn.xuemz.pojo.vo.GetSysUserAndRoleInfoPageVo;
import cn.xuemz.service.CaptchaService;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import cn.xuemz.service.SysUserService;
import cn.xuemz.result.ReturnData;

/**
 * 系统用户控制器
 *
 * @author xue_mz
 * date 2024/04/07 17:26
 */
@RestController
@RequestMapping("sysUser")
public class SysUserController {

    @Resource
    private SysUserService sysUserService;

    @Resource
    private CaptchaService captchaService;


    /**
     * 获取登录验证码
     *
     * @return 验证码信息
     */
    @PostMapping("/getCaptcha")
    public ReturnData<CaptchaVo> getCaptcha() {
        return ReturnData.ok(captchaService.createCaptcha());
    }

    /**
     * 系统用户登录
     *
     * @param sysUserLoginDto 系统用户登录入参
     * @return 是否成功
     */
    @PostMapping("/sysUserLogin")
    public ReturnData<String> sysUserLogin(@RequestBody SysUserLoginDto sysUserLoginDto) {
        return ReturnData.ok(sysUserService.sysUserLogin(sysUserLoginDto));
    }

    /**
     * 系统用户退出登录
     *
     * @return 是否成功
     */
    @PostMapping("/sysUserLogout")
    public ReturnData<Boolean> sysUserLogout() {
        sysUserService.sysUserLogout();
        return ReturnData.ok(true);
    }

    /**
     * 保存或更新系统用户和用户角色
     *
     * @param saveOrUpdateSysUserUserRoleDto 保存或更新系统用户和用户角色
     * @return 是否成功
     */
    @PostMapping("/saveOrUpdateSysUserUserRole")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "','" + Constants.ADMIN_IDENTIFY + "')")
    public ReturnData<Boolean> saveOrUpdateSysUserUserRole(@RequestBody SaveOrUpdateSysUserUserRoleDto saveOrUpdateSysUserUserRoleDto) {
        return ReturnData.ok(sysUserService.saveOrUpdateSysUserUserRole(saveOrUpdateSysUserUserRoleDto));
    }

    /**
     * 更新系统用户密码
     *
     * @param updateSysUserPasswordDto 更新系统用户密码入参
     * @return 是否成功
     */
    @PostMapping("/updateSysUserPassword")
    public ReturnData<Boolean> updateSysUserPassword(@RequestBody UpdateSysUserPasswordDto updateSysUserPasswordDto) {
        return ReturnData.ok(sysUserService.updateSysUserPassword(updateSysUserPasswordDto));
    }

    /**
     * 通过token获取系统用户和角色信息
     *
     * @return 系统用户和角色信息
     */
    @PostMapping("/getSysUserAndRoleInfoByToken")
    public ReturnData<GetSysUserAndRoleInfoByTokenVo> getSysUserAndRoleInfoByToken() {
        return ReturnData.ok(sysUserService.getSysUserAndRoleInfoByToken());
    }

    /**
     * 获取系统用户和角色信息分页
     *
     * @param getSysUserAndRoleInfoPageDto 获取系统用户和角色信息分页入参
     * @response cn.xuemz.result.ReturnData<com.baomidou.mybatisplus.extension.plugins.pagination.Page<cn.xuemz.pojo.vo.GetSysUserAndRoleInfoPageVo>>
     */
    @PostMapping("/getSysUserAndRoleInfoPage")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "','" + Constants.ADMIN_IDENTIFY + "')")
    public ReturnData<IPage<GetSysUserAndRoleInfoPageVo>> getSysUserAndRoleInfoPage(@RequestBody GetSysUserAndRoleInfoPageDto getSysUserAndRoleInfoPageDto) {
        return ReturnData.ok(sysUserService.getSysUserAndRoleInfoPage(getSysUserAndRoleInfoPageDto));
    }

    /**
     * 根据账号删除系统用户和系统用户角色
     *
     * @param account 账号
     * @return 是否成功
     */
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "','" + Constants.ADMIN_IDENTIFY + "')")
    @PostMapping("/removeSysUserAndSysUserRoleByAccount")
    public ReturnData<Boolean> removeSysUserAndSysUserRoleByAccount(@RequestParam("account") String account) {
        return ReturnData.ok(sysUserService.removeSysUserAndSysUserRoleByAccount(account));
    }

}
