package com.bank.gatewayservice.exception;

import com.bank.gatewayservice.dto.ErrorResponse;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.logging.Logger;

@Component
@Order(-1) // High priority to handle exceptions before default handlers
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-ID");
        if (traceId == null) {
            traceId = UUID.randomUUID().toString();
        }

        String path = exchange.getRequest().getURI().getPath();
        
        logger.severe("Global exception handler - Path: " + path + 
                     " [TraceID: " + traceId + "] Error: " + ex.getMessage());

        ErrorResponse errorResponse;
        HttpStatus status;

        if (ex instanceof ResponseStatusException) {
            ResponseStatusException rse = (ResponseStatusException) ex;
            status = (HttpStatus) rse.getStatusCode();
            errorResponse = new ErrorResponse(
                "GW_" + status.value(),
                rse.getReason() != null ? rse.getReason() : status.getReasonPhrase(),
                ex.getMessage(),
                status.value(),
                path,
                "gateway-service"
            );
        } else if (ex instanceof java.net.ConnectException) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            errorResponse = new ErrorResponse(
                "GW_503",
                "Service temporarily unavailable",
                "Unable to connect to downstream service: " + ex.getMessage(),
                status.value(),
                path,
                "gateway-service"
            );
        } else if (ex instanceof java.util.concurrent.TimeoutException) {
            status = HttpStatus.GATEWAY_TIMEOUT;
            errorResponse = new ErrorResponse(
                "GW_504",
                "Gateway timeout",
                "Request timeout while processing: " + ex.getMessage(),
                status.value(),
                path,
                "gateway-service"
            );
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorResponse = new ErrorResponse(
                "GW_500",
                "Internal server error",
                "An unexpected error occurred: " + ex.getMessage(),
                status.value(),
                path,
                "gateway-service"
            );
        }

        errorResponse.setTraceId(traceId);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        exchange.getResponse().getHeaders().add("X-Trace-ID", traceId);

        try {
            String errorJson = objectMapper.writeValueAsString(errorResponse);
            DataBuffer buffer = exchange.getResponse().bufferFactory()
                .wrap(errorJson.getBytes(StandardCharsets.UTF_8));
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            logger.severe("Error serializing error response: " + e.getMessage());
            return exchange.getResponse().setComplete();
        }
    }
} 