package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 内部交易数据评分服务
 * 权重: 55%
 * 评分维度:
 * - 历史付款记录 (40%)
 * - 交易频率和金额 (30%)
 * - 逾期情况 (30%)
 */
@Service
public class InternalTransactionScoreService {
    
    private static final Logger logger = LoggerFactory.getLogger(InternalTransactionScoreService.class);
    
    // 评分权重
    private static final double PAYMENT_HISTORY_WEIGHT = 0.40;
    private static final double TRANSACTION_VOLUME_WEIGHT = 0.30;
    private static final double OVERDUE_WEIGHT = 0.30;

    /**
     * 计算内部交易数据得分
     * 
     * @param customer 客户信息
     * @return 内部交易得分 (0-100)
     */
    public Integer calculateScore(Customer customer) {
        logger.debug("计算客户内部交易得分, customerId: {}", customer.getId());
        
        try {
            // 1. 计算历史付款记录得分
            int paymentHistoryScore = calculatePaymentHistoryScore(customer);
            
            // 2. 计算交易频率和金额得分
            int transactionVolumeScore = calculateTransactionVolumeScore(customer);
            
            // 3. 计算逾期情况得分
            int overdueScore = calculateOverdueScore(customer);
            
            // 加权计算总分
            double totalScore = paymentHistoryScore * PAYMENT_HISTORY_WEIGHT +
                              transactionVolumeScore * TRANSACTION_VOLUME_WEIGHT +
                              overdueScore * OVERDUE_WEIGHT;
            
            int finalScore = (int) Math.round(totalScore);
            
            logger.debug("内部交易得分计算完成, customerId: {}, 付款历史: {}, 交易量: {}, 逾期: {}, 总分: {}", 
                        customer.getId(), paymentHistoryScore, transactionVolumeScore, overdueScore, finalScore);
            
            return Math.max(0, Math.min(100, finalScore));
            
        } catch (Exception e) {
            logger.error("计算内部交易得分失败, customerId: {}", customer.getId(), e);
            return 50; // 默认中等分数
        }
    }

    /**
     * 计算历史付款记录得分
     * 基于客户的付款准时率、付款完整性等
     */
    private int calculatePaymentHistoryScore(Customer customer) {
        // 基础分数
        int baseScore = 60;
        
        // 根据合作时间调整 - 合作时间越长，基础分越高
        if (customer.getCooperationStartDate() != null) {
            long cooperationMonths = ChronoUnit.MONTHS.between(
                customer.getCooperationStartDate(), LocalDate.now());
            
            if (cooperationMonths >= 36) { // 3年以上
                baseScore += 20;
            } else if (cooperationMonths >= 24) { // 2-3年
                baseScore += 15;
            } else if (cooperationMonths >= 12) { // 1-2年
                baseScore += 10;
            } else if (cooperationMonths >= 6) { // 6个月-1年
                baseScore += 5;
            }
        }
        
        // TODO: 这里应该从交易系统获取实际的付款历史数据
        // 暂时基于客户类型给出评分
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 25);
            case LONG_TERM_PARTNER:
                return Math.min(85, baseScore + 15);
            case REGULAR_CUSTOMER:
                return Math.min(75, baseScore + 5);
            case NEW_CUSTOMER:
                return Math.min(65, baseScore);
            case RISK_WARNING_CUSTOMER:
                return Math.max(20, baseScore - 30);
            default:
                return baseScore;
        }
    }

    /**
     * 计算交易频率和金额得分
     * 基于年采购金额、交易频率等
     */
    private int calculateTransactionVolumeScore(Customer customer) {
        int baseScore = 50;
        
        // 根据年采购金额评分
        if (customer.getAnnualPurchaseAmount() != null) {
            BigDecimal annualAmount = customer.getAnnualPurchaseAmount();
            
            if (annualAmount.compareTo(new BigDecimal("10000000")) >= 0) { // 1000万以上
                baseScore += 40;
            } else if (annualAmount.compareTo(new BigDecimal("5000000")) >= 0) { // 500-1000万
                baseScore += 30;
            } else if (annualAmount.compareTo(new BigDecimal("1000000")) >= 0) { // 100-500万
                baseScore += 20;
            } else if (annualAmount.compareTo(new BigDecimal("500000")) >= 0) { // 50-100万
                baseScore += 10;
            } else if (annualAmount.compareTo(new BigDecimal("100000")) >= 0) { // 10-50万
                baseScore += 5;
            }
        }
        
        // TODO: 这里应该从ERP系统获取实际的交易频率数据
        // 暂时基于客户类型调整
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 10);
            case LONG_TERM_PARTNER:
                return Math.min(85, baseScore + 5);
            case REGULAR_CUSTOMER:
                return Math.min(75, baseScore);
            case NEW_CUSTOMER:
                return Math.min(60, baseScore - 10);
            case RISK_WARNING_CUSTOMER:
                return Math.max(20, baseScore - 20);
            default:
                return baseScore;
        }
    }

    /**
     * 计算逾期情况得分
     * 基于历史逾期次数、逾期金额、逾期天数等
     */
    private int calculateOverdueScore(Customer customer) {
        int baseScore = 80; // 假设大部分客户付款正常
        
        // TODO: 这里应该从催收系统获取实际的逾期数据
        // 暂时基于客户类型给出评分
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return Math.min(95, baseScore + 15);
            case LONG_TERM_PARTNER:
                return Math.min(90, baseScore + 10);
            case REGULAR_CUSTOMER:
                return Math.min(80, baseScore);
            case NEW_CUSTOMER:
                return Math.min(70, baseScore - 10);
            case RISK_WARNING_CUSTOMER:
                return Math.max(10, baseScore - 50);
            default:
                return baseScore;
        }
    }
}