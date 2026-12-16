package com.hssystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@Component
public class FileConfig {
    @Value("${upload.location}")
    public String location;

    @Value("${upload.maxFileSize}")
    public String maxFileSize;

    @Value("${upload.maxRequestSize}")
    public String maxRequestSize;

    private static FileConfig instance = null;

    @Bean
    public static FileConfig getInstance() {
        if (instance == null) {
            instance = new FileConfig();
        }
        return instance;
    }
}