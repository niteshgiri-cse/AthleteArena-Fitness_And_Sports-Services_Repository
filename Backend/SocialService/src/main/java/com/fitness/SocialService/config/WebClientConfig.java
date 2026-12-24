package com.fitness.SocialService.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient mediaServiceWebClient(
            WebClient.Builder builder) {

        return builder
                .baseUrl("http://media-service")
                .filter((request, next) -> {

                    ServletRequestAttributes attributes =
                            (ServletRequestAttributes)
                                    RequestContextHolder.getRequestAttributes();

                    if (attributes == null) {
                        return Mono.error(
                                new IllegalStateException(
                                        "Current HTTP request not found"
                                )
                        );
                    }

                    HttpServletRequest currentRequest =
                            attributes.getRequest();

                    String authorization =
                            currentRequest.getHeader("Authorization");

                    if (authorization == null ||
                            authorization.isBlank()) {

                        return Mono.error(
                                new IllegalStateException(
                                        "Authorization token is missing"
                                )
                        );
                    }

                    ClientRequest updatedRequest =
                            ClientRequest.from(request)
                                    .headers(headers ->
                                            headers.set(
                                                    "Authorization",
                                                    authorization
                                            )
                                    )
                                    .build();

                    return next.exchange(updatedRequest);
                })
                .build();
    }
}