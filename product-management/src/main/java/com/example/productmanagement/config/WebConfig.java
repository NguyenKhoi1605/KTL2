package com.example.productmanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC configuration for serving static resources including uploaded images.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = Paths.get("uploads/product-images");
        String uploadDir = uploadPath.toFile().getAbsolutePath();
        
        registry.addResourceHandler("/uploads/product-images/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}
