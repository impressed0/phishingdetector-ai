package com.phishingdetector.service;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

@Service
public class DomainVerifier {

    private final List<String> trustedBrands = Arrays.asList(
            "paypal", "google", "microsoft", "apple", "netflix", "amazon", "facebook", "instagram", "chase", "bankofamerica"
    );

    private final List<String> trustedTlds = Arrays.asList(
            "com", "org", "net", "edu", "gov", "io", "co", "uk", "de", "fr"
    );

    public String extractDomain(String urlString) {
        if (urlString == null || urlString.isEmpty()) {
            return "";
        }
        
        try {
            String cleanedUrl = urlString.trim();
            if (!cleanedUrl.startsWith("http://") && !cleanedUrl.startsWith("https://")) {
                cleanedUrl = "http://" + cleanedUrl;
            }
            URI uri = new URI(cleanedUrl);
            String domain = uri.getHost();
            if (domain != null) {
                return domain.startsWith("www.") ? domain.substring(4) : domain;
            }
            return cleanedUrl.split("/")[0];
        } catch (Exception e) {
            // Fallback string extraction
            String host = urlString.replaceFirst("^(https?://)?(www\\.)?", "");
            int slashIndex = host.indexOf('/');
            if (slashIndex != -1) {
                host = host.substring(0, slashIndex);
            }
            int portIndex = host.indexOf(':');
            if (portIndex != -1) {
                host = host.substring(0, portIndex);
            }
            return host;
        }
    }

    public String verifyDomainReputation(String domain) {
        if (domain == null || domain.isEmpty()) {
            return "N/A";
        }

        domain = domain.toLowerCase();

        // 1. IP Address check
        if (domain.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")) {
            return "DANGEROUS";
        }

        // 2. Brand impersonation / Typosquatting check
        for (String brand : trustedBrands) {
            if (domain.contains(brand)) {
                // If it contains the brand name, check if it's the exact official domain.
                // e.g., "paypal.com", "paypal.co.uk", "amazon.de" are safe.
                // but "paypal-login-update.com", "secure-paypal.net", "netflix-billing.org" are suspicious.
                boolean isOfficial = false;
                for (String tld : trustedTlds) {
                    if (domain.equals(brand + "." + tld) || domain.endsWith("." + brand + "." + tld)) {
                        isOfficial = true;
                        break;
                    }
                }
                if (!isOfficial) {
                    return "SUSPICIOUS";
                }
            }
        }

        // 3. Check for suspicious TLDs often associated with phishing campaigns
        List<String> suspiciousTlds = Arrays.asList("xyz", "top", "work", "info", "ru", "cc", "fit", "tk", "ga", "cf", "gq", "ml");
        for (String tld : suspiciousTlds) {
            if (domain.endsWith("." + tld)) {
                return "SUSPICIOUS";
            }
        }

        // 4. Heavy subdomain nesting
        long dotCount = domain.chars().filter(ch -> ch == '.').count();
        if (dotCount >= 3) {
            return "SUSPICIOUS";
        }

        return "SAFE";
    }
}
