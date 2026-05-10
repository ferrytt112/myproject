package com.recommend.shop.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String jwtSecretKey = "change-me";
    private Integer jwtExpireDays = 365;
    private String staticDir = "./static";
    private String uploadDir = "./static/uploads";
}
