package com.fitness.EventService.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient newsWebClient(WebClient.Builder builder) {
        return builder
                .baseUrl("https://newsapi.org")
                .build();
    }
}