package com.vehicle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置 - 配置静态资源映射（文件上传访问路径）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 文件上传存储路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 配置静态资源映射，使上传的文件可以通过URL访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将/upload/**路径映射到文件上传目录
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
    }
}
