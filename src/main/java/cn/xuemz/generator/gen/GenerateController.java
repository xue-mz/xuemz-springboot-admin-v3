package cn.xuemz.generator.gen;

import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CommUtil;
import cn.xuemz.generator.utils.PageParserUtil;
import org.apache.velocity.VelocityContext;

/**
 * 生成Controller
 *
 * @author xue_mz
 */
public class GenerateController {

    public String genController(String tableName, String pckPath, String author, String explain, boolean overwrite) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        String classNameLower = className.substring(0, 1).toLowerCase()
                + className.substring(1);
        String controllerName = CodegenPathUtil.resolveRelativePath(tableName, "controller");

        VelocityContext context = CommUtil.getVelocityContext(className, classNameLower, author, explain);

        return PageParserUtil.writerPage(context, "ControllerTemplate.vm", pckPath, controllerName, overwrite);
    }
}
