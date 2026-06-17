package cn.xuemz.generator.gen;

import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CommUtil;
import cn.xuemz.generator.utils.PageParserUtil;
import org.apache.velocity.VelocityContext;

/**
 * 生成Service
 *
 * @author xue_mz
 */
public class GenerateService {

    public String genService(String tableName, String pckPath, String author, String explain, boolean overwrite) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        String serviceName = CodegenPathUtil.resolveRelativePath(tableName, "service");

        VelocityContext context = CommUtil.getVelocityContext(className, author, explain);

        return PageParserUtil.writerPage(context, "ServiceTemplate.vm", pckPath, serviceName, overwrite);
    }
}
