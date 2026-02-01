package com.bank.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class InternalAuthenticationFilter extends OncePerRequestFilter {

    private final String interServiceSecret;
    private static final String INTERNAL_TOKEN_HEADER = "X-Internal-Token";

    public InternalAuthenticationFilter(String interServiceSecret) {
        this.interServiceSecret = interServiceSecret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String internalToken = request.getHeader(INTERNAL_TOKEN_HEADER);
        
        // Skip auth endpoints
        if (request.getRequestURI().startsWith("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Verify internal token for service-to-service communication
        if (internalToken == null || !internalToken.equals(interServiceSecret)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }

        filterChain.doFilter(request, response);
    }
} 