package cn.xuemz.pojo.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 代码生成入参
 */
@Data
public class CodegenGenerateDto implements Serializable {

    /**
     * 表名列表
     */
    private List<String> tableNames;

    /**
     * 表注释列表（与 tableNames 一一对应）
     */
    private List<String> tableComments;

    /**
     * 作者
     */
    private String author;

    /**
     * 生成类型：entity、controller、service、mapper、pageDto
     */
    private List<String> genTypes;

    /**
     * 是否覆盖已存在文件
     */
    private Boolean overwrite;
}
