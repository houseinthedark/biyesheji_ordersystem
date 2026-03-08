package org.example.ordersystem.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Web配置
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.static-root-dir:}")
    private String staticRootDir;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String root = (staticRootDir == null || staticRootDir.trim().isEmpty())
                ? Paths.get(System.getProperty("user.dir"), "static").toAbsolutePath().normalize().toString()
                : Paths.get(staticRootDir.trim()).toAbsolutePath().normalize().toString();
        String fileLocation = "file:" + root.replace("\\", "/") + "/";
        registry.addResourceHandler("/static/**")
                .addResourceLocations(fileLocation, "classpath:/static/");
    }
}
