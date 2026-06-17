package cn.xuemz.constants;

/**
 * 通用常量
 *
 * @author xue_mz
 */
public class Constants {

    /*
     * =================通用常量=======================
     */

    /**
     * 响应成功状态码
     */
    public static final String RESPONSE_SUCCESS_STATUS_CODE = "200";
    /**
     * MybatisPlus批量插入条数
     */
    public static final int MYBATIS_PLUS_BULK_INSERTION_NUM = 1000;
    /**
     * 分页单页最大条数
     */
    public static final long PAGE_MAX_SIZE = 500L;
    /**
     * 常用sql语句：limit 1
     */
    public static final String SQL_LIMIT_1 = " LIMIT 1 ";
    /**
     * Authorization 请求头
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    /**
     * Bearer Token 前缀
     */
    public static final String BEARER_PREFIX = "Bearer ";
    /**
     * 超级管理员标识
     */
    public static final String SUPER_ADMIN_IDENTIFY = "superAdmin";
    /**
     * 管理员标识
     */
    public static final String ADMIN_IDENTIFY = "admin";
    /**
     * 权限分割符号
     */
    public static final String PERMISSION_DIVISION_SYMBOL = ",";
    /**
     * 用户状态：1-启用
     */
    public static final int USER_STATE_START = 1;
    /**
     * 用户状态：0- 停用/注销
     */
    public static final int USER_STATE_LOSE = 0;
    /**
     * 是否多点登录：1-启用
     */
    public static final int IS_MULTI_LOGIN_START = 1;
    /**
     * 是否多点登录：0- 停用
     */
    public static final int IS_MULTI_LOGIN_LOSE = 0;
    /**
     * 一级菜单父ID
     */
    public static final int PRIMARY_MENU_PARENT_ID = 0;
}
