import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
import re
from urllib.parse import urlparse

class PhishingModel:
    def __init__(self):
        self.email_vectorizer = TfidfVectorizer(stop_words='english', lowercase=True, max_features=1000)
        self.email_classifier = LogisticRegression()
        
        self.url_vectorizer = TfidfVectorizer(analyzer='char', ngram_range=(3, 5), max_features=1000)
        self.url_classifier = LogisticRegression()
        
        self.is_trained = False
        self.suspicious_words = [
            "verify", "urgent", "account", "login", "password", "security", "update", "bank", 
            "alert", "suspended", "limited", "giftcard", "free", "win", "winner", "reward", 
            "paypal", "netflix", "amazon", "microsoft", "google", "apple", "action required", 
            "immediately", "unusual activity", "billing", "signin", "support", "secure", 
            "verification", "confirm", "deposit", "inheritance", "shares", "crypto", "bitcoin"
        ]
        
    def train(self):
        # 1. Train Email Classifier with typical phishing and safe email texts
        phishing_emails = [
            "URGENT: Your account has been suspended! Please click here to verify your password immediately or your bank account will be closed.",
            "Verify your Netflix billing information now. Failure to update payment will result in subscription cancellation.",
            "Congratulations! You won a $1000 Amazon gift card! Click this link to claim your reward.",
            "Alert: Unusual login attempt detected from Russia. Sign in immediately to secure your Microsoft Office account.",
            "Dear customer, your PayPal security details need to be updated. Please click the link to confirm your identity.",
            "Crypto deposit successful! You received 0.5 BTC. Click here to withdraw your funds to your wallet.",
            "Action Required: Your Apple ID is locked due to security reasons. Unlock it by verifying your details at our support page.",
            "Verify your email credentials within 24 hours to prevent permanent account deletion. IT Help Desk.",
            "Your package from DHL is waiting for delivery. Pay the $1.99 customs fee at our secure portal to release it.",
            "Get rich quick! Invest $100 in our new AI cryptocurrency trading bot and earn 500% returns guaranteed.",
            "Your bank account has been limited due to suspicious transactions. Access our secure server to restore full features."
        ]
        
        safe_emails = [
            "Hi John, can we schedule our weekly sync meeting for tomorrow at 10 AM? Let me know if that works.",
            "Your weekly newsletter from Medium: top stories in Software Engineering and Machine Learning this week.",
            "Hi, here is the PDF draft of the diploma project report we discussed yesterday. Please review and add comments.",
            "Thanks for your order! Your receipt for Invoice #10294 is attached. We will notify you when it ships.",
            "Hi Team, just a reminder that the office will be closed on Friday for the public holiday. Have a great weekend!",
            "Welcome to GitHub! Let's get you started. Check out our guides on repositories and commits.",
            "Your monthly electric bill is ready. Log in to your utility account online to view the statement details.",
            "Hi Sarah, thanks for invitation to your birthday party! I will definitely be there. See you on Saturday.",
            "Hi, your subscription to Spotify has been successfully renewed. Thank you for your payment.",
            "The system update will take place tonight at 2 AM. Expect brief downtime of about 10 minutes."
        ]
        
        emails = phishing_emails + safe_emails
        email_labels = [1] * len(phishing_emails) + [0] * len(safe_emails)
        
        X_email = self.email_vectorizer.fit_transform(emails)
        self.email_classifier.fit(X_email, email_labels)
        
        # 2. Train URL Classifier
        phishing_urls = [
            "http://paypal-security-update-login-verify.com",
            "http://netflix-billing-update-account.net/signin",
            "https://secure-login-wellsfargo.com/update/index.html",
            "http://amazn-giftcard-winner.xyz/claim",
            "http://192.168.1.105/bankofamerica/login.php",
            "http://googlesecurity-account-alert.org",
            "http://sign-in-apple-id.support-verification.info",
            "http://secure-update-chase-online.net",
            "http://paypaI-login.com/webapps/home", # notice the capital I instead of l
            "http://dhl-package-tracking-fee.top/delivery",
            "http://free-steam-keys.ru/giveaway"
        ]
        
        safe_urls = [
            "https://www.google.com",
            "https://github.com/trending",
            "https://medium.com/@user/learning-vue-3-typescript",
            "https://www.netflix.com/browse",
            "https://www.paypal.com/signin",
            "https://stackoverflow.com/questions/ask",
            "https://www.amazon.com/gp/cart",
            "https://en.wikipedia.org/wiki/Phishing",
            "https://spring.io/projects/spring-boot",
            "https://docs.vuejs.org/guide/introduction.html",
            "https://raw.githubusercontent.com/main/file.json"
        ]
        
        urls = phishing_urls + safe_urls
        url_labels = [1] * len(phishing_urls) + [0] * len(safe_urls)
        
        X_url = self.url_vectorizer.fit_transform(urls)
        self.url_classifier.fit(X_url, url_labels)
        
        self.is_trained = True
        print("AI models trained successfully.")

    def analyze_email(self, text: str):
        if not self.is_trained:
            self.train()
            
        # Get ML prediction
        X = self.email_vectorizer.transform([text])
        prob = self.email_classifier.predict_proba(X)[0][1] # probability of class 1 (phishing)
        
        # Extract features/reasons
        matched_words = []
        lower_text = text.lower()
        for word in self.suspicious_words:
            if word in lower_text:
                matched_words.append(word)
                
        # Find which words contributed to the classification (model explanation)
        feature_names = self.email_vectorizer.get_feature_names_out()
        coefs = self.email_classifier.coef_[0]
        words_in_text = self.email_vectorizer.build_analyzer()(text)
        
        contributing_words = []
        for word in set(words_in_text):
            if word in feature_names:
                idx = np.where(feature_names == word)[0][0]
                weight = coefs[idx]
                if weight > 0.1: # positive weight means phishing indicator
                    contributing_words.append({"word": word, "weight": float(weight)})
        
        # Sort by weight descending
        contributing_words = sorted(contributing_words, key=lambda x: x["weight"], reverse=True)
        
        # Heuristic override if probability is low but matches multiple critical words
        critical_matches = len(matched_words)
        if critical_matches >= 3 and prob < 0.5:
            prob = min(0.75, 0.4 + 0.1 * critical_matches)
            
        risk_level = "LOW"
        if prob >= 0.7:
            risk_level = "HIGH"
        elif prob >= 0.35:
            risk_level = "MEDIUM"
            
        return {
            "score": round(prob * 100, 1),
            "risk_level": risk_level,
            "suspicious_words": matched_words,
            "contributing_features": contributing_words[:5]
        }

    def analyze_url(self, url: str):
        if not self.is_trained:
            self.train()
            
        # Standardize url input
        if not url.startswith(("http://", "https://")):
            url_to_parse = "http://" + url
        else:
            url_to_parse = url
            
        parsed = urlparse(url_to_parse)
        domain = parsed.netloc or parsed.path.split("/")[0]
        
        # 1. ML classification
        X = self.url_vectorizer.transform([url])
        prob = self.url_classifier.predict_proba(X)[0][1]
        
        # 2. Heuristic checks
        features = {
            "has_ip": bool(re.match(r"^\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}$", domain)),
            "url_length": len(url),
            "dot_count": url.count('.'),
            "hyphen_count": url.count('-'),
            "is_https": url.startswith("https://"),
            "has_at_symbol": "@" in url,
            "subdomain_count": max(0, domain.count('.') - 1)
        }
        
        # Brand impersonation check
        brands = ["paypal", "netflix", "amazon", "google", "microsoft", "apple", "facebook", "steam", "chase", "bankofamerica"]
        impersonation = None
        
        # Check if brand matches but domain is not the official brand domain
        for brand in brands:
            if brand in domain.lower():
                # E.g. "paypal-security-update.com" is bad, but "paypal.com" or "www.paypal.com" is fine
                is_official = re.match(rf"^(www\.)?{brand}\.[a-z]{{2,6}}$", domain.lower())
                if not is_official:
                    impersonation = brand
                    break
                    
        # Apply heuristic scoring modifiers
        score_modifier = 0.0
        reasons = []
        
        if features["has_ip"]:
            score_modifier += 0.4
            reasons.append("URL domain is an raw IP address instead of a domain name")
        if features["has_at_symbol"]:
            score_modifier += 0.25
            reasons.append("URL contains '@' symbol, which can hide the actual destination")
        if features["subdomain_count"] >= 3:
            score_modifier += 0.2
            reasons.append(f"High number of subdomains ({features['subdomain_count']})")
        if features["url_length"] > 75:
            score_modifier += 0.15
            reasons.append("Very long URL, often used to hide the real domain name")
        if impersonation:
            score_modifier += 0.5
            reasons.append(f"Impersonation of brand '{impersonation}' detected in domain")
        if not features["is_https"]:
            score_modifier += 0.15
            reasons.append("Insecure connection (HTTP instead of HTTPS)")
            
        # Combine ML and heuristic scores
        final_prob = min(0.99, max(0.01, prob + score_modifier))
        
        # Extract matched suspicious keywords
        matched_words = []
        for word in self.suspicious_words:
            if word in url.lower():
                matched_words.append(word)
                
        risk_level = "LOW"
        if final_prob >= 0.7:
            risk_level = "HIGH"
        elif final_prob >= 0.35:
            risk_level = "MEDIUM"
            
        return {
            "score": round(final_prob * 100, 1),
            "risk_level": risk_level,
            "features": features,
            "impersonation": impersonation,
            "reasons": reasons,
            "suspicious_words": matched_words
        }
