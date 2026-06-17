package cn.xuemz.pojo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 查询数据库表列表入参
 */
@Data
public class ListTablesDto implements Serializable {

    /**
     * 表名前缀过滤
     */
    private String tablePrefix;
}
