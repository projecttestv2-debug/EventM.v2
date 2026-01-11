package com.campus.eventmanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * Provides health check endpoint for Render and monitoring
 * 
 * Endpoint: GET /health
 * Returns: { "status": "UP" }
 */
@RestController
@RequestMapping("/")
public class HealthController {

    /**
     * Health check endpoint
     * Used by Render to verify the application is running
     * 
     * @return Health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Campus Event Management System");
        return ResponseEntity.ok(response);
    }
}
