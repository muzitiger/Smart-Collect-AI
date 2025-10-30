package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.service.AiServices;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * AI情绪分析服务
 */
@Service
public class AISentimentAnalysisService extends BaseAIService {

    private final CustomerSentimentAnalyzer sentimentAnalyzer;

    public AISentimentAnalysisService(ChatLanguageModel chatLanguageModel,
                                    EmbeddingModel embeddingModel,
                                    ApplicationEventPublisher eventPublisher,
                                    CircuitBreaker chatCircuitBreaker,
                                    CircuitBreaker embeddingCircuitBreaker) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
        
        this.sentimentAnalyzer = AiServices.builder(CustomerSentimentAnalyzer.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    /**
     * 分析客户情绪
     */
    public String analyzeSentiment(String callTranscript) {
        return executeWithChatCircuitBreaker("sentiment-analysis", () -> 
            sentimentAnalyzer.analyzeSentiment(callTranscript)
        );
    }

    /**
     * 分析客户配合度
     */
    public String analyzeCooperation(String callTranscript) {
        return executeWithChatCircuitBreaker("cooperation-analysis", () -> 
            sentimentAnalyzer.analyzeCooperation(callTranscript)
        );
    }

    /**
     * 提取关键信息
     */
    public String extractKeyInformation(String callTranscript) {
        return executeWithChatCircuitBreaker("key-information-extraction", () -> 
            sentimentAnalyzer.extractKeyInformation(callTranscript)
        );
    }

    /**
     * 生成通话总结
     */
    public String generateCallSummary(String callTranscript) {
        return executeWithChatCircuitBreaker("call-summary-generation", () -> 
            sentimentAnalyzer.generateCallSummary(callTranscript)
        );
    }

    @Override
    protected String getServiceName() {
        return "ai-sentiment-analysis-service";
    }

    /**
     * 客户情绪分析器接口
     */
    interface CustomerSentimentAnalyzer {
        
        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的客户情绪分析助手。请分析客户通话录音的情绪状态。
            
            请从以下情绪标签中选择最符合的一个：
            - 愤怒：客户表现出明显的不满、愤怒情绪
            - 犹豫：客户表现出犹豫不决、不确定的态度
            - 配合：客户表现出配合、理解的态度
            - 拒绝：客户明确拒绝还款或沟通
            - 焦虑：客户表现出担心、焦虑的情绪
            - 平静：客户情绪平稳，理性沟通
            
            只返回情绪标签，不需要额外解释。
            """)
        String analyzeSentiment(@dev.langchain4j.service.UserMessage String callTranscript);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的客户配合度分析助手。请分析客户的配合程度。
            
            请从以下配合度标签中选择最符合的一个：
            - 高度配合：客户积极配合，主动提供信息和解决方案
            - 一般配合：客户基本配合，但有一定保留
            - 消极配合：客户被动配合，态度不积极
            - 不配合：客户拒绝配合或提供虚假信息
            
            只返回配合度标签，不需要额外解释。
            """)
        String analyzeCooperation(@dev.langchain4j.service.UserMessage String callTranscript);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的信息提取助手。请从客户通话中提取关键信息。
            
            请提取以下类型的信息：
            1. 还款意愿和计划
            2. 财务困难原因
            3. 联系方式更新
            4. 特殊情况说明
            5. 承诺的具体时间
            
            请以简洁的要点形式返回，每个要点不超过50字。
            """)
        String extractKeyInformation(@dev.langchain4j.service.UserMessage String callTranscript);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的通话总结助手。请为催收通话生成简洁的总结报告。
            
            总结应包含：
            1. 客户态度和情绪
            2. 主要沟通内容
            3. 客户回应和承诺
            4. 下一步建议行动
            5. 风险评估
            
            总结长度控制在200字以内，要点明确。
            """)
        String generateCallSummary(@dev.langchain4j.service.UserMessage String callTranscript);
    }
}