package cn.xuemz.pojo.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统用户实体
 *
 * @author xue_mz
 * date 2024/04/07 17:26
 */
@Data
@TableName("sys_user")
public class SysUserDo implements Serializable {

	private static final long serialVersionUID = 1L;


	/**
	 * 主键id
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 账号
	 */
	private String account;

	/**
	 * 用户名称
	 */
	private String userName;

	/**
	 * 密码
	 */
	private String password;

	/**
	 * 用户状态：1-启用 ，0- 停用/注销
	 */
	private Integer state;

	/**
	 * 是否多点登录：1-启用 ，0- 停用
	 */
	private Integer isMultiLogin;

	/**
	 * 创建时间
	 */
	private Date creationTime;

	/**
	 * 更新时间
	 */
	private Date updateTime;

}
