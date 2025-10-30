package com.ai.collection.common.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * AI服务健康检查测试
 */
@ExtendWith(MockitoExtension.class)
class AIServiceHealthConfigTest {

    @Mock
    private ChatLanguageModel chatLanguageModel;

    private AIServiceHealthConfig healthConfig;

    @BeforeEach
    void setUp() {
        healthConfig = new AIServiceHealthConfig(chatLanguageModel);
    }

    @Test
    void testHealthCheckSuccess() {
        // 模拟AI服务正常响应
        when(chatLanguageModel.generate(anyString())).thenReturn("Hello! I'm working fine.");

        Map<String, Object> health = healthConfig.checkHealth();

        assertEquals("UP", health.get("status"));
        assertEquals("AI service is available", health.get("message"));
        assertTrue(health.containsKey("test_response_length"));
    }

    @Test
    void testHealthCheckFailureEmptyResponse() {
        // 模拟AI服务返回空响应
        when(chatLanguageModel.generate(anyString())).thenReturn("");

        Map<String, Object> health = healthConfig.checkHealth();

        assertEquals("DOWN", health.get("status"));
        assertEquals("AI service returned empty response", health.get("message"));
    }

    @Test
    void testHealthCheckFailureNullResponse() {
        // 模拟AI服务返回null
        when(chatLanguageModel.generate(anyString())).thenReturn(null);

        Map<String, Object> health = healthConfig.checkHealth();

        assertEquals("DOWN", health.get("status"));
        assertEquals("AI service returned empty response", health.get("message"));
    }

    @Test
    void testHealthCheckFailureException() {
        // 模拟AI服务抛出异常
        when(chatLanguageModel.generate(anyString()))
            .thenThrow(new RuntimeException("Connection timeout"));

        Map<String, Object> health = healthConfig.checkHealth();

        assertEquals("DOWN", health.get("status"));
        assertEquals("AI service is unavailable", health.get("message"));
        assertEquals("Connection timeout", health.get("error"));
    }

    @Test
    void testIsHealthySuccess() {
        // 模拟AI服务正常响应
        when(chatLanguageModel.generate(anyString())).thenReturn("Hello! I'm working fine.");

        boolean isHealthy = healthConfig.isHealthy();

        assertTrue(isHealthy);
    }

    @Test
    void testIsHealthyFailure() {
        // 模拟AI服务抛出异常
        when(chatLanguageModel.generate(anyString()))
            .thenThrow(new RuntimeException("Connection timeout"));

        boolean isHealthy = healthConfig.isHealthy();

        assertFalse(isHealthy);
    }
}