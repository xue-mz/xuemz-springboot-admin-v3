package cn.xuemz.constants;

/**
 * redis缓存key常量
 *
 * @author xue_mz
 */
public class CacheKeyConstants {


    /**
     * redis中的用户TokenKey
     */
    public static final String USER_TOKEN_KEY = "TOKEN:";

    /**
     * redis中的用户权限Key
     */
    public static final String USER_ROLE_KEY = "ROLE:";

    /**
     * redis中的账号TokenKey，key为账号，值为token集合
     */
    public static final String ACCOUNT_TOKEN_KEY = "ACCOUNT_TOKEN:";

    /**
     * 登录验证码
     */
    public static final String CAPTCHA_KEY = "CAPTCHA:";

    /**
     * 登录失败次数
     */
    public static final String LOGIN_FAIL_COUNT_KEY = "LOGIN_FAIL_COUNT:";

    /**
     * 登录账号锁定
     */
    public static final String LOGIN_LOCK_KEY = "LOGIN_LOCK:";

}
