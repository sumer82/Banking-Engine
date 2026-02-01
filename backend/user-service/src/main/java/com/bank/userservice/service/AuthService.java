package com.bank.userservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bank.userservice.dto.AuthResponse;
import com.bank.userservice.dto.RegisterRequest;
import com.bank.userservice.entity.User;
import com.bank.userservice.repository.UserRepository;
import com.bank.userservice.security.JwtTokenProvider;

import java.util.Map;
import java.util.logging.Logger;

@Service
public class AuthService {

    private static final Logger logger = Logger.getLogger(AuthService.class.getName());

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    public AuthResponse generateAuthResponse(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        // Generate both access and refresh tokens with userId and role
        Map<String, String> tokenPair = tokenProvider.generateTokenPair(user.getUsername(), user.getId(), "ROLE_USER");
        String accessToken = tokenPair.get("accessToken");
        String refreshToken = tokenPair.get("refreshToken");

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .message("Login successful")
                .build();
    }

    public ResponseEntity<?> registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return ResponseEntity.badRequest().body("Username is already taken");
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Email is already in use");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setMobileNumber(registerRequest.getMobileNumber());
        user.setActive(true);

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    public AuthResponse refreshAuthTokens(String username) {
        try {
            logger.info("Refreshing tokens for user: " + username);
            
            // Find the user by username
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));

            // Check if user is active
            if (!user.isActive()) {
                throw new RuntimeException("User account is inactive: " + username);
            }

            // Generate new access and refresh tokens
            Map<String, String> tokenPair = tokenProvider.generateTokenPair(user.getUsername(), user.getId(), "ROLE_USER");
            String newAccessToken = tokenPair.get("accessToken");
            String newRefreshToken = tokenPair.get("refreshToken");

            logger.info("Successfully generated new tokens for user: " + username);

            // Build and return the auth response
            return AuthResponse.builder()
                    .token(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .build();

        } catch (Exception e) {
            logger.severe("Failed to refresh tokens for user: " + username + " Error: " + e.getMessage());
            throw new RuntimeException("Failed to refresh tokens for user: " + username, e);
        }
    }
}