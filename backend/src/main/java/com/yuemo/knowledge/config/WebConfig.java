package com.yuemo.knowledge.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final CorsProperties corsProperties;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 允许的源 (生产环境建议配置具体的域名)
                .allowedOriginPatterns(getAllowedOrigins())
                // 允许的方法
                .allowedMethods(getAllowedMethods())
                // 允许的头部
                .allowedHeaders(getAllowedHeaders())
                // 允许携带凭证
                .allowCredentials(corsProperties.getAllowCredentials())
                // 预检请求缓存时间 (秒)
                .maxAge(corsProperties.getMaxAge());
    }

    private String[] getAllowedOrigins() {
        List<String> origins = corsProperties.getAllowedOrigins();
        return origins != null ? origins.toArray(new String[0]) : new String[]{"*"};
    }

    private String[] getAllowedMethods() {
        List<String> methods = corsProperties.getAllowedMethods();
        return methods != null ? methods.toArray(new String[0]) : new String[]{"GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"};
    }

    private String[] getAllowedHeaders() {
        List<String> headers = corsProperties.getAllowedHeaders();
        return headers != null ? headers.toArray(new String[0]) : new String[]{"*"};
    }
}
