package com.ai.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "application", "web-story"
        );
    }

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "message", "Welcome to Web Story API",
                "version", "1.0.0"
        );
    }
}