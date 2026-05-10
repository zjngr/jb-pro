package com.heima.springboot.websocket;

import jakarta.servlet.ServletContext;
import jakarta.websocket.server.ServerContainer;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
public class WebsocketConfiguration {

    @Bean
    public ServerEndpointExporter serverEndpointExporter(){
        return new ServerEndpointExporter();
    }

    @Bean
    public ServletContextInitializer servletContextInitializer() {
        return new ServletContextInitializer() {
            @Override
            public void onStartup(ServletContext servletContext) {
                // 获取 WebSocket 容器
                ServerContainer container = (ServerContainer) servletContext.getAttribute(
                    "jakarta.websocket.server.ServerContainer"
                );
                if (container != null) {
                    // 设置最大空闲超时时间为 10 分钟（600,000 毫秒）
                    container.setDefaultMaxSessionIdleTimeout(600000L);
                    // 设置二进制消息缓冲区大小
                    container.setDefaultMaxBinaryMessageBufferSize(8192);
                    // 设置文本消息缓冲区大小
                    container.setDefaultMaxTextMessageBufferSize(8192);
                }
            }
        };
    }
}
