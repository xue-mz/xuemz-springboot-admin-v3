package cn.xuemz.pojo.dto;

import cn.xuemz.utils.PageUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 代码生成记录分页查询入参
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FindSysCodegenLogPageDto extends PageUtil implements Serializable {

    /**
     * 表名
     */
    private String tableName;

    /**
     * 操作人账号
     */
    private String operatorAccount;
}
