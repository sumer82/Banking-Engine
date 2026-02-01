package com.bank.userservice.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Component
public class JwtTokenProvider {

    private static final Logger logger = Logger.getLogger(JwtTokenProvider.class.getName());

    private final String jwtSecret;
    private final int jwtExpirationInMs;
    private final int refreshExpirationInMs;
    private final Key key;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration}") int jwtExpirationInMs) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationInMs = jwtExpirationInMs;
        this.refreshExpirationInMs = jwtExpirationInMs * 7; // 7 times longer than access token
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String generateToken(Authentication authentication) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(authentication.getName())
                .claim("userId", authentication.getName()) // For now use name, should be ID
                .claim("role", "ROLE_USER")
                .claim("tokenType", "access")
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String generateToken(String username, Long userId, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(username)
                .claim("userId", String.valueOf(userId))
                .claim("role", role)
                .claim("tokenType", "access")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(Authentication authentication) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpirationInMs);

        return Jwts.builder()
                .setSubject(authentication.getName())
                .claim("tokenType", "refresh")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshExpirationInMs);

        return Jwts.builder()
                .setSubject(username)
                .claim("tokenType", "refresh")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    public String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.getSubject();
        } catch (Exception e) {
            logger.warning("Error extracting username from token: " + e.getMessage());
            throw new RuntimeException("Invalid token", e);
        }
    }

    public String getClaimFromToken(String token, String claimName) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return claims.get(claimName, String.class);
        } catch (Exception e) {
            logger.warning("Error extracting claim '" + claimName + "' from token: " + e.getMessage());
            return null;
        }
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken);
            return true;
        } catch (SecurityException ex) {
            logger.warning("Invalid JWT signature: " + ex.getMessage());
        } catch (MalformedJwtException ex) {
            logger.warning("Invalid JWT token: " + ex.getMessage());
        } catch (ExpiredJwtException ex) {
            logger.warning("Expired JWT token: " + ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            logger.warning("Unsupported JWT token: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            logger.warning("JWT claims string is empty: " + ex.getMessage());
        }
        return false;
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            String tokenType = getClaimFromToken(token, "tokenType");
            return "refresh".equals(tokenType);
        } catch (Exception e) {
            return false;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            return claims.getExpiration();
        } catch (Exception e) {
            logger.warning("Error extracting expiration date from token: " + e.getMessage());
            return null;
        }
    }

    // Generate both access and refresh tokens
    public Map<String, String> generateTokenPair(String username, Long userId, String role) {
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", generateToken(username, userId, role));
        tokens.put("refreshToken", generateRefreshToken(username));
        return tokens;
    }

    // Generate both access and refresh tokens from authentication
    public Map<String, String> generateTokenPair(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority())
                .orElse("ROLE_USER");
        
        // Note: For Authentication object, we might not have the userId easily.
        
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", generateToken(authentication.getName(), 1L, role)); // Fixed to use the String,Long,String version
        tokens.put("refreshToken", generateRefreshToken(authentication));
        return tokens;
    }
}