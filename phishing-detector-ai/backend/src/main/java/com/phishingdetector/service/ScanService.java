package com.phishingdetector.service;

import com.phishingdetector.entity.ScanRecord;
import com.phishingdetector.repository.ScanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScanService {

    private static final Logger logger = LoggerFactory.getLogger(ScanService.class);

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    @Autowired
    private ScanRepository scanRepository;

    @Autowired
    private DomainVerifier domainVerifier;

    private final RestTemplate restTemplate = new RestTemplate();

    private final List<String> suspiciousKeywords = Arrays.asList(
            "verify", "urgent", "account", "login", "password", "security", "update", "bank", 
            "alert", "suspended", "limited", "giftcard", "free", "win", "reward", 
            "paypal", "netflix", "amazon", "microsoft", "google", "apple", "action required", 
            "immediately", "unusual activity", "billing", "signin", "support", "secure", 
            "verification", "confirm", "deposit", "shares", "crypto", "bitcoin"
    );

    public ScanRecord scanInput(String inputContent, String inputType) {
        String cleanedInput = inputContent.trim();
        String type = inputType.toUpperCase();
        
        ScanRecord record = new ScanRecord();
        record.setInputType(type);
        record.setInputContent(cleanedInput);
        
        Double score = 0.0;
        String riskLevel = "LOW";
        String suspiciousWordsStr = "";
        String domainName = "";
        String domainRisk = "N/A";
        List<String> reasons = new ArrayList<>();

        // Check for domain verification if URL
        if ("URL".equals(type)) {
            domainName = domainVerifier.extractDomain(cleanedInput);
            domainRisk = domainVerifier.verifyDomainReputation(domainName);
            record.setDomainName(domainName);
            record.setDomainRisk(domainRisk);
            
            if ("DANGEROUS".equals(domainRisk)) {
                reasons.add("Domain uses a numeric IP address");
            } else if ("SUSPICIOUS".equals(domainRisk)) {
                reasons.add("Domain matches a typo-squatted brand or a suspicious top-level domain");
            }
        }

        // Detect suspicious keywords
        List<String> matchedWords = new ArrayList<>();
        String lowerInput = cleanedInput.toLowerCase();
        for (String keyword : suspiciousKeywords) {
            if (lowerInput.contains(keyword)) {
                matchedWords.add(keyword);
            }
        }
        suspiciousWordsStr = String.join(", ", matchedWords);
        record.setSuspiciousWords(suspiciousWordsStr);

        // Try calling the AI Service
        try {
            String endpoint = "URL".equals(type) ? "/analyze/url" : "/analyze/email";
            String fullUrl = aiServiceUrl + endpoint;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, String> requestBody = new HashMap<>();
            if ("URL".equals(type)) {
                requestBody.put("url", cleanedInput);
            } else {
                requestBody.put("text", cleanedInput);
            }

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
            logger.info("Calling AI service at: {}", fullUrl);
            
            Map<String, Object> response = restTemplate.postForObject(fullUrl, request, Map.class);
            
            if (response != null) {
                logger.info("AI response received successfully.");
                score = ((Number) response.get("score")).doubleValue();
                riskLevel = (String) response.get("risk_level");
                
                if ("URL".equals(type)) {
                    List<String> aiReasons = (List<String>) response.get("reasons");
                    if (aiReasons != null) {
                        reasons.addAll(aiReasons);
                    }
                } else {
                    List<Map<String, Object>> features = (List<Map<String, Object>>) response.get("contributing_features");
                    if (features != null && !features.isEmpty()) {
                        String featuresStr = features.stream()
                                .map(f -> (String) f.get("word"))
                                .collect(Collectors.joining(", "));
                        reasons.add("Top AI indicators: " + featuresStr);
                    }
                }
            } else {
                throw new RuntimeException("Empty response from AI Service");
            }

        } catch (Exception e) {
            logger.warn("Failed to contact AI service ({}). Using Java backend fallback classifier.", e.getMessage());
            // Fallback heuristic scoring
            score = calculateFallbackScore(cleanedInput, type, domainRisk, matchedWords);
            if (score >= 70.0) {
                riskLevel = "HIGH";
            } else if (score >= 35.0) {
                riskLevel = "MEDIUM";
            } else {
                riskLevel = "LOW";
            }
            
            reasons.add("AI Service offline. Analyzed using fallback heuristics.");
            if (!matchedWords.isEmpty()) {
                reasons.add("Suspicious keywords detected: " + String.join(", ", matchedWords));
            }
            if ("URL".equals(type) && !"SAFE".equals(domainRisk) && !"N/A".equals(domainRisk)) {
                reasons.add("Domain safety check flagged domain as: " + domainRisk);
            }
        }

        record.setRiskScore(score);
        record.setRiskLevel(riskLevel);
        record.setReasons(String.join("; ", reasons));

        return scanRepository.save(record);
    }

    private Double calculateFallbackScore(String content, String type, String domainRisk, List<String> matchedWords) {
        double score = 10.0; // Base score
        
        // 1. Keyword impact
        score += matchedWords.size() * 12.0;
        
        if ("URL".equals(type)) {
            // 2. Domain impact
            if ("DANGEROUS".equals(domainRisk)) {
                score += 45.0;
            } else if ("SUSPICIOUS".equals(domainRisk)) {
                score += 30.0;
            }
            
            // 3. Length impact
            if (content.length() > 80) {
                score += 15.0;
            }
            // 4. Insecure connection
            if (content.startsWith("http://")) {
                score += 10.0;
            }
        } else {
            // Email length/critical words density impact
            if (content.toLowerCase().contains("urgent") || content.toLowerCase().contains("immediately")) {
                score += 15.0;
            }
            if (content.toLowerCase().contains("password") || content.toLowerCase().contains("verify")) {
                score += 15.0;
            }
        }
        
        return Math.min(99.9, Math.max(1.0, score));
    }

    public List<ScanRecord> getScanHistory() {
        return scanRepository.findAllByOrderByCreatedAtDesc();
    }

    public Map<String, Object> getStats() {
        long total = scanRepository.countAllScans();
        long threats = scanRepository.countThreats();
        long urlCount = scanRepository.countUrlScans();
        long emailCount = scanRepository.countEmailScans();
        Double avgScore = scanRepository.getAverageRiskScore();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalScans", total);
        stats.put("totalThreats", threats);
        stats.put("urlScansCount", urlCount);
        stats.put("emailScansCount", emailCount);
        stats.put("averageRiskScore", avgScore != null ? round(avgScore, 1) : 0.0);
        stats.put("threatDetectionRate", total > 0 ? round(((double) threats / total) * 100, 1) : 0.0);
        
        return stats;
    }

    public void clearHistory() {
        scanRepository.deleteAll();
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }
}
