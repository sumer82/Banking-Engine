package com.bank.gatewayservice.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;
import java.util.logging.Logger;

@Component
public class JwtUtil {

    private static final Logger logger = Logger.getLogger(JwtUtil.class.getName());

    @Value("${jwt.secret:mySecretKey}")
    private String secret;

    @Value("${jwt.expiration:86400000}") // 24 hours in milliseconds
    private Long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800000}") // 7 days in milliseconds
    private Long refreshExpiration;

    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Extract username from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract expiration date from token
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Extract specific claim from token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extract custom claim (like userId, role, etc.)
    public String extractClaim(String token, String claimName) {
        final Claims claims = extractAllClaims(token);
        return claims.get(claimName, String.class);
    }

    // Extract all claims from token
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            logger.warning("JWT token is expired: " + e.getMessage());
            throw new RuntimeException("JWT token is expired", e);
        } catch (UnsupportedJwtException e) {
            logger.warning("JWT token is unsupported: " + e.getMessage());
            throw new RuntimeException("JWT token is unsupported", e);
        } catch (MalformedJwtException e) {
            logger.warning("JWT token is malformed: " + e.getMessage());
            throw new RuntimeException("JWT token is malformed", e);
        } catch (SignatureException e) {
            logger.warning("JWT signature validation failed: " + e.getMessage());
            throw new RuntimeException("JWT signature validation failed", e);
        } catch (IllegalArgumentException e) {
            logger.warning("JWT token compact is invalid: " + e.getMessage());
            throw new RuntimeException("JWT token compact is invalid", e);
        }
    }

    // Check if token is expired
    public Boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            logger.warning("Error checking token expiration: " + e.getMessage());
            return true; // Consider expired if we can't determine
        }
    }

    // Validate token
    public Boolean isTokenValid(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return false;
            }
            
            // Extract claims to validate token structure and signature
            Claims claims = extractAllClaims(token);
            
            // Check if token is expired
            if (isTokenExpired(token)) {
                logger.warning("Token is expired");
                return false;
            }
            
            // Additional validations can be added here
            // For example: check issuer, audience, etc.
            
            logger.info("Token validation successful for user: " + claims.getSubject());
            return true;
            
        } catch (Exception e) {
            logger.warning("Token validation failed: " + e.getMessage());
            return false;
        }
    }

    // Validate token (legacy method for backward compatibility)
    public void validateToken(String token) {
        if (!isTokenValid(token)) {
            throw new RuntimeException("Invalid JWT token");
        }
    }

    // Check if token is a refresh token
    public Boolean isRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String tokenType = claims.get("tokenType", String.class);
            return "refresh".equals(tokenType);
        } catch (Exception e) {
            logger.warning("Error checking if token is refresh token: " + e.getMessage());
            return false;
        }
    }

    // Get token type (access or refresh)
    public String getTokenType(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.get("tokenType", String.class);
        } catch (Exception e) {
            logger.warning("Error getting token type: " + e.getMessage());
            return null;
        }
    }

    // Get remaining time until token expires (in milliseconds)
    public Long getTokenRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration.getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            logger.warning("Error getting token remaining time: " + e.getMessage());
            return 0L;
        }
    }

    // Check if token will expire soon (within next 5 minutes)
    public Boolean isTokenExpiringSoon(String token) {
        try {
            Long remainingTime = getTokenRemainingTime(token);
            return remainingTime != null && remainingTime < 300000; // 5 minutes
        } catch (Exception e) {
            logger.warning("Error checking if token is expiring soon: " + e.getMessage());
            return true;
        }
    }

    // Extract user role from token
    public String extractUserRole(String token) {
        return extractClaim(token, "role");
    }

    // Extract user ID from token
    public String extractUserId(String token) {
        return extractClaim(token, "userId");
    }

    // Check if user has specific role
    public Boolean hasRole(String token, String requiredRole) {
        try {
            String userRole = extractUserRole(token);
            return requiredRole.equals(userRole);
        } catch (Exception e) {
            logger.warning("Error checking user role: " + e.getMessage());
            return false;
        }
    }

    // Getters for configuration values (useful for other components)
    public Long getJwtExpiration() {
        return jwtExpiration;
    }

    public Long getRefreshExpiration() {
        return refreshExpiration;
    }
} 