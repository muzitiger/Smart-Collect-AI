package com.ai.collection.common.service;

import com.ai.collection.common.event.AIServiceCallEvent;
import com.ai.collection.common.exception.AIServiceException;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.util.function.Supplier;

/**
 * AI服务基类
 * 提供通用的AI服务功能，包括监控、熔断器、错误处理等
 */
public abstract class BaseAIService {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    protected final ChatLanguageModel chatLanguageModel;
    protected final EmbeddingModel embeddingModel;
    protected final ApplicationEventPublisher eventPublisher;
    protected final CircuitBreaker chatCircuitBreaker;
    protected final CircuitBreaker embeddingCircuitBreaker;

    protected BaseAIService(ChatLanguageModel chatLanguageModel,
                          EmbeddingModel embeddingModel,
                          ApplicationEventPublisher eventPublisher,
                          CircuitBreaker chatCircuitBreaker,
                          CircuitBreaker embeddingCircuitBreaker) {
        this.chatLanguageModel = chatLanguageModel;
        this.embeddingModel = embeddingModel;
        this.eventPublisher = eventPublisher;
        this.chatCircuitBreaker = chatCircuitBreaker;
        this.embeddingCircuitBreaker = embeddingCircuitBreaker;
    }

    /**
     * 执行AI聊天服务调用，带监控和熔断器
     */
    protected String executeWithChatCircuitBreaker(String serviceName, Supplier<String> operation) {
        long startTime = System.currentTimeMillis();
        
        try {
            String result = chatCircuitBreaker.executeSupplier(operation);
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 发布成功事件
            eventPublisher.publishEvent(new AIServiceCallEvent(
                serviceName, "gpt-3.5-turbo", "success", responseTime));
            
            logger.debug("AI chat service call successful: {} in {}ms", serviceName, responseTime);
            return result;
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 发布错误事件
            eventPublisher.publishEvent(new AIServiceCallEvent(
                serviceName, "gpt-3.5-turbo", "error", responseTime, e.getClass().getSimpleName()));
            
            logger.error("AI chat service call failed: {} in {}ms", serviceName, responseTime, e);
            throw new AIServiceException("AI chat service call failed: " + serviceName, e);
        }
    }

    /**
     * 执行AI嵌入服务调用，带监控和熔断器
     */
    protected <T> T executeWithEmbeddingCircuitBreaker(String serviceName, Supplier<T> operation) {
        long startTime = System.currentTimeMillis();
        
        try {
            T result = embeddingCircuitBreaker.executeSupplier(operation);
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 发布成功事件
            eventPublisher.publishEvent(new AIServiceCallEvent(
                serviceName, "text-embedding-ada-002", "success", responseTime));
            
            logger.debug("AI embedding service call successful: {} in {}ms", serviceName, responseTime);
            return result;
            
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            
            // 发布错误事件
            eventPublisher.publishEvent(new AIServiceCallEvent(
                serviceName, "text-embedding-ada-002", "error", responseTime, e.getClass().getSimpleName()));
            
            logger.error("AI embedding service call failed: {} in {}ms", serviceName, responseTime, e);
            throw new AIServiceException("AI embedding service call failed: " + serviceName, e);
        }
    }

    /**
     * 获取服务名称，子类需要实现
     */
    protected abstract String getServiceName();
}