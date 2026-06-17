package cn.xuemz.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

/**
 * Spring 上下文工具类，用于在非 Spring 管理的类中获取 Bean。
 *
 * @author xue_mz
 */
@Component
public class SpringContextUtils implements ApplicationContextAware {

    private static volatile ApplicationContext applicationContext;

    private SpringContextUtils() {
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext context) throws BeansException {
        SpringContextUtils.applicationContext = context;
    }

    /**
     * 获取 ApplicationContext 实例
     */
    public static ApplicationContext getApplicationContext() {
        return requireContext();
    }

    /**
     * 根据 Bean 名称获取实例
     *
     * @param name Bean 名称
     */
    public static Object getBean(String name) {
        return requireContext().getBean(name);
    }

    /**
     * 根据类型获取 Bean 实例
     *
     * @param requiredType Bean 类型
     */
    public static <T> T getBean(Class<T> requiredType) {
        return requireContext().getBean(requiredType);
    }

    /**
     * 根据名称和类型获取 Bean 实例
     *
     * @param name         Bean 名称
     * @param requiredType Bean 类型
     */
    public static <T> T getBean(String name, Class<T> requiredType) {
        return requireContext().getBean(name, requiredType);
    }

    /**
     * 判断容器中是否包含指定名称的 Bean
     *
     * @param name Bean 名称
     */
    public static boolean containsBean(String name) {
        return requireContext().containsBean(name);
    }

    /**
     * 判断指定名称的 Bean 是否为单例
     *
     * @param name Bean 名称
     */
    public static boolean isSingleton(String name) {
        return requireContext().isSingleton(name);
    }

    /**
     * 获取指定名称 Bean 的类型
     *
     * @param name Bean 名称
     */
    public static Class<?> getType(String name) {
        return requireContext().getType(name);
    }

    private static ApplicationContext requireContext() {
        ApplicationContext context = applicationContext;
        if (context == null) {
            throw new IllegalStateException("ApplicationContext 尚未初始化，请确认 SpringContextUtils 已被容器加载");
        }
        return context;
    }
}
