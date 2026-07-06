package com.phishingdetector.controller;

import com.phishingdetector.service.ScanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AdminController {

    @Autowired
    private ScanService scanService;

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @DeleteMapping("/history/clear")
    public ResponseEntity<Map<String, String>> clearHistory() {
        scanService.clearHistory();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Scan history has been successfully cleared.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // 1. Check Database connection
        boolean dbHealthy = false;
        try {
            scanService.getStats(); // Tries to fetch count, validating db
            dbHealthy = true;
        } catch (Exception e) {
            health.put("databaseError", e.getMessage());
        }
        health.put("database", dbHealthy ? "UP" : "DOWN");

        // 2. Check AI Microservice connection
        boolean aiHealthy = false;
        try {
            String url = aiServiceUrl + "/health";
            Map<String, Object> aiResponse = restTemplate.getForObject(url, Map.class);
            if (aiResponse != null && "healthy".equals(aiResponse.get("status"))) {
                aiHealthy = true;
            }
        } catch (Exception e) {
            health.put("aiServiceError", e.getMessage());
        }
        health.put("aiService", aiHealthy ? "UP" : "DOWN");
        health.put("aiServiceUrl", aiServiceUrl);

        return ResponseEntity.ok(health);
    }
}
