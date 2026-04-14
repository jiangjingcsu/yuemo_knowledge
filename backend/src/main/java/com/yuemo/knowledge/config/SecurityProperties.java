package com.yuemo.knowledge.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "security.auth")
public class SecurityProperties {

    /**
     * 允许放行的路径列表
     */
    private List<String> permitAllPaths;
}
