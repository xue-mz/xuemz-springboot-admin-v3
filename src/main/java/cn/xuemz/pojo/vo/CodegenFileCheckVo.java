package cn.xuemz.pojo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 代码生成文件检测结果
 */
@Data
public class CodegenFileCheckVo implements Serializable {

    private String tableName;

    private String genType;

    private String filePath;

    private Boolean exists;
}
