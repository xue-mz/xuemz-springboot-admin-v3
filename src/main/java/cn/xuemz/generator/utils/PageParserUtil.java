/**
 *
 */
package cn.xuemz.generator.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.Properties;

/**
 * @author xue_mz
 */
@Slf4j
public class PageParserUtil {

    private static VelocityEngine ve;

    private static final String CONTENT_ENCODING = "UTF-8";

    static {

    }

    public static String writerPage(VelocityContext context, String templateName, String fileDirPath, String targetFile) {
        return writerPage(context, templateName, fileDirPath, targetFile, false);
    }

    public static String writerPage(VelocityContext context, String templateName, String fileDirPath, String targetFile, boolean overwrite) {
        initVelocityEngine();
        try {
            final File file = new File(fileDirPath + targetFile);
            if (file.exists() && !overwrite) {
                throw new RuntimeException("文件已存在: " + file.getAbsolutePath());
            }
            if (!file.exists()) {
                new File(file.getParent()).mkdirs();
            } else {
                log.info("替换文件:{}", file.getAbsolutePath());
            }

            final Template template = PageParserUtil.ve.getTemplate(templateName, PageParserUtil.CONTENT_ENCODING);
            final FileOutputStream fos = new FileOutputStream(file);
            final BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(fos, PageParserUtil.CONTENT_ENCODING));
            template.merge(context, writer);
            writer.flush();
            writer.close();
            fos.close();
            log.info("生成文件：{}", file.getAbsolutePath());
            return file.getAbsolutePath();
        } catch (final RuntimeException e) {
            throw e;
        } catch (final Exception e) {
            log.error("生成文件失败: {}", targetFile, e);
            throw new RuntimeException("生成文件失败: " + targetFile, e);
        }
    }

    private static void initVelocityEngine() {
        if (PageParserUtil.ve != null) {
            return;
        }
        try {
            final String templateBasePath = System.getProperty("user.dir").replace("\\", "/") + "/src/main/resources/velocity";
            final Properties properties = new Properties();
            properties.setProperty("resource.loader", "file");
            properties.setProperty("file.resource.loader.description", "Velocity File Resource Loader");
            properties.setProperty("file.resource.loader.path", templateBasePath);
            properties.setProperty("file.resource.loader.cache", "true");
            properties.setProperty("file.resource.loader.modificationCheckInterval", "30");
            properties.setProperty("runtime.log.logsystem.class", "org.apache.velocity.runtime.log.Log4JLogChute");
            properties.setProperty("runtime.log.logsystem.log4j.logger", "org.apache.velocity");
            properties.setProperty("directive.set.null.allowed", "true");
            final VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.init(properties);
            PageParserUtil.ve = velocityEngine;
        } catch (final Exception e) {
            log.error(e.toString());
            throw new RuntimeException("初始化 Velocity 引擎失败", e);
        }
    }
}
