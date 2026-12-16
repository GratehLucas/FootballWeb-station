package com.wn.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AvatarConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录的绝对路径
        String projectPath = System.getProperty("user.dir");
        // 注意：路径末尾必须有斜杠，并且是 file: 开头
        String uploadPath = "file:" + projectPath + "/uploads/avatars/";

        System.out.println("静态资源映射路径: " + uploadPath);

        registry.addResourceHandler("/uploads/avatars/**")
                .addResourceLocations(uploadPath);
    }
}
