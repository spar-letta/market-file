package com.cmis.file.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    String userHome = System.getProperty("user.home"); // e.g., /home/enock
//    Path filePath = Paths.get(userHome, "cmis-files", "files", filename);



    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String URL_NAME = String.format("%s%s%s", "file:", userHome, "/cmis-files/files");
        registry.addResourceHandler("/files/**")
                .addResourceLocations(URL_NAME);
    }
}
