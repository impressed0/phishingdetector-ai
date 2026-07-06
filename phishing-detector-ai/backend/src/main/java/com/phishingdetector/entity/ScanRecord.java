package com.phishingdetector.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "scan_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScanRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String inputType; // "URL" or "EMAIL"

    @Column(nullable = false, columnDefinition = "TEXT")
    private String inputContent;

    @Column(nullable = false)
    private Double riskScore; // 0.0 - 100.0

    @Column(nullable = false, length = 10)
    private String riskLevel; // "LOW", "MEDIUM", "HIGH"

    @Column(columnDefinition = "TEXT")
    private String suspiciousWords; // comma-separated values

    @Column(length = 255)
    private String domainName; // If URL

    @Column(length = 50)
    private String domainRisk; // "SAFE", "SUSPICIOUS", "DANGEROUS", "N/A"

    @Column(columnDefinition = "TEXT")
    private String reasons; // JSON or comma-separated reasons for risk score

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
