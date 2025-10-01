package com.customercare;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "openai.api.key=test-key-for-context-loading"
})
class VoiceRagAssistantApplicationTests {

    @Test
    void contextLoads() {
        // Test that the application context loads successfully
        // Document ingestion will fail gracefully without a valid API key
        // which is expected behavior for tests
    }
}

