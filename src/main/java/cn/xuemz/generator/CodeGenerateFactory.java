package cn.xuemz.generator;

import cn.xuemz.generator.gen.*;
import cn.xuemz.generator.utils.CreateBeanUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 代码生成器（命令行入口，推荐使用 Web 可视化页面操作）
 *
 * @author xue_mz
 */
@Slf4j
public class CodeGenerateFactory {

    private final static String pckPath = System.getProperty("user.dir").replace("\\", "/") + ("/src/main/java/cn/xuemz/");

    /**
     * 命令行生成代码，需自行注入 CreateBeanUtil 或配置数据库连接
     */
    public static void codeGenerate(String tableName, String author, String explain, CreateBeanUtil createBeanUtil) {
        try {
            GenerateEntity entity = new GenerateEntity();
            entity.genEntity(tableName, pckPath, author, explain, createBeanUtil, true);
            GenerateController controller = new GenerateController();
            controller.genController(tableName, pckPath, author, explain, true);
            GenerateService service = new GenerateService();
            service.genService(tableName, pckPath, author, explain, true);
            GenerateMapper mapper = new GenerateMapper();
            mapper.genMapper(tableName, pckPath, author, explain, true);
            GeneratePageDto pageDto = new GeneratePageDto();
            pageDto.genGeneratePageDto(tableName, pckPath, author, explain, true);
        } catch (final Exception e) {
            log.error("代码生成失败: {}", tableName, e);
        }
    }

    public static void main(String[] args) {
        log.warn("推荐使用管理后台「代码生成」页面进行操作，操作记录将自动保存到数据库。");
        log.warn("命令行模式需通过 Spring 容器获取 CreateBeanUtil，请使用 CodeGeneratorController API。");
    }
}
