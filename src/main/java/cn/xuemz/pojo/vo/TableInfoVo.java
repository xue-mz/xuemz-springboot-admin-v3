package cn.xuemz.pojo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据库表信息
 */
@Data
public class TableInfoVo implements Serializable {

    private String tableName;

    private String tableComment;
}
