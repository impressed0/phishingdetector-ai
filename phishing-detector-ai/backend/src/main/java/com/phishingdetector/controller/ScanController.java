package com.phishingdetector.controller;

import com.phishingdetector.entity.ScanRecord;
import com.phishingdetector.service.ScanService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scan")
@CrossOrigin(origins = "*", allowedHeaders = "*")
@Validated
public class ScanController {

    @Autowired
    private ScanService scanService;

    @Data
    public static class ScanRequest {
        @NotBlank(message = "Content cannot be blank")
        private String content;

        @NotBlank(message = "Type cannot be blank")
        private String type; // "URL" or "EMAIL"
    }

    @PostMapping
    public ResponseEntity<ScanRecord> performScan(@RequestBody @Validated ScanRequest request) {
        if (!"URL".equalsIgnoreCase(request.getType()) && !"EMAIL".equalsIgnoreCase(request.getType())) {
            return ResponseEntity.badRequest().build();
        }
        ScanRecord result = scanService.scanInput(request.getContent(), request.getType());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history")
    public ResponseEntity<List<ScanRecord>> getHistory() {
        List<ScanRecord> history = scanService.getScanHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = scanService.getStats();
        return ResponseEntity.ok(stats);
    }
}
