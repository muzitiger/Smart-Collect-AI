package com.ai.collection.common.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * AI服务熔断器配置
 */
@Configuration
public class AICircuitBreakerConfig {

    /**
     * AI服务熔断器注册表
     */
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.ofDefaults();
    }

    /**
     * AI聊天服务熔断器
     */
    @Bean
    public CircuitBreaker aiChatServiceCircuitBreaker(CircuitBreakerRegistry registry) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50) // 失败率阈值50%
                .waitDurationInOpenState(Duration.ofSeconds(30)) // 熔断器打开状态等待时间
                .slidingWindowSize(10) // 滑动窗口大小
                .minimumNumberOfCalls(5) // 最小调用次数
                .slowCallRateThreshold(50) // 慢调用率阈值
                .slowCallDurationThreshold(Duration.ofSeconds(10)) // 慢调用时间阈值
                .build();

        return registry.circuitBreaker("ai-chat-service", config);
    }

    /**
     * AI嵌入服务熔断器
     */
    @Bean
    public CircuitBreaker aiEmbeddingServiceCircuitBreaker(CircuitBreakerRegistry registry) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .slowCallRateThreshold(50)
                .slowCallDurationThreshold(Duration.ofSeconds(15)) // 嵌入服务可能需要更长时间
                .build();

        return registry.circuitBreaker("ai-embedding-service", config);
    }
}