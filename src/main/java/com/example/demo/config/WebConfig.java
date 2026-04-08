package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 🔥 强制映射：访问 /uploads/xxx 就去项目根目录的 uploads/ 找
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}