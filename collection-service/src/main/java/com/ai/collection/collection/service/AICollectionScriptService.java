package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import com.ai.collection.common.event.AIServiceCallEvent;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.service.AiServices;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * AI催收话术生成服务
 */
@Service
public class AICollectionScriptService extends BaseAIService {

    private final CollectionScriptGenerator scriptGenerator;

    public AICollectionScriptService(ChatLanguageModel chatLanguageModel,
                                   EmbeddingModel embeddingModel,
                                   ApplicationEventPublisher eventPublisher,
                                   CircuitBreaker chatCircuitBreaker,
                                   CircuitBreaker embeddingCircuitBreaker) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
        
        // 创建AI服务实例
        this.scriptGenerator = AiServices.builder(CollectionScriptGenerator.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    /**
     * 生成催收话术
     */
    public String generateCollectionScript(String customerName, BigDecimal overdueAmount, int overdueDays, String creditLevel) {
        return executeWithChatCircuitBreaker("collection-script-generation", () -> {
            String customerInfo = String.format(
                "客户名称: %s, 逾期金额: %s元, 逾期天数: %d天, 信用等级: %s",
                customerName, overdueAmount, overdueDays, creditLevel
            );
            return scriptGenerator.generateScript(customerInfo);
        });
    }

    /**
     * 生成首次催收话术
     */
    public String generateFirstTimeScript(String customerName, BigDecimal overdueAmount, int overdueDays) {
        return executeWithChatCircuitBreaker("first-time-collection-script", () -> {
            String customerInfo = String.format(
                "客户名称: %s, 逾期金额: %s元, 逾期天数: %d天, 催收类型: 首次催收",
                customerName, overdueAmount, overdueDays
            );
            return scriptGenerator.generateFirstTimeScript(customerInfo);
        });
    }

    /**
     * 生成多次催收话术
     */
    public String generateFollowUpScript(String customerName, BigDecimal overdueAmount, int overdueDays, int attemptCount) {
        return executeWithChatCircuitBreaker("follow-up-collection-script", () -> {
            String customerInfo = String.format(
                "客户名称: %s, 逾期金额: %s元, 逾期天数: %d天, 催收次数: %d次",
                customerName, overdueAmount, overdueDays, attemptCount
            );
            return scriptGenerator.generateFollowUpScript(customerInfo);
        });
    }

    /**
     * 生成法务升级话术
     */
    public String generateLegalEscalationScript(String customerName, BigDecimal overdueAmount, int overdueDays) {
        return executeWithChatCircuitBreaker("legal-escalation-script", () -> {
            String customerInfo = String.format(
                "客户名称: %s, 逾期金额: %s元, 逾期天数: %d天, 催收类型: 法务升级",
                customerName, overdueAmount, overdueDays
            );
            return scriptGenerator.generateLegalEscalationScript(customerInfo);
        });
    }

    @Override
    protected String getServiceName() {
        return "ai-collection-script-service";
    }

    /**
     * AI催收话术生成器接口
     */
    interface CollectionScriptGenerator {
        
        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的催收话术生成助手。请根据客户信息生成礼貌但有效的催收话术。
            
            要求：
            1. 语气要礼貌、专业，避免威胁或骚扰性语言
            2. 根据逾期天数调整催收强度
            3. 提供具体的解决方案
            4. 符合法律法规要求
            5. 话术长度控制在200字以内
            
            请生成适合的催收话术。
            """)
        String generateScript(@dev.langchain4j.service.UserMessage String customerInfo);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的催收话术生成助手。请为首次催收生成礼貌的提醒话术。
            
            要求：
            1. 语气要友善、提醒性质
            2. 强调合作关系的重要性
            3. 提供便民的还款方式
            4. 询问是否有特殊困难
            5. 话术长度控制在150字以内
            
            请生成首次催收话术。
            """)
        String generateFirstTimeScript(@dev.langchain4j.service.UserMessage String customerInfo);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的催收话术生成助手。请为多次催收生成更加正式的话术。
            
            要求：
            1. 语气要正式、严肃但不威胁
            2. 强调逾期的严重性
            3. 提及可能的后果（如信用记录影响）
            4. 提供分期还款等解决方案
            5. 话术长度控制在250字以内
            
            请生成多次催收话术。
            """)
        String generateFollowUpScript(@dev.langchain4j.service.UserMessage String customerInfo);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的催收话术生成助手。请为法务升级阶段生成正式的催收话术。
            
            要求：
            1. 语气要正式、严肃
            2. 明确告知法务程序即将启动
            3. 强调最后解决机会
            4. 提供明确的还款期限
            5. 符合法律程序要求
            6. 话术长度控制在300字以内
            
            请生成法务升级催收话术。
            """)
        String generateLegalEscalationScript(@dev.langchain4j.service.UserMessage String customerInfo);
    }
}