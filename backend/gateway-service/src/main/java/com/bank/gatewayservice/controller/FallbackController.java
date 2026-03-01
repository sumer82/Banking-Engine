package com.bank.gatewayservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FallbackController {

    @GetMapping("/fallback/userService")
    public Map<String, String> userServiceFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", "User Service is currently unavailable. Please try again later.");
        return response;
    }

    @GetMapping("/fallback/positionService")
    public Map<String, String> positionServiceFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", "Position Service is currently unavailable. Please try again later.");
        return response;
    }

    @GetMapping("/fallback/notificationService")
    public Map<String, String> notificationServiceFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", "Notification Service is currently unavailable. Please try again later.");
        return response;
    }
}
