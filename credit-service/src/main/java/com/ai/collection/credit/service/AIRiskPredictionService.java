package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.service.BaseAIService;
import com.ai.collection.credit.dto.RiskLevel;
import com.ai.collection.credit.dto.RiskPredictionResult;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI风险预警服务
 * 基于向量数据库和相似度匹配实现客户风险预测
 */
@Service
public class AIRiskPredictionService extends BaseAIService {
    
    private static final Logger logger = LoggerFactory.getLogger(AIRiskPredictionService.class);
    
    @Autowired
    private EmbeddingModel embeddingModel;
    
    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;
    
    @Autowired
    private CustomerVectorService customerVectorService;
    
    @Autowired
    private RiskModelTrainingService riskModelTrainingService;

    protected AIRiskPredictionService(ChatLanguageModel chatLanguageModel, EmbeddingModel embeddingModel, ApplicationEventPublisher eventPublisher, CircuitBreaker chatCircuitBreaker, CircuitBreaker embeddingCircuitBreaker) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
    }

    /**
     * 预测客户风险等级
     */
    public RiskPredictionResult predictCustomerRisk(Customer customer) {
        try {
            logger.info("开始预测客户风险: customerId={}", customer.getId());
            
            // 1. 获取客户特征向量
            String customerProfile = customerVectorService.buildCustomerProfile(customer);
            Embedding customerEmbedding = embeddingModel.embed(customerProfile).content();
            
            // 2. 查找相似客户
            List<EmbeddingMatch<TextSegment>> similarCustomers = 
                embeddingStore.findRelevant(customerEmbedding, 10, 0.7);
            
            // 3. 基于相似客户历史数据预测风险
            RiskPredictionResult prediction = calculateRiskScore(customer, similarCustomers);
            
            // 4. 记录预测结果
            logPredictionResult(customer, prediction);
            
            return prediction;
            
        } catch (Exception e) {
            logger.error("客户风险预测失败: customerId={}", customer.getId(), e);
            return createDefaultRiskPrediction(customer);
        }
    }
    
    /**
     * 批量预测多个客户的风险
     */
    public List<RiskPredictionResult> batchPredictRisk(List<Customer> customers) {
        return customers.stream()
            .map(this::predictCustomerRisk)
            .collect(Collectors.toList());
    }
    
    /**
     * 基于相似客户计算风险分数
     */
    private RiskPredictionResult calculateRiskScore(Customer customer, 
                                                  List<EmbeddingMatch<TextSegment>> similarCustomers) {
        
        if (similarCustomers.isEmpty()) {
            return createDefaultRiskPrediction(customer);
        }
        
        // 计算加权风险分数
        double totalWeight = 0.0;
        double weightedRiskScore = 0.0;
        
        for (EmbeddingMatch<TextSegment> match : similarCustomers) {
            double similarity = match.score();
            String similarCustomerId = match.embedded().metadata().get("customerId");
            
            // 获取相似客户的历史风险数据
            double historicalRisk = getHistoricalRiskScore(Long.parseLong(similarCustomerId));
            
            weightedRiskScore += similarity * historicalRisk;
            totalWeight += similarity;
        }
        
        double finalRiskScore = totalWeight > 0 ? weightedRiskScore / totalWeight : 0.5;
        
        return RiskPredictionResult.builder()
            .customerId(customer.getId())
            .customerName(customer.getCustomerName())
            .riskScore(finalRiskScore)
            .riskLevel(determineRiskLevel(finalRiskScore))
            .confidence(calculateConfidence(similarCustomers))
            .similarCustomerCount(similarCustomers.size())
            .predictionTime(LocalDateTime.now())
            .riskFactors(identifyRiskFactors(customer, similarCustomers))
            .recommendations(generateRecommendations(finalRiskScore))
            .build();
    }
    
    /**
     * 获取客户历史风险分数
     */
    private double getHistoricalRiskScore(Long customerId) {
        // 基于历史逾期记录、信用分变化等计算历史风险
        // 这里简化处理，实际应该查询历史数据
        return 0.3; // 默认中等风险
    }
    
    /**
     * 确定风险等级
     */
    private RiskLevel determineRiskLevel(double riskScore) {
        if (riskScore >= 0.8) return RiskLevel.HIGH;
        if (riskScore >= 0.6) return RiskLevel.MEDIUM_HIGH;
        if (riskScore >= 0.4) return RiskLevel.MEDIUM;
        if (riskScore >= 0.2) return RiskLevel.MEDIUM_LOW;
        return RiskLevel.LOW;
    }
    
    /**
     * 计算预测置信度
     */
    private double calculateConfidence(List<EmbeddingMatch<TextSegment>> similarCustomers) {
        if (similarCustomers.isEmpty()) return 0.0;
        
        double avgSimilarity = similarCustomers.stream()
            .mapToDouble(EmbeddingMatch::score)
            .average()
            .orElse(0.0);
            
        return Math.min(avgSimilarity * similarCustomers.size() / 10.0, 1.0);
    }
    
    /**
     * 识别风险因子
     */
    private List<String> identifyRiskFactors(Customer customer, 
                                           List<EmbeddingMatch<TextSegment>> similarCustomers) {
        List<String> riskFactors = List.of();
        
        // 基于客户特征和相似客户分析识别风险因子
        if (customer.getCreditScore() != null && customer.getCreditScore() < 50) {
            riskFactors.add("信用分过低");
        }
        
        if (customer.getAnnualPurchaseAmount() != null && 
            customer.getAnnualPurchaseAmount().compareTo(BigDecimal.valueOf(100000)) < 0) {
            riskFactors.add("年采购金额较小");
        }
        
        return riskFactors;
    }
    
    /**
     * 生成风险管理建议
     */
    private List<String> generateRecommendations(double riskScore) {
        List<String> recommendations = List.of();
        
        if (riskScore >= 0.8) {
            recommendations.add("建议立即暂停授信");
            recommendations.add("要求提供额外担保");
            recommendations.add("加强催收监控");
        } else if (riskScore >= 0.6) {
            recommendations.add("降低信用额度");
            recommendations.add("缩短付款周期");
            recommendations.add("增加跟进频率");
        } else if (riskScore >= 0.4) {
            recommendations.add("保持现有授信政策");
            recommendations.add("定期监控信用状况");
        }
        
        return recommendations;
    }
    
    /**
     * 创建默认风险预测结果
     */
    private RiskPredictionResult createDefaultRiskPrediction(Customer customer) {
        return RiskPredictionResult.builder()
            .customerId(customer.getId())
            .customerName(customer.getCustomerName())
            .riskScore(0.5)
            .riskLevel(RiskLevel.MEDIUM)
            .confidence(0.0)
            .similarCustomerCount(0)
            .predictionTime(LocalDateTime.now())
            .riskFactors(List.of("数据不足"))
            .recommendations(List.of("需要更多历史数据进行准确预测"))
            .build();
    }
    
    /**
     * 记录预测结果日志
     */
    private void logPredictionResult(Customer customer, RiskPredictionResult result) {
        logger.info("客户风险预测完成: customerId={}, riskScore={}, riskLevel={}, confidence={}", 
            customer.getId(), result.getRiskScore(), result.getRiskLevel(), result.getConfidence());
    }

    @Override
    protected String getServiceName() {
        return "";
    }
}