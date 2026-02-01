package com.bank.userservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.bank.userservice.dto.LoginRequest;
import com.bank.userservice.dto.RegisterRequest;
import com.bank.userservice.dto.RefreshTokenRequest;
import com.bank.userservice.dto.AuthResponse;
import com.bank.userservice.dto.ErrorResponse;
import com.bank.userservice.service.AuthService;
import com.bank.userservice.security.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = Logger.getLogger(AuthController.class.getName());

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        String clientIp = getClientIpAddress(request);
        
        try {
            logger.info("Login attempt for user: " + loginRequest.getUsername() + 
                       " from IP: " + clientIp + " [TraceID: " + traceId + "]");
            
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            AuthResponse response = authService.generateAuthResponse(authentication);
            
            logger.info("Successful login for user: " + loginRequest.getUsername() + 
                       " [TraceID: " + traceId + "]");
            
            return ResponseEntity.ok(response);
            
        } catch (BadCredentialsException e) {
            logger.warning("Failed login attempt for user: " + loginRequest.getUsername() + 
                          " from IP: " + clientIp + " [TraceID: " + traceId + "]");
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_001",
                "Invalid username or password",
                "Authentication failed for user: " + loginRequest.getUsername(),
                HttpStatus.UNAUTHORIZED.value(),
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        } catch (Exception e) {
            logger.severe("Login error for user: " + loginRequest.getUsername() + 
                         " [TraceID: " + traceId + "] Error: " + e.getMessage());
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_002",
                "Authentication service error",
                "An unexpected error occurred during authentication",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest, HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        String clientIp = getClientIpAddress(request);
        
        try {
            logger.info("Registration attempt for user: " + registerRequest.getUsername() + 
                       " from IP: " + clientIp + " [TraceID: " + traceId + "]");
            
            ResponseEntity<?> response = authService.registerUser(registerRequest);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.info("Successful registration for user: " + registerRequest.getUsername() + 
                           " [TraceID: " + traceId + "]");
            }
            
            return response;
            
        } catch (Exception e) {
            logger.severe("Registration error for user: " + registerRequest.getUsername() + 
                         " [TraceID: " + traceId + "] Error: " + e.getMessage());
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_003",
                "Registration service error",
                "An unexpected error occurred during registration",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshRequest, HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        
        try {
            logger.info("Token refresh attempt [TraceID: " + traceId + "]");
            
            String refreshToken = refreshRequest.getRefreshToken();
            
            // Validate refresh token
            if (!jwtTokenProvider.validateToken(refreshToken)) {
                ErrorResponse errorResponse = new ErrorResponse(
                    "AUTH_004",
                    "Invalid refresh token",
                    "The provided refresh token is invalid or expired",
                    401,
                    request.getRequestURI(),
                    "user-service"
                );
                errorResponse.setTraceId(traceId);
                
                return ResponseEntity.status(401).body(errorResponse);
            }
            
            // Generate new tokens
            String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
            AuthResponse response = authService.refreshAuthTokens(username);
            
            logger.info("Successful token refresh for user: " + username + " [TraceID: " + traceId + "]");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Token refresh error [TraceID: " + traceId + "] Error: " + e.getMessage());
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_006",
                "Token refresh failed",
                "An error occurred while refreshing the token",
                500,
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        String username = request.getHeader("X-Username");
        
        try {
            SecurityContextHolder.clearContext();
            
            // Here you could add token to blacklist if implementing token blacklisting
            // tokenBlacklistService.blacklistToken(token);
            
            logger.info("Successful logout for user: " + username + " [TraceID: " + traceId + "]");
            
            return ResponseEntity.ok().body("Logged out successfully");
            
        } catch (Exception e) {
            logger.severe("Logout error [TraceID: " + traceId + "] Error: " + e.getMessage());
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_007",
                "Logout failed",
                "An error occurred during logout",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-ID");
        String username = request.getHeader("X-Username");
        String userId = request.getHeader("X-User-ID");
        String role = request.getHeader("X-User-Role");
        
        try {
            // Token is already validated by the gateway, so we just return user info
            AuthResponse response = new AuthResponse();
            response.setUsername(username);
            response.setMessage("Token is valid");
            
            logger.info("Token validation successful for user: " + username + " [TraceID: " + traceId + "]");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.severe("Token validation error [TraceID: " + traceId + "] Error: " + e.getMessage());
            
            ErrorResponse errorResponse = new ErrorResponse(
                "AUTH_008",
                "Token validation failed",
                "An error occurred during token validation",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI(),
                "user-service"
            );
            errorResponse.setTraceId(traceId);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
} 