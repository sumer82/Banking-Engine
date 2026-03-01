package com.bank.gatewayservice.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/api/users/**", "/api/auth/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("userServiceCB").setFallbackUri("forward:/fallback/userService")))
                        .uri("lb://user-service"))
                .route("position-service", r -> r
                        .path("/api/positions/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("positionServiceCB").setFallbackUri("forward:/fallback/positionService")))
                        .uri("lb://position-service"))
                .route("notification-service", r -> r
                        .path("/api/notifications/**", "/ws-notifications/**")
                        .filters(f -> f.circuitBreaker(c -> c.setName("notificationServiceCB").setFallbackUri("forward:/fallback/notificationService")))
                        .uri("lb://notification-service"))
                .build();
    }
} 