package cn.xuemz.generator.utils;

import java.io.File;

/**
 * 代码生成目标文件路径工具
 *
 * @author xue_mz
 */
public final class CodegenPathUtil {

    private CodegenPathUtil() {
    }

    public static String resolveRelativePath(String tableName, String genType) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        return switch (genType) {
            case "entity" -> "\\pojo\\entity\\" + className + "Do.java";
            case "controller" -> "\\controller\\" + className + "Controller.java";
            case "service" -> "\\service\\" + className + "Service.java";
            case "mapper" -> "\\mapper\\" + className + "Mapper.java";
            case "pageDto" -> "\\pojo\\dto\\Find" + className + "PageDto.java";
            default -> throw new IllegalArgumentException("未知生成类型: " + genType);
        };
    }

    public static File resolveTargetFile(String pckPath, String tableName, String genType) {
        String normalizedPath = normalizeOutputPath(pckPath);
        String relativePath = resolveRelativePath(tableName, genType).replace("\\", "/");
        return new File(normalizedPath + relativePath);
    }

    public static String normalizeOutputPath(String path) {
        String normalized = path.replace("\\", "/");
        if (!normalized.endsWith("/")) {
            normalized += "/";
        }
        return normalized;
    }
}
