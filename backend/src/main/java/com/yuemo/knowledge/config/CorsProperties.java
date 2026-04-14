package com.yuemo.knowledge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

    /**
     * 允许的源 (生产环境建议配置具体的域名)
     */
    private List<String> allowedOrigins = List.of("*");

    /**
     * 允许的方法
     */
    private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH");

    /**
     * 允许的头部
     */
    private List<String> allowedHeaders = List.of("*");

    /**
     * 允许携带凭证
     */
    private Boolean allowCredentials = true;

    /**
     * 预检请求缓存时间 (秒)
     */
    private Long maxAge = 3600L;
}
