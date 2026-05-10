package com.heima.springboot.websocket;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring 上下文持有者
 *
 * 功能说明：
 * - 在非 Spring 管理的类中获取 Spring Bean
 * - 解决 @ServerEndpoint 实例无法使用 @Autowired 注入的问题
 *
 * 使用场景：
 * - @ServerEndpoint 标注的类每次连接都会创建新实例
 * - Spring 不会管理这些实例，所以无法直接使用 @Autowired
 * - 通过这个工具类，可以在任意位置获取 Spring 容器中的 Bean
 *
 * 使用方式：
 * - WebSocketServer 中通过 SpringContextHolder.getBean(UserService.class) 获取 UserService
 */
@Component
public class SpringContextHolder implements ApplicationContextAware {

    /**
     * Spring 应用上下文
     */
    private static ApplicationContext applicationContext;

    /**
     * 实现 ApplicationContextAware 接口的回调方法
     * Spring 容器启动时会自动调用此方法，传入 ApplicationContext
     *
     * @param applicationContext Spring 应用上下文
     * @throws BeansException 如果获取失败
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringContextHolder.applicationContext = applicationContext;
    }

    /**
     * 获取 Spring 容器中的 Bean
     *
     * @param clazz Bean 的类型
     * @param <T> 泛型类型
     * @return Bean 实例
     */
    public static <T> T getBean(Class<T> clazz) {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext 未初始化");
        }
        return applicationContext.getBean(clazz);
    }

    /**
     * 根据名称获取 Bean
     *
     * @param name Bean 的名称
     * @return Bean 实例
     */
    public static Object getBean(String name) {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext 未初始化");
        }
        return applicationContext.getBean(name);
    }
}
