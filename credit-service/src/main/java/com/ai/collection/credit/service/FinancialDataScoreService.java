package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 财务数据评分服务
 * 权重: 20%
 * 评分维度:
 * - 财务报表健康度 (40%)
 * - 资产负债率 (30%)
 * - 现金流状况 (30%)
 */
@Service
public class FinancialDataScoreService {
    
    private static final Logger logger = LoggerFactory.getLogger(FinancialDataScoreService.class);
    
    // 评分权重
    private static final double FINANCIAL_HEALTH_WEIGHT = 0.40;
    private static final double DEBT_RATIO_WEIGHT = 0.30;
    private static final double CASH_FLOW_WEIGHT = 0.30;

    /**
     * 计算财务数据得分
     * 
     * @param customer 客户信息
     * @return 财务数据得分 (0-100)，如果没有财务数据则返回null
     */
    public Integer calculateScore(Customer customer) {
        logger.debug("计算客户财务数据得分, customerId: {}", customer.getId());
        
        try {
            // 检查是否有财务数据
            if (!hasFinancialData(customer)) {
                logger.debug("客户无财务数据, customerId: {}", customer.getId());
                return null; // 财务数据是可选的
            }
            
            // 1. 计算财务报表健康度得分
            int financialHealthScore = calculateFinancialHealthScore(customer);
            
            // 2. 计算资产负债率得分
            int debtRatioScore = calculateDebtRatioScore(customer);
            
            // 3. 计算现金流状况得分
            int cashFlowScore = calculateCashFlowScore(customer);
            
            // 加权计算总分
            double totalScore = financialHealthScore * FINANCIAL_HEALTH_WEIGHT +
                              debtRatioScore * DEBT_RATIO_WEIGHT +
                              cashFlowScore * CASH_FLOW_WEIGHT;
            
            int finalScore = (int) Math.round(totalScore);
            
            logger.debug("财务数据得分计算完成, customerId: {}, 财务健康: {}, 负债率: {}, 现金流: {}, 总分: {}", 
                        customer.getId(), financialHealthScore, debtRatioScore, cashFlowScore, finalScore);
            
            return Math.max(0, Math.min(100, finalScore));
            
        } catch (Exception e) {
            logger.error("计算财务数据得分失败, customerId: {}", customer.getId(), e);
            return null; // 计算失败时返回null，不影响总分计算
        }
    }

    /**
     * 检查客户是否有财务数据
     * TODO: 这里应该检查是否从财务系统获取到了客户的财务数据
     */
    private boolean hasFinancialData(Customer customer) {
        // 暂时基于客户类型判断是否有财务数据
        // 通常只有较大的客户才会提供详细财务数据
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
            case LONG_TERM_PARTNER:
                return true; // 战略客户和长期合作客户通常有财务数据
            case REGULAR_CUSTOMER:
                // 普通客户根据采购金额判断
                return customer.getAnnualPurchaseAmount() != null && 
                       customer.getAnnualPurchaseAmount().longValue() >= 1000000; // 100万以上
            case NEW_CUSTOMER:
            case RISK_WARNING_CUSTOMER:
            default:
                return false; // 新客户和风险客户通常没有财务数据
        }
    }

    /**
     * 计算财务报表健康度得分
     * 基于营收增长率、利润率、ROE等指标
     */
    private int calculateFinancialHealthScore(Customer customer) {
        // TODO: 这里应该从财务系统获取实际的财务报表数据
        // 暂时基于客户类型和规模给出评分
        
        int baseScore = 70;
        
        // 根据年采购金额推测客户财务状况
        if (customer.getAnnualPurchaseAmount() != null) {
            long annualAmount = customer.getAnnualPurchaseAmount().longValue();
            
            if (annualAmount >= 10000000) { // 1000万以上，财务状况通常较好
                baseScore += 20;
            } else if (annualAmount >= 5000000) { // 500-1000万
                baseScore += 15;
            } else if (annualAmount >= 1000000) { // 100-500万
                baseScore += 10;
            }
        }
        
        // 根据客户类型调整
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 15);
            case LONG_TERM_PARTNER:
                return Math.min(85, baseScore + 10);
            case REGULAR_CUSTOMER:
                return Math.min(80, baseScore);
            default:
                return baseScore;
        }
    }

    /**
     * 计算资产负债率得分
     * 资产负债率越低，得分越高
     */
    private int calculateDebtRatioScore(Customer customer) {
        // TODO: 这里应该从财务系统获取实际的资产负债率数据
        // 暂时基于客户类型给出模拟评分
        
        int baseScore = 75;
        
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                // 战略客户通常资产负债率较低
                return Math.min(90, baseScore + 15);
            case LONG_TERM_PARTNER:
                // 长期合作客户资产负债率中等
                return Math.min(85, baseScore + 10);
            case REGULAR_CUSTOMER:
                // 普通客户资产负债率正常
                return Math.min(80, baseScore + 5);
            default:
                return baseScore;
        }
    }

    /**
     * 计算现金流状况得分
     * 现金流越好，得分越高
     */
    private int calculateCashFlowScore(Customer customer) {
        // TODO: 这里应该从财务系统获取实际的现金流数据
        // 暂时基于客户的付款表现推测现金流状况
        
        int baseScore = 70;
        
        // 根据年采购金额推测现金流状况
        if (customer.getAnnualPurchaseAmount() != null) {
            long annualAmount = customer.getAnnualPurchaseAmount().longValue();
            
            // 采购金额大的客户通常现金流较好
            if (annualAmount >= 10000000) {
                baseScore += 25;
            } else if (annualAmount >= 5000000) {
                baseScore += 20;
            } else if (annualAmount >= 1000000) {
                baseScore += 15;
            }
        }
        
        // 根据客户类型调整
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 10);
            case LONG_TERM_PARTNER:
                return Math.min(90, baseScore + 5);
            case REGULAR_CUSTOMER:
                return Math.min(85, baseScore);
            default:
                return baseScore;
        }
    }
}