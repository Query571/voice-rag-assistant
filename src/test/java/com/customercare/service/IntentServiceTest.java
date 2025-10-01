package com.customercare.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntentServiceTest {

    private IntentService intentService;

    @BeforeEach
    void setUp() {
        intentService = new IntentService();
    }

    @Test
    void testDetectReturnsIntent() {
        String query = "What is your return policy?";
        String intent = intentService.detectIntent(query);
        assertEquals("RETURNS", intent);
    }

    @Test
    void testDetectOrderStatusIntent() {
        String query = "Where is my order 12345?";
        String intent = intentService.detectIntent(query);
        assertEquals("ORDER_STATUS", intent);
    }

    @Test
    void testDetectBillingIntent() {
        String query = "What payment methods do you accept?";
        String intent = intentService.detectIntent(query);
        assertEquals("BILLING", intent);
    }

    @Test
    void testDetectFAQIntent() {
        String query = "Do you ship internationally?";
        String intent = intentService.detectIntent(query);
        assertEquals("FAQ", intent);
    }

    @Test
    void testRefundKeyword() {
        String query = "How do I get a refund?";
        String intent = intentService.detectIntent(query);
        assertEquals("RETURNS", intent);
    }

    @Test
    void testTrackingKeyword() {
        String query = "I need tracking information";
        String intent = intentService.detectIntent(query);
        assertEquals("ORDER_STATUS", intent);
    }
}

