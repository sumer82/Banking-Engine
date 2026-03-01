package com.bank.gatewayservice.filter;

import com.bank.gatewayservice.dto.ErrorResponse;
import com.bank.gatewayservice.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());
    
    @Autowired
    private JwtUtil jwtUtil;

    @Value("${inter-service.secret}")
    private String interServiceSecret;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // Public endpoints that don't require authentication
    private final List<String> publicEndpoints = Arrays.asList(
        "/api/auth/",
        "/actuator/health",
        "/v3/api-docs",
        "/swagger-ui",
        "/ws-notifications"
    );

    @Override
    public int getOrder() {
        return -100; // High priority
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String traceId = UUID.randomUUID().toString();
        
        // Skip authentication for public endpoints
        if (isPublicEndpoint(path)) {
            logger.info("Public endpoint accessed: " + path + " [TraceID: " + traceId + "]");
            return chain.filter(exchange);
        }

        // Extract JWT token
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warning("Missing or invalid Authorization header for path: " + path + " [TraceID: " + traceId + "]");
            return handleError(exchange, "AUTH_001", "Missing or invalid Authorization header", 
                HttpStatus.UNAUTHORIZED, path, traceId);
        }

        String token = authHeader.substring(7);
        
        try {
            // Validate JWT token
            if (!jwtUtil.isTokenValid(token)) {
                logger.warning("Invalid JWT token for path: " + path + " [TraceID: " + traceId + "]");
                return handleError(exchange, "AUTH_002", "Invalid or expired JWT token", 
                    HttpStatus.UNAUTHORIZED, path, traceId);
            }

            // Extract user information from token
            String username = jwtUtil.extractUsername(token);
            String userId = jwtUtil.extractClaim(token, "userId");
            String role = jwtUtil.extractClaim(token, "role");
            
            // Add user information to request headers for downstream services
            ServerHttpRequest authenticatedRequest = request.mutate()
                .header("X-Trace-ID", traceId)
                .header("X-User-ID", userId)
                .header("X-Username", username)
                .header("X-User-Role", role)
                .header("X-Internal-Token", interServiceSecret)
                .build();

            logger.info("Authenticated request for user: " + username + " [TraceID: " + traceId + "]");
            
            return chain.filter(exchange.mutate().request(authenticatedRequest).build());
                
        } catch (Exception e) {
            logger.severe("JWT validation error for path: " + path + 
                " [TraceID: " + traceId + "] Error: " + e.getMessage());
            return handleError(exchange, "AUTH_003", "Token validation failed: " + e.getMessage(), 
                HttpStatus.UNAUTHORIZED, path, traceId);
        }
    }

    private boolean isPublicEndpoint(String path) {
        return publicEndpoints.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> handleError(ServerWebExchange exchange, String errorCode, String message, 
                                  HttpStatus status, String path, String traceId) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        response.getHeaders().add("X-Trace-ID", traceId);

        ErrorResponse errorResponse = new ErrorResponse(
            errorCode, 
            message, 
            "Authentication failed at gateway level", 
            status.value(), 
            path, 
            "gateway-service"
        );
        errorResponse.setTraceId(traceId);

        try {
            String errorJson = objectMapper.writeValueAsString(errorResponse);
            DataBuffer buffer = response.bufferFactory().wrap(errorJson.getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Flux.just(buffer));
        } catch (Exception e) {
            logger.severe("Error serializing error response: " + e.getMessage());
            return response.setComplete();
        }
    }
}
