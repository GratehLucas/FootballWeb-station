package com.wn.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "football.api")
@Data
public class FootballApiConfig {
    private String juheUrl = "http://v.juhe.cn/football/";  // 聚合API地址
    private String juheKey;
    private String rapidApiHost;
    private String rapidApiKey;
    private Integer syncInterval = 30;// 同步间隔(分钟)
}
