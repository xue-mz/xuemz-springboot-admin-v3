package cn.xuemz.pojo.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统用户角色实体
 *
 * @author xue_mz
 * date 2024/04/08 15:10
 */
@Data
@TableName("sys_user_role")
public class SysUserRoleDo implements Serializable {

	private static final long serialVersionUID = 1L;


	/**
	 * 账号
	 */
	private String account;

	/**
	 * 角色编码
	 */
	private String roleCode;

}

