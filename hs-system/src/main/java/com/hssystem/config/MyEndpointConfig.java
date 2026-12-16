package com.hssystem.config;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.ApplicationContext;

import javax.websocket.server.ServerEndpointConfig;

public class MyEndpointConfig extends ServerEndpointConfig.Configurator {

    private static AutowireCapableBeanFactory factory;

    public static void setApplicationContext(ApplicationContext context) {
        factory = context.getAutowireCapableBeanFactory();
    }

    @Override
    public <T> T getEndpointInstance(Class<T> endpointClass) throws InstantiationException {
        T endpoint = super.getEndpointInstance(endpointClass);
        if (factory != null) {
            factory.autowireBean(endpoint); // 注入 Spring Bean
        }
        return endpoint;
    }

}
