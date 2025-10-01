package com.customercare.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class IntentService {

    private static final List<String> RETURNS_KEYWORDS = Arrays.asList(
            "return", "refund", "exchange", "money back", "send back", "replace"
    );

    private static final List<String> ORDER_STATUS_KEYWORDS = Arrays.asList(
            "order", "status", "tracking", "where", "delivery", "shipped", "arrive"
    );

    private static final List<String> BILLING_KEYWORDS = Arrays.asList(
            "bill", "payment", "charge", "invoice", "credit card", "pay"
    );

    public String detectIntent(String query) {
        String lowerQuery = query.toLowerCase();

        // Check for order status intent
        if (ORDER_STATUS_KEYWORDS.stream().anyMatch(lowerQuery::contains)) {
            return "ORDER_STATUS";
        }

        // Check for returns intent
        if (RETURNS_KEYWORDS.stream().anyMatch(lowerQuery::contains)) {
            return "RETURNS";
        }

        // Check for billing intent
        if (BILLING_KEYWORDS.stream().anyMatch(lowerQuery::contains)) {
            return "BILLING";
        }

        // Default to FAQ
        return "FAQ";
    }
}

