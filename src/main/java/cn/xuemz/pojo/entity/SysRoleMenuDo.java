package cn.xuemz.pojo.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 系统角色菜单实体
 *
 * @author xue_mz
 * date 2024/04/08 15:37
 */
@Data
@TableName("sys_role_menu")
public class SysRoleMenuDo implements Serializable {

	private static final long serialVersionUID = 1L;


	/**
	 * 角色编码
	 */
	private String roleCode;

	/**
	 * 菜单ID
	 */
	private Long menuId;

	/**
	 * 创建时间
	 */
	private Date creationTime;

	/**
	 * 更新时间
	 */
	private Date updateTime;

}

