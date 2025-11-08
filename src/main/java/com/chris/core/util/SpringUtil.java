package com.chris.core.util;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;

/**
 * Spring 工具类 - 提供便捷访问 Spring 容器的静态方法，特别是在非 Spring 管理的类中使用。
 * <p>
 *     通过实现 {@link BeanFactoryPostProcessor} 和 {@link ApplicationContextAware} 接口，
 *     可以在 Spring 容器初始化时，将 BeanFactory 和 ApplicationContext 分别赋值给静态变量。（类似于生命周期钩子）
 * </p>
 */
@Component
@Slf4j
public final class SpringUtil implements BeanFactoryPostProcessor, ApplicationContextAware {

    /**
     * -- GETTER --
     *  获取 BeanFactory
     */
    @Getter
    private static ConfigurableListableBeanFactory beanFactory;
    /**
     * -- GETTER --
     *  获取 ApplicationContext
     */
    @Getter
    private static ApplicationContext applicationContext;

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        SpringUtil.beanFactory = beanFactory;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringUtil.applicationContext = applicationContext;
    }

    public static void clearCacheByName(String cacheName) {
        try {
            // 获取Spring的CacheManager
            CacheManager cacheManager = getBean(CacheManager.class);
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
                log.info("清除缓存: {}", cacheName);
            }
        } catch (Exception e) {
            log.warn("清除缓存失败: {}", cacheName, e);
        }
    }

    public static void clearCacheByKey(String cacheName, Object key) {
        try {
            CacheManager cacheManager = getBean(CacheManager.class);
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.evict(key);
                log.info("清除缓存: {} - key: {}", cacheName, key);
            }
        } catch (Exception e) {
            log.warn("清除缓存失败: {} - key: {}", cacheName, key, e);
        }
    }

    // ==================== Bean 获取相关 ====================

    /**
     * 根据名称获取 Bean
     */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(String name) throws BeansException {
        return (T) beanFactory.getBean(name);
    }

    /**
     * 根据类型获取 Bean
     */
    public static <T> T getBean(Class<T> clz) throws BeansException {
        return beanFactory.getBean(clz);
    }

    /**
     * 根据名称和类型获取 Bean
     */
    public static <T> T getBean(String name, Class<T> clz) throws BeansException {
        return beanFactory.getBean(name, clz);
    }

    /**
     * 获取指定类型的所有 Bean
     */
    public static <T> Map<String, T> getBeansOfType(Class<T> type) throws BeansException {
        return beanFactory.getBeansOfType(type);
    }

    /**
     * 获取指定类型的所有 Bean 名称
     */
    public static String[] getBeanNamesForType(Class<?> type) {
        return beanFactory.getBeanNamesForType(type);
    }

    /**
     * 根据泛型类型获取 Bean
     */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(ResolvableType resolvableType) throws BeansException {
        return (T) beanFactory.getBeanProvider(resolvableType).getIfAvailable();
    }

    // ==================== Bean 判断相关 ====================

    /**
     * 判断是否包含指定名称的 Bean
     */
    public static boolean containsBean(String name) {
        return beanFactory.containsBean(name);
    }

    /**
     * 判断指定 Bean 是否为单例
     */
    public static boolean isSingleton(String name) {
        return beanFactory.isSingleton(name);
    }

    /**
     * 判断指定 Bean 是否为原型
     */
    public static boolean isPrototype(String name) {
        return beanFactory.isPrototype(name);
    }

    /**
     * 判断指定类型的 Bean 是否存在
     */
    public static boolean containsBean(Class<?> clz) {
        try {
            beanFactory.getBean(clz);
            return true;
        } catch (BeansException e) {
            return false;
        }
    }

    // ==================== Bean 类型与别名相关 ====================

    /**
     * 获取 Bean 的类型
     */
    public static Class<?> getType(String name) {
        return beanFactory.getType(name);
    }

    /**
     * 获取 Bean 的别名
     */
    public static String[] getAliases(String name) {
        return beanFactory.getAliases(name);
    }

    // ==================== AOP 相关 ====================

    /**
     * 获取 AOP 代理对象
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAopProxy() {
        return (T) AopContext.currentProxy();
    }

    // ==================== 环境配置相关 ====================

    /**
     * 获取所有激活的配置文件
     */
    public static String[] getActiveProfiles() {
        return applicationContext.getEnvironment().getActiveProfiles();
    }

    /**
     * 获取第一个激活的配置文件
     */
    public static String getActiveProfile() {
        String[] profiles = getActiveProfiles();
        return profiles.length > 0 ? profiles[0] : null;
    }

    /**
     * 判断是否包含指定的激活配置
     */
    public static boolean hasActiveProfile(String profile) {
        return Arrays.asList(getActiveProfiles()).contains(profile);
    }

    /**
     * 获取配置属性值
     */
    public static String getProperty(String key) {
        return applicationContext.getEnvironment().getProperty(key);
    }

    /**
     * 获取配置属性值，带默认值
     */
    public static String getProperty(String key, String defaultValue) {
        return applicationContext.getEnvironment().getProperty(key, defaultValue);
    }

    /**
     * 获取配置属性值，指定类型
     */
    public static <T> T getProperty(String key, Class<T> targetType) {
        return applicationContext.getEnvironment().getProperty(key, targetType);
    }

    /**
     * 获取配置属性值，指定类型和默认值
     */
    public static <T> T getProperty(String key, Class<T> targetType, T defaultValue) {
        return applicationContext.getEnvironment().getProperty(key, targetType, defaultValue);
    }

    /**
     * 判断是否包含指定的配置属性
     */
    public static boolean containsProperty(String key) {
        return applicationContext.getEnvironment().containsProperty(key);
    }

    // ==================== 容器相关 ====================

    /**
     * 获取应用名称
     */
    public static String getApplicationName() {
        return getProperty("spring.application.name");
    }
}
