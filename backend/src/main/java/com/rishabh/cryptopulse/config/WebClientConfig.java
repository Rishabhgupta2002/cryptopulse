package com.rishabh.cryptopulse.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${cryptopulse.anthropic.api-key:}")
    private String anthropicApiKey;

    @Bean
    public WebClient coinGeckoClient() {
        return WebClient.builder()
                .baseUrl("https://api.coingecko.com/api/v3")
                .build();
    }

    @Bean
    public WebClient newsApiClient(@Value("${cryptopulse.news.api-key:}") String newsApiKey) {
        return WebClient.builder()
                .baseUrl("https://newsapi.org/v2")
                .defaultHeader("X-Api-Key", newsApiKey)
                .build();
    }

    @Bean
    public WebClient anthropicClient() {
        return WebClient.builder()
                .baseUrl("https://api.anthropic.com/v1")
                .defaultHeader("x-api-key", anthropicApiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("content-type", "application/json")
                .build();
    }
}
