package cn.xuemz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 启动类
 *
 * @author xue_mz
 */
@EnableTransactionManagement
@SpringBootApplication
public class XueMZSpringBootAdminJavaApplication {
    public static void main(String[] args) {
        SpringApplication.run(XueMZSpringBootAdminJavaApplication.class, args);
    }
}
