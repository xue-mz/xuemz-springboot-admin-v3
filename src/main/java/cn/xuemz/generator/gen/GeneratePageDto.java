package cn.xuemz.generator.gen;

import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CommUtil;
import cn.xuemz.generator.utils.PageParserUtil;
import org.apache.velocity.VelocityContext;

/**
 * 生成PageDto
 *
 * @author xue_mz
 */
public class GeneratePageDto {

    public String genGeneratePageDto(String tableName, String pckPath, String author, String explain, boolean overwrite) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        String serviceName = CodegenPathUtil.resolveRelativePath(tableName, "pageDto");

        VelocityContext context = CommUtil.getVelocityContext(className, author, explain);

        return PageParserUtil.writerPage(context, "PageDtoTemplate.vm", pckPath, serviceName, overwrite);
    }
}
