package cn.xuemz.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 代码生成操作记录
 *
 * @author xue_mz
 */
@Data
@TableName("sys_codegen_log")
public class SysCodegenLogDo implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 表名
     */
    private String tableName;

    /**
     * 表注释
     */
    private String tableComment;

    /**
     * 作者
     */
    private String author;

    /**
     * 生成类型
     */
    private String genTypes;

    /**
     * 生成文件路径（JSON）
     */
    private String genFiles;

    /**
     * 状态：1-成功，0-失败
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 操作人账号
     */
    private String operatorAccount;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 创建时间
     */
    private Date creationTime;
}
