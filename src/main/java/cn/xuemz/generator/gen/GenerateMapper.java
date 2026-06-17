package cn.xuemz.generator.gen;

import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CommUtil;
import cn.xuemz.generator.utils.PageParserUtil;
import org.apache.velocity.VelocityContext;

/**
 * 生成Mapper
 *
 * @author xue_mz
 */
public class GenerateMapper {

    public String genMapper(String tableName, String pckPath, String author, String explain, boolean overwrite) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        String mapperName = CodegenPathUtil.resolveRelativePath(tableName, "mapper");

        VelocityContext context = CommUtil.getVelocityContext(className, author, explain);

        return PageParserUtil.writerPage(context, "MapperTemplate.vm", pckPath, mapperName, overwrite);
    }
}
