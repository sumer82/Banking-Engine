package com.bank.userservice.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import java.util.function.Supplier;

public class GatewayIpAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private final String gatewayIp;

    public GatewayIpAuthorizationManager(String gatewayIp) {
        this.gatewayIp = gatewayIp;
    }

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext context) {
        HttpServletRequest request = context.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        String realIp = request.getHeader("X-Real-IP");
        
        // Check if request came through our gateway
        boolean isFromGateway = (forwardedFor != null && forwardedFor.startsWith(gatewayIp)) ||
                              (realIp != null && realIp.equals(gatewayIp));
                              
        return new AuthorizationDecision(isFromGateway);
    }
} 