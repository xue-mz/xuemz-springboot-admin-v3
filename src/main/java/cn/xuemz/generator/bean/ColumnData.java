/**
 *
 */
package cn.xuemz.generator.bean;

import cn.xuemz.generator.utils.CommUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * @author xue_mz
 */
@Setter
@Getter
public class ColumnData {

    public static final String OPTION_REQUIRED = "required:true";

    public static final String OPTION_NUMBER_INSEX = "precision:2,groupSeparator:','";

    private String columnName;

    private String dataType;

    private String columnComment;

    private String columnType;

    private String charmaxLength = "";

    private String nullable;

    private String scale;

    private String precision;

    private String classType = "";

    private String columnKey;

    private String optionType = "";

    public String getFormatColumnName() {
        return this.columnName != null ? CommUtil.formatName(this.columnName) : "";
    }

}
