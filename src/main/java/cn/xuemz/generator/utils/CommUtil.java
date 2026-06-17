/**
 *
 */
package cn.xuemz.generator.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.xuemz.generator.bean.ColumnData;
import org.apache.velocity.VelocityContext;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用的工具类
 *
 * @author xue_mz
 */
public class CommUtil {

    public static String stringDate() {
        return DateUtil.format(new Date(), "yyyy/MM/dd HH:mm");
    }


    public static VelocityContext getVelocityContext(String className, String classNameLower, String author, String explain) {
        VelocityContext context = getVelocityContext(className, author, explain);
        context.put("classNameLower" , classNameLower);
        return context;
    }

    public static VelocityContext getVelocityContext(String className, String author, String explain) {
        VelocityContext context = new VelocityContext();
        context.put("className" , className);
        context.put("createDate" , stringDate());
        context.put("author" , author);
        context.put("explain" , explain);
        return context;
    }

    // 初始化主键信息
    public static Map<String, Object> initPrimaryKey(List<ColumnData> dataList) {
        Map<String, Object> json = new LinkedHashMap<>();
        for (ColumnData d : dataList) {
            if ("PRI".equals(d.getColumnKey().toUpperCase())) {
                json.put("priColumnName", d.getColumnName());
                json.put("priFormatColumnName", d.getFormatColumnName());
                json.put("priColumnType", d.getColumnType());
                json.put("priDataType", d.getDataType());
            }
        }
        return json;
    }

    /**
     * 格式化名称,字符串第一个字母小写,如果存在_,后面第一个字母为大写，
     */
    public static String formatName(String name) {
        String[] split = name.split("_");
        if (split.length > 1) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < split.length; i++) {
                String tempName = "";
                if (i == 0) {
                    tempName = split[0].substring(0, 1).toLowerCase()
                            + split[0].substring(1, split[0].length());
                    sb.append(tempName);
                    continue;
                }
                tempName = split[i].substring(0, 1).toUpperCase()
                        + split[i].substring(1, split[i].length());
                sb.append(tempName);
            }

            return sb.toString();
        }
        return split[0].substring(0, 1).toLowerCase()
                + split[0].substring(1, split[0].length());
    }

    /**
     * 格式化表名,字符串第一个字母大写,如果存在_,后面第一个字母为大写， 用于做类名
     */
    public static String formatTableNameToClassName(String name) {
        String[] split = name.split("_");
        if (split.length > 1) {
            StringBuilder sb = new StringBuilder();
            for (String s : split) {
                String tempName = s.substring(0, 1).toUpperCase()
                        + s.substring(1, s.length());
                sb.append(tempName);
            }

            return sb.toString();
        }
        return split[0].substring(0, 1).toUpperCase()
                + split[0].substring(1, split[0].length());
    }

    /**
     * 获取空值
     */
    static String getNullAble(String nullable) {
        if (("YES".equals(nullable)) || ("yes".equals(nullable)) || ("y".equals(nullable))
                || ("Y".equals(nullable))) {
            return "Y";
        }
        if (("NO".equals(nullable)) || ("N".equals(nullable)) || ("no".equals(nullable))
                || ("n".equals(nullable))) {
            return "N";
        }
        return null;
    }

    /**
     * 类型转换
     */
    public static String getType(String dataType, String precision, String scale) {
        dataType = dataType.toLowerCase();
        if (dataType.contains("char") || dataType.contains("text"))
            dataType = "String";
        else if (dataType.contains("bit"))
            dataType = "Boolean";
        else if (dataType.contains("bigint"))
            dataType = "Long";
        else if (dataType.contains("int"))
            dataType = "Integer";
        else if (dataType.contains("float"))
            dataType = "Float";
        else if (dataType.contains("double"))
            dataType = "Double";
        else if (dataType.contains("number")) {
            if ((StrUtil.isNotBlank(scale)) && (Integer.parseInt(scale) > 0))
                dataType = "BigDecimal";
            else if ((StrUtil.isNotBlank(precision)) && (Integer.parseInt(precision) > 6))
                dataType = "Long";
            else
                dataType = "Integer";
        } else if (dataType.contains("decimal"))
            dataType = "BigDecimal";
        else if (dataType.contains("date"))
            dataType = "Date";
        else if (dataType.contains("time"))
            dataType = "Timestamp";
        else if (dataType.contains("clob"))
            dataType = "Clob";
        else if (dataType.contains("datetime")) {
            dataType = "Date";
        } else {
            dataType = "Object";
        }
        return dataType;
    }
}
