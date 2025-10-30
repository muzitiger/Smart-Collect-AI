package com.ai.collection.credit.service;

import com.ai.collection.common.entity.*;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.credit.dto.CreditCalculationRequest;
import com.ai.collection.credit.dto.CreditCalculationResult;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 信用分计算服务
 * 实现多维度信用分计算算法（内部交易55%、外部舆情25%、财务数据20%）
 */
@Service
@Transactional
public class CreditScoreCalculationService {
    
    private static final Logger logger = LoggerFactory.getLogger(CreditScoreCalculationService.class);
    
    // 权重配置
    private static final double INTERNAL_TRANSACTION_WEIGHT = 0.55; // 55%
    private static final double EXTERNAL_REPUTATION_WEIGHT = 0.25;  // 25%
    private static final double FINANCIAL_DATA_WEIGHT = 0.20;       // 20%
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private CreditScoreRepository creditScoreRepository;
    
    @Autowired
    private CreditHistoryRepository creditHistoryRepository;
    
    @Autowired
    private InternalTransactionScoreService internalTransactionScoreService;
    
    @Autowired
    private ExternalReputationScoreService externalReputationScoreService;
    
    @Autowired
    private FinancialDataScoreService financialDataScoreService;

    /**
     * 计算客户信用分
     * 
     * @param customerId 客户ID
     * @param calculatedBy 计算人员
     * @return 信用分计算结果
     */
    public CreditCalculationResult calculateCreditScore(Long customerId, String calculatedBy) {
        logger.info("开始计算客户信用分, customerId: {}, calculatedBy: {}", customerId, calculatedBy);
        
        // 获取客户信息
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("客户不存在: " + customerId));
        
        // 计算各维度得分
        Integer internalScore = internalTransactionScoreService.calculateScore(customer);
        Integer externalScore = externalReputationScoreService.calculateScore(customer);
        Integer financialScore = financialDataScoreService.calculateScore(customer);
        
        // 创建计算详情
        CreditScoreCalculation calculation = new CreditScoreCalculation(
            internalScore, externalScore, financialScore,
            buildCalculationDetails(internalScore, externalScore, financialScore)
        );
        
        Integer totalScore = calculation.getTotalScore();
        CreditLevel newCreditLevel = CreditLevel.fromScore(totalScore);
        
        // 获取当前信用分
        Optional<CreditScore> currentCreditScore = creditScoreRepository.findCurrentByCustomerId(customerId);
        
        // 保存新的信用分记录
        CreditScore newCreditScoreEntity = new CreditScore(customer, totalScore, calculation, calculatedBy);
        
        // 如果存在当前信用分，标记为非当前
        if (currentCreditScore.isPresent()) {
            CreditScore oldScore = currentCreditScore.get();
            oldScore.markAsNotCurrent();
            creditScoreRepository.save(oldScore);
            
            // 记录信用历史
            recordCreditHistory(customer, oldScore, newCreditScoreEntity, calculatedBy, calculation);
        } else {
            // 首次计算，记录初始化历史
            recordInitialCreditHistory(customer, newCreditScoreEntity, calculatedBy, calculation);
        }
        
        // 保存新信用分
        creditScoreRepository.save(newCreditScoreEntity);
        
        // 更新客户信用等级和付款条件
        updateCustomerCreditInfo(customer, newCreditLevel);
        
        logger.info("信用分计算完成, customerId: {}, 新信用分: {}, 新等级: {}", 
                   customerId, totalScore, newCreditLevel);
        
        return new CreditCalculationResult(
            customer.getId(),
            totalScore,
            newCreditLevel,
            calculation,
            LocalDateTime.now()
        );
    }

    /**
     * 手动调整信用分
     */
    public CreditCalculationResult manualAdjustCreditScore(Long customerId, Integer newScore, 
                                                         String reason, String adjustedBy) {
        logger.info("手动调整客户信用分, customerId: {}, newScore: {}, reason: {}", 
                   customerId, newScore, reason);
        
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("客户不存在: " + customerId));
        
        // 验证信用分范围
        if (newScore < 0 || newScore > 100) {
            throw new IllegalArgumentException("信用分必须在0-100之间");
        }
        
        CreditLevel newCreditLevel = CreditLevel.fromScore(newScore);
        
        // 获取当前信用分
        Optional<CreditScore> currentCreditScore = creditScoreRepository.findCurrentByCustomerId(customerId);
        
        // 创建手动调整的计算详情
        CreditScoreCalculation calculation = new CreditScoreCalculation();
        calculation.setCalculationDetails("手动调整: " + reason);
        
        // 创建新的信用分记录
        CreditScore newCreditScoreEntity = new CreditScore(customer, newScore, calculation, adjustedBy);
        newCreditScoreEntity.setRemarks("手动调整: " + reason);
        
        // 标记旧记录为非当前
        if (currentCreditScore.isPresent()) {
            CreditScore oldScore = currentCreditScore.get();
            oldScore.markAsNotCurrent();
            creditScoreRepository.save(oldScore);
            
            // 记录手动调整历史
            recordManualAdjustmentHistory(customer, oldScore, newCreditScoreEntity, reason, adjustedBy);
        }
        
        // 保存新信用分
        creditScoreRepository.save(newCreditScoreEntity);
        
        // 更新客户信用等级
        updateCustomerCreditInfo(customer, newCreditLevel);
        
        logger.info("手动调整信用分完成, customerId: {}, 新信用分: {}, 新等级: {}", 
                   customerId, newScore, newCreditLevel);
        
        return new CreditCalculationResult(
            customer.getId(),
            newScore,
            newCreditLevel,
            calculation,
            LocalDateTime.now()
        );
    }

    /**
     * 构建计算详情描述
     */
    private String buildCalculationDetails(Integer internalScore, Integer externalScore, Integer financialScore) {
        StringBuilder details = new StringBuilder();
        details.append("信用分计算详情: ");
        
        if (internalScore != null) {
            details.append(String.format("内部交易得分: %d (权重: %.0f%%), ", 
                          internalScore, INTERNAL_TRANSACTION_WEIGHT * 100));
        }
        
        if (externalScore != null) {
            details.append(String.format("外部舆情得分: %d (权重: %.0f%%), ", 
                          externalScore, EXTERNAL_REPUTATION_WEIGHT * 100));
        }
        
        if (financialScore != null) {
            details.append(String.format("财务数据得分: %d (权重: %.0f%%), ", 
                          financialScore, FINANCIAL_DATA_WEIGHT * 100));
        }
        
        return details.toString();
    }

    /**
     * 记录信用历史变更
     */
    private void recordCreditHistory(Customer customer, CreditScore oldScore, CreditScore newScore, 
                                   String changedBy, CreditScoreCalculation calculation) {
        CreditHistory history = new CreditHistory(
            customer,
            oldScore.getScore(),
            newScore.getScore(),
            oldScore.getCreditLevel(),
            newScore.getCreditLevel(),
            CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION,
            "系统自动计算更新",
            changedBy
        );
        history.setCalculationDetails(calculation);
        creditHistoryRepository.save(history);
    }

    /**
     * 记录初始信用历史
     */
    private void recordInitialCreditHistory(Customer customer, CreditScore newScore, 
                                          String changedBy, CreditScoreCalculation calculation) {
        CreditHistory history = new CreditHistory(
            customer,
            null,
            newScore.getScore(),
            null,
            newScore.getCreditLevel(),
            CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION,
            "系统初始化信用分",
            changedBy
        );
        history.setCalculationDetails(calculation);
        creditHistoryRepository.save(history);
    }

    /**
     * 记录手动调整历史
     */
    private void recordManualAdjustmentHistory(Customer customer, CreditScore oldScore, CreditScore newScore, 
                                             String reason, String adjustedBy) {
        CreditHistory history = new CreditHistory(
            customer,
            oldScore.getScore(),
            newScore.getScore(),
            oldScore.getCreditLevel(),
            newScore.getCreditLevel(),
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT,
            reason,
            adjustedBy
        );
        creditHistoryRepository.save(history);
    }

    /**
     * 更新客户信用信息
     */
    private void updateCustomerCreditInfo(Customer customer, CreditLevel newCreditLevel) {
        customer.setCreditLevel(newCreditLevel);
        customer.setPaymentTermDays(newCreditLevel.getPaymentTermDays());
        customerRepository.save(customer);
    }
}