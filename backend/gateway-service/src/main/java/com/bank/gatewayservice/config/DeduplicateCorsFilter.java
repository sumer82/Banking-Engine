package com.bank.gatewayservice.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class DeduplicateCorsFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            HttpHeaders headers = exchange.getResponse().getHeaders();
            if (headers.containsKey(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN)) {
                List<String> values = headers.get(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
                if (values != null && values.size() > 1) {
                    // Retain only the last one (added by the Gateway)
                    String lastValue = values.get(values.size() - 1);
                    headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, lastValue);
                }
            }
            if (headers.containsKey(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS)) {
                List<String> values = headers.get(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS);
                if (values != null && values.size() > 1) {
                    String lastValue = values.get(values.size() - 1);
                    headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, lastValue);
                }
            }
        }));
    }

    @Override
    public int getOrder() {
        // High order to run after other filters have added their headers
        return Ordered.LOWEST_PRECEDENCE;
    }
}
