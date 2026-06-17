package cn.xuemz.pojo.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统角色实体
 *
 * @author xue_mz
 * date 2024/04/08 15:10
 */
@Data
@TableName("sys_role")
public class SysRoleDo implements Serializable {

	private static final long serialVersionUID = 1L;


	/**
	 * 角色编码
	 */
	@TableId(value = "role_code")
	private String roleCode;

	/**
	 * 角色名称
	 */
	private String roleName;

	/**
	 * 角色状态（1-启用，0-停用）
	 */
	private String roleStatus;

}

