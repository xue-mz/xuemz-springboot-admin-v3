package cn.xuemz.generator.gen;

import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CommUtil;
import cn.xuemz.generator.utils.CreateBeanUtil;
import cn.xuemz.generator.utils.PageParserUtil;
import org.apache.velocity.VelocityContext;

/**
 * 生成实体
 *
 * @author xue_mz
 */
public class GenerateEntity {

    public String genEntity(String tableName, String pckPath, String author, String explain, CreateBeanUtil createBeanUtil, boolean overwrite) {
        String className = CommUtil.formatTableNameToClassName(tableName);
        String entityName = CodegenPathUtil.resolveRelativePath(tableName, "entity");
        VelocityContext context = new VelocityContext();
        context.put("createDate" , CommUtil.stringDate());
        context.put("className" , className);
        context.put("author" , author);
        context.put("tableName" , tableName);
        context.put("explain" , explain);
        try {
            context.put("feilds" , createBeanUtil.getBeanFeilds(tableName));
        } catch (Exception e) {
            throw new RuntimeException("解析表字段失败: " + tableName, e);
        }
        return PageParserUtil.writerPage(context, "EntityTemplate.vm", pckPath, entityName, overwrite);
    }
}
