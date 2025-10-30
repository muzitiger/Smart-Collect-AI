package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.service.AiServices;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * AI分期方案推荐服务
 */
@Service
public class AIInstallmentRecommendationService extends BaseAIService {

    private final InstallmentRecommender installmentRecommender;

    public AIInstallmentRecommendationService(ChatLanguageModel chatLanguageModel,
                                            EmbeddingModel embeddingModel,
                                            ApplicationEventPublisher eventPublisher,
                                            CircuitBreaker chatCircuitBreaker,
                                            CircuitBreaker embeddingCircuitBreaker) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
        
        this.installmentRecommender = AiServices.builder(InstallmentRecommender.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    /**
     * 推荐分期方案
     */
    public String recommendInstallmentPlan(String creditLevel, BigDecimal overdueAmount, String paymentHistory, String customerType) {
        return executeWithChatCircuitBreaker("installment-recommendation", () -> {
            String customerProfile = String.format(
                "客户信用等级: %s, 逾期金额: %s元, 历史还款记录: %s, 客户类型: %s",
                creditLevel, overdueAmount, paymentHistory, customerType
            );
            return installmentRecommender.recommendPlan(customerProfile);
        });
    }

    /**
     * 推荐紧急分期方案
     */
    public String recommendUrgentPlan(BigDecimal overdueAmount, int overdueDays, String financialSituation) {
        return executeWithChatCircuitBreaker("urgent-installment-plan", () -> {
            String urgentInfo = String.format(
                "逾期金额: %s元, 逾期天数: %d天, 财务状况: %s",
                overdueAmount, overdueDays, financialSituation
            );
            return installmentRecommender.recommendUrgentPlan(urgentInfo);
        });
    }

    /**
     * 推荐个性化方案
     */
    public String recommendPersonalizedPlan(String customerProfile, String preferredTerms, String constraints) {
        return executeWithChatCircuitBreaker("personalized-installment-plan", () -> {
            String planInfo = String.format(
                "客户档案: %s, 偏好条件: %s, 约束条件: %s",
                customerProfile, preferredTerms, constraints
            );
            return installmentRecommender.recommendPersonalizedPlan(planInfo);
        });
    }

    @Override
    protected String getServiceName() {
        return "ai-installment-recommendation-service";
    }

    /**
     * 分期方案推荐器接口
     */
    interface InstallmentRecommender {
        
        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的分期还款方案推荐助手。请基于客户画像推荐合适的分期还款方案。
            
            推荐原则：
            1. A级客户：可提供最优惠的分期条件，最长12个月
            2. B级客户：提供标准分期条件，最长9个月
            3. C级客户：提供基础分期条件，最长6个月
            4. D级客户：提供严格分期条件，最长3个月
            5. E级客户：建议一次性还款或最多2期
            
            方案应包含：
            1. 分期期数建议
            2. 首付比例
            3. 月还款金额
            4. 总利息成本
            5. 风险控制措施
            
            请提供3个不同的方案选择。
            """)
        String recommendPlan(@dev.langchain4j.service.UserMessage String customerProfile);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的紧急分期方案推荐助手。请为紧急情况下的客户推荐快速解决方案。
            
            紧急方案特点：
            1. 快速审批，当日生效
            2. 灵活的首付要求
            3. 合理的分期期数
            4. 明确的还款计划
            5. 风险控制措施
            
            请根据客户的紧急程度和财务状况，推荐2-3个可行的紧急分期方案。
            """)
        String recommendUrgentPlan(@dev.langchain4j.service.UserMessage String urgentInfo);

        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的个性化分期方案推荐助手。请根据客户的具体需求和约束条件推荐定制化方案。
            
            个性化考虑因素：
            1. 客户的现金流状况
            2. 行业特点和季节性
            3. 客户的偏好和要求
            4. 风险承受能力
            5. 长期合作价值
            
            请提供详细的个性化分期方案，包括方案的优势和风险分析。
            """)
        String recommendPersonalizedPlan(@dev.langchain4j.service.UserMessage String planInfo);
    }
}