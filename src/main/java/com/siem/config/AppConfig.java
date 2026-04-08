package com.siem.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(ApplicationProperties.class)
public class AppConfig {

    @Bean(name = "elasticsearchWebClient")
    public WebClient elasticsearchWebClient(ApplicationProperties properties) {
        return WebClient.builder()
            .baseUrl(properties.getElasticsearch().getBaseUrl())
            .build();
    }

    @Bean(name = "aiWebClient")
    public WebClient aiWebClient(ApplicationProperties properties) {
        return WebClient.builder()
            .baseUrl(properties.getAi().getBaseUrl())
            .build();
    }
}
