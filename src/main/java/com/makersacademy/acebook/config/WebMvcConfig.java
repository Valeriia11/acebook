package com.makersacademy.acebook.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve files saved to ./uploads/images/ at /uploads/images/**
        Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads", "images");
        String uploadPath = uploadDir.toUri().toString();

        // Also serve files saved to user's home directory ~/.acebook/uploads/images
        Path userHomeUploadDir = Paths.get(System.getProperty("user.home"), ".acebook", "uploads", "images");
        String userHomeUploadPath = userHomeUploadDir.toUri().toString();

        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations(uploadPath, userHomeUploadPath)
                .setCachePeriod(3600);
    }
}
