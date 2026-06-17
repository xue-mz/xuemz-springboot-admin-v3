package cn.xuemz.enums;

import lombok.Getter;

/**
 * 自定义异常枚举
 *
 * @author xue_mz
 */
@Getter
public enum CustomExceptionEnums {

    // 系统管理
    API_ERROR_CODE_9999("9999", "接口异常"),
    INVALID_TOKEN("0002", "无效的token"),
    INVALID_ARGUMENTS_0003("0003", "无效的参数"),
    Token_Proof_Verify_0004("0004", "token解析校验失败"),
    USER_NAME_OR_PASSWORD_IS_INCORRECT("0005", "用户或密码不正确"),
    USER_ALREADY_EXISTS("0006", "用户已存在"),
    USER_NOT_EXIST("0007", "用户不存在"),
    OLD_PASSWORD_IS_INCORRECT("0008", "旧密码不正确"),
    ACCESS_DENIED("0009", "无权限访问"),
    UPDATE_PASSWORD_FAILED("00010", "更新密码失败"),
    SAVE_USER_ROLE_FAILED("00011", "保存用户角色失败"),
    REMOVE_USER_FAILED("00012", "删除用户失败"),
    SAVE_ROLE_MENU_FAILED("00013", "保存角色菜单失败"),
    REMOVE_ROLE_FAILED("00014", "删除角色失败"),
    REMOVE_MENU_FAILED("00015", "删除菜单失败"),
    ACCOUNT_NOT_MATCH("00016", "账号不一致"),
    ROLE_CODE_ERROR("00017", "权限编码异常，不能包含逗号,"),
    CAPTCHA_ERROR("00018", "验证码错误或已过期"),
    ACCOUNT_LOCKED("00019", "登录失败次数过多，账号已锁定"),
    ;
    /**
     * 状态码
     */
    private String code;
    /**
     * 信息
     */
    private String msg;

    CustomExceptionEnums(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
