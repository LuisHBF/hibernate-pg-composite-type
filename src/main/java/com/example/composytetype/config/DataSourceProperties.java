package com.example.composytetype.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.datasource")
public record DataSourceProperties(String url, String username, String password) {
}
