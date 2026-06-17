package cn.xuemz.pojo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 单表代码生成结果
 */
@Data
public class CodegenResultVo implements Serializable {

    private String tableName;

    private Integer status;

    private List<String> genFiles;

    private String errorMsg;
}
