package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 外部舆情数据评分服务
 * 权重: 25%
 * 评分维度:
 * - 企查查风险评级 (50%)
 * - 行业信誉度 (30%)
 * - 负面舆情监控 (20%)
 */
@Service
public class ExternalReputationScoreService {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalReputationScoreService.class);
    
    // 评分权重
    private static final double CREDIT_CHECK_WEIGHT = 0.50;
    private static final double INDUSTRY_REPUTATION_WEIGHT = 0.30;
    private static final double NEGATIVE_NEWS_WEIGHT = 0.20;

    /**
     * 计算外部舆情数据得分
     * 
     * @param customer 客户信息
     * @return 外部舆情得分 (0-100)
     */
    public Integer calculateScore(Customer customer) {
        logger.debug("计算客户外部舆情得分, customerId: {}", customer.getId());
        
        try {
            // 1. 计算企查查风险评级得分
            int creditCheckScore = calculateCreditCheckScore(customer);
            
            // 2. 计算行业信誉度得分
            int industryReputationScore = calculateIndustryReputationScore(customer);
            
            // 3. 计算负面舆情得分
            int negativeNewsScore = calculateNegativeNewsScore(customer);
            
            // 加权计算总分
            double totalScore = creditCheckScore * CREDIT_CHECK_WEIGHT +
                              industryReputationScore * INDUSTRY_REPUTATION_WEIGHT +
                              negativeNewsScore * NEGATIVE_NEWS_WEIGHT;
            
            int finalScore = (int) Math.round(totalScore);
            
            logger.debug("外部舆情得分计算完成, customerId: {}, 征信: {}, 行业信誉: {}, 负面舆情: {}, 总分: {}", 
                        customer.getId(), creditCheckScore, industryReputationScore, negativeNewsScore, finalScore);
            
            return Math.max(0, Math.min(100, finalScore));
            
        } catch (Exception e) {
            logger.error("计算外部舆情得分失败, customerId: {}", customer.getId(), e);
            return 70; // 默认较好分数
        }
    }

    /**
     * 计算企查查风险评级得分
     * 基于企查查API返回的风险等级、经营状态等
     */
    private int calculateCreditCheckScore(Customer customer) {
        // TODO: 这里应该调用企查查API获取实际的风险评级数据
        // 暂时基于客户类型给出模拟评分
        
        int baseScore = 70;
        
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                // 战略客户通常风险较低
                return Math.min(95, baseScore + 25);
            case LONG_TERM_PARTNER:
                // 长期合作客户风险中等偏低
                return Math.min(85, baseScore + 15);
            case REGULAR_CUSTOMER:
                // 普通客户风险中等
                return Math.min(75, baseScore + 5);
            case NEW_CUSTOMER:
                // 新客户风险未知，给中等偏下分数
                return Math.min(65, baseScore - 5);
            case RISK_WARNING_CUSTOMER:
                // 风险预警客户风险较高
                return Math.max(20, baseScore - 40);
            default:
                return baseScore;
        }
    }

    /**
     * 计算行业信誉度得分
     * 基于客户所在行业的整体信誉度、市场地位等
     */
    private int calculateIndustryReputationScore(Customer customer) {
        // TODO: 这里应该基于客户所在行业进行评分
        // 暂时基于客户规模（年采购金额）进行评估
        
        int baseScore = 75;
        
        if (customer.getAnnualPurchaseAmount() != null) {
            // 年采购金额越大，通常行业地位越高
            if (customer.getAnnualPurchaseAmount().longValue() >= 10000000) { // 1000万以上
                baseScore += 20;
            } else if (customer.getAnnualPurchaseAmount().longValue() >= 5000000) { // 500-1000万
                baseScore += 15;
            } else if (customer.getAnnualPurchaseAmount().longValue() >= 1000000) { // 100-500万
                baseScore += 10;
            } else if (customer.getAnnualPurchaseAmount().longValue() >= 500000) { // 50-100万
                baseScore += 5;
            }
        }
        
        // 根据客户类型调整
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 10);
            case LONG_TERM_PARTNER:
                return Math.min(85, baseScore + 5);
            case REGULAR_CUSTOMER:
                return Math.min(80, baseScore);
            case NEW_CUSTOMER:
                return Math.min(70, baseScore - 5);
            case RISK_WARNING_CUSTOMER:
                return Math.max(30, baseScore - 30);
            default:
                return baseScore;
        }
    }

    /**
     * 计算负面舆情得分
     * 基于网络负面新闻、法律纠纷、经营异常等信息
     */
    private int calculateNegativeNewsScore(Customer customer) {
        // TODO: 这里应该通过舆情监控API获取负面新闻数据
        // 暂时基于客户类型给出评分
        
        int baseScore = 85; // 假设大部分客户没有严重负面舆情
        
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                // 战略客户通常负面舆情较少
                return Math.min(95, baseScore + 10);
            case LONG_TERM_PARTNER:
                // 长期合作客户负面舆情较少
                return Math.min(90, baseScore + 5);
            case REGULAR_CUSTOMER:
                // 普通客户负面舆情正常
                return Math.min(85, baseScore);
            case NEW_CUSTOMER:
                // 新客户负面舆情未知
                return Math.min(75, baseScore - 10);
            case RISK_WARNING_CUSTOMER:
                // 风险预警客户可能有负面舆情
                return Math.max(20, baseScore - 50);
            default:
                return baseScore;
        }
    }
}