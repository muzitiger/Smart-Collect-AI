package com.ai.collection.common.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * AI服务健康检查配置
 */
@Component("aiServiceHealth")
public class AIServiceHealthConfig {

    private static final Logger logger = LoggerFactory.getLogger(AIServiceHealthConfig.class);
    
    private final ChatLanguageModel chatLanguageModel;

    public AIServiceHealthConfig(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }

    /**
     * 检查AI服务健康状态
     */
    public Map<String, Object> checkHealth() {
        Map<String, Object> healthInfo = new HashMap<>();
        
        try {
            // 发送简单的测试消息来检查AI服务连接
            String testResponse = chatLanguageModel.generate("Hello");
            
            if (testResponse != null && !testResponse.trim().isEmpty()) {
                healthInfo.put("status", "UP");
                healthInfo.put("message", "AI service is available");
                healthInfo.put("test_response_length", testResponse.length());
                logger.debug("AI service health check passed");
            } else {
                healthInfo.put("status", "DOWN");
                healthInfo.put("message", "AI service returned empty response");
                logger.warn("AI service health check failed: empty response");
            }
        } catch (Exception e) {
            healthInfo.put("status", "DOWN");
            healthInfo.put("message", "AI service is unavailable");
            healthInfo.put("error", e.getMessage());
            logger.error("AI service health check failed", e);
        }
        
        return healthInfo;
    }

    /**
     * 简单的健康检查，返回布尔值
     */
    public boolean isHealthy() {
        try {
            String testResponse = chatLanguageModel.generate("Hello");
            return testResponse != null && !testResponse.trim().isEmpty();
        } catch (Exception e) {
            logger.debug("AI service health check failed: {}", e.getMessage());
            return false;
        }
    }
}