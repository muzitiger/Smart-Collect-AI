package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.credit.dto.CreditLevelChangeNotification;
import com.ai.collection.credit.dto.CreditRepairRequest;
import com.ai.collection.credit.dto.CreditRepairResult;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 客户分类和等级管理服务
 * 负责客户等级划分、信用分映射、信用修复和等级变更通知
 */
@Service
@Transactional
public class CustomerLevelManagementService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerLevelManagementService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditScoreRepository creditScoreRepository;

    @Autowired
    private CreditHistoryRepository creditHistoryRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 为新客户分配初始信用等级
     * 根据客户类型和基础信息确定初始等级
     */
    public CreditLevel assignInitialCreditLevel(Customer customer) {
        logger.info("为客户 {} 分配初始信用等级", customer.getCustomerCode());

        CreditLevel initialLevel = determineInitialLevel(customer);
        
        // 更新客户等级和付款条件
        CreditLevel oldLevel = customer.getCreditLevel();
        customer.updateCreditLevel(initialLevel);
        customer.setCreditScore(initialLevel.getMinScore());

        // 记录信用历史
        CreditHistory history = new CreditHistory(
            customer,
            null, // 新客户没有旧分数
            initialLevel.getMinScore(),
            oldLevel,
            initialLevel,
            CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION,
            "系统初始化客户等级",
            "SYSTEM"
        );
        creditHistoryRepository.save(history);

        // 创建初始信用分记录
        CreditScoreCalculation calculation = new CreditScoreCalculation(
            initialLevel.getMinScore(), // 使用等级最低分作为初始分
            null,
            null,
            "系统初始化分配"
        );
        
        CreditScore creditScore = new CreditScore(customer, initialLevel.getMinScore(), calculation, "SYSTEM");
        creditScoreRepository.save(creditScore);

        // 发布等级变更通知
        publishLevelChangeNotification(customer, oldLevel, initialLevel, "系统初始化");

        logger.info("客户 {} 初始等级分配完成: {}", customer.getCustomerCode(), initialLevel);
        return initialLevel;
    }

    /**
     * 根据信用分更新客户等级
     */
    public boolean updateCustomerLevelByScore(Long customerId, Integer newScore, String updatedBy) {
        logger.info("根据信用分更新客户等级: customerId={}, newScore={}", customerId, newScore);

        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            logger.warn("客户不存在: {}", customerId);
            return false;
        }

        Customer customer = customerOpt.get();
        CreditLevel oldLevel = customer.getCreditLevel();
        Integer oldScore = customer.getCreditScore();
        
        // 根据新分数确定新等级
        CreditLevel newLevel = CreditLevel.fromScore(newScore);
        
        // 检查是否需要更新
        if (oldLevel == newLevel && oldScore.equals(newScore)) {
            logger.debug("客户 {} 等级和分数无变化，跳过更新", customer.getCustomerCode());
            return false;
        }

        // 更新客户信息
        customer.updateCreditScore(newScore);
        customerRepository.save(customer);

        // 记录信用历史
        CreditHistory history = new CreditHistory(
            customer,
            oldScore,
            newScore,
            oldLevel,
            newLevel,
            CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION,
            "信用分自动计算更新",
            updatedBy
        );
        creditHistoryRepository.save(history);

        // 如果等级发生变化，发布通知
        if (oldLevel != newLevel) {
            publishLevelChangeNotification(customer, oldLevel, newLevel, "信用分自动更新");
            logger.info("客户 {} 等级变更: {} -> {}", customer.getCustomerCode(), oldLevel, newLevel);
        }

        return true;
    }

    /**
     * 执行信用分修复
     * 根据修复规则调整客户信用分和等级
     */
    public CreditRepairResult repairCreditScore(CreditRepairRequest request) {
        logger.info("执行信用分修复: customerId={}, repairType={}", 
                   request.getCustomerId(), request.getRepairType());

        Optional<Customer> customerOpt = customerRepository.findById(request.getCustomerId());
        if (customerOpt.isEmpty()) {
            return CreditRepairResult.failure("客户不存在");
        }

        Customer customer = customerOpt.get();
        
        // 验证修复条件
        if (!validateRepairConditions(customer, request)) {
            return CreditRepairResult.failure("不满足信用修复条件");
        }

        // 计算修复后的分数
        Integer currentScore = customer.getCreditScore();
        Integer repairedScore = calculateRepairedScore(customer, request);
        
        if (repairedScore <= currentScore) {
            return CreditRepairResult.failure("修复后分数不高于当前分数");
        }

        // 执行修复
        CreditLevel oldLevel = customer.getCreditLevel();
        customer.updateCreditScore(repairedScore);
        customerRepository.save(customer);

        // 记录修复历史
        CreditHistory history = new CreditHistory(
            customer,
            currentScore,
            repairedScore,
            oldLevel,
            customer.getCreditLevel(),
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT,
            request.getRepairReason(),
            request.getOperatorId()
        );
        creditHistoryRepository.save(history);

        // 发布等级变更通知（如果等级有变化）
        if (oldLevel != customer.getCreditLevel()) {
            publishLevelChangeNotification(customer, oldLevel, customer.getCreditLevel(), "信用修复");
        }

        logger.info("信用分修复完成: 客户={}, 分数={}->{}, 等级={}->{}", 
                   customer.getCustomerCode(), currentScore, repairedScore, oldLevel, customer.getCreditLevel());

        return CreditRepairResult.success(currentScore, repairedScore, customer.getCreditLevel());
    }

    /**
     * 批量更新客户等级
     * 用于定期重新评估所有客户等级
     */
    public void batchUpdateCustomerLevels() {
        logger.info("开始批量更新客户等级");
        
        List<Customer> customers = customerRepository.findAllActiveCustomers();
        int updatedCount = 0;
        
        for (Customer customer : customers) {
            try {
                // 跳过白名单客户
                if (customer.isWhitelisted()) {
                    continue;
                }
                
                Integer currentScore = customer.getCreditScore();
                if (currentScore != null) {
                    boolean updated = updateCustomerLevelByScore(customer.getId(), currentScore, "BATCH_UPDATE");
                    if (updated) {
                        updatedCount++;
                    }
                }
            } catch (Exception e) {
                logger.error("批量更新客户等级失败: customerId={}", customer.getId(), e);
            }
        }
        
        logger.info("批量更新客户等级完成，共更新 {} 个客户", updatedCount);
    }

    /**
     * 确定新客户的初始等级
     */
    private CreditLevel determineInitialLevel(Customer customer) {
        // 根据客户类型确定初始等级
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
                return CreditLevel.B; // 战略客户给予B级
            case LONG_TERM_PARTNER:
                return CreditLevel.C; // 长期合作客户给予C级
            case REGULAR_CUSTOMER:
                return CreditLevel.D; // 普通客户给予D级
            case NEW_CUSTOMER:
            case RISK_WARNING_CUSTOMER:
            default:
                return CreditLevel.E; // 新客户和风险客户给予E级
        }
    }

    /**
     * 验证信用修复条件
     */
    private boolean validateRepairConditions(Customer customer, CreditRepairRequest request) {
        // 检查客户状态
        if (!customer.getIsActive()) {
            logger.warn("非活跃客户不能进行信用修复: {}", customer.getCustomerCode());
            return false;
        }

        // 检查修复频率限制（每年最多修复2次）
        LocalDateTime oneYearAgo = LocalDateTime.now().minusYears(1);
        long repairCount = creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            customer, CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT, oneYearAgo);
        
        if (repairCount >= 2) {
            logger.warn("客户 {} 年度修复次数已达上限", customer.getCustomerCode());
            return false;
        }

        // 检查修复类型特定条件
        switch (request.getRepairType()) {
            case PAYMENT_IMPROVEMENT:
                return validatePaymentImprovementCondition(customer);
            case BUSINESS_GROWTH:
                return validateBusinessGrowthCondition(customer);
            case EXTERNAL_GUARANTEE:
                return validateExternalGuaranteeCondition(customer, request);
            default:
                return true;
        }
    }

    /**
     * 计算修复后的信用分
     */
    private Integer calculateRepairedScore(Customer customer, CreditRepairRequest request) {
        Integer currentScore = customer.getCreditScore();
        Integer repairBonus = 0;

        switch (request.getRepairType()) {
            case PAYMENT_IMPROVEMENT:
                repairBonus = 10; // 付款改善奖励10分
                break;
            case BUSINESS_GROWTH:
                repairBonus = 15; // 业务增长奖励15分
                break;
            case EXTERNAL_GUARANTEE:
                repairBonus = 20; // 外部担保奖励20分
                break;
        }

        // 确保不超过100分
        return Math.min(currentScore + repairBonus, 100);
    }

    /**
     * 验证付款改善条件
     */
    private boolean validatePaymentImprovementCondition(Customer customer) {
        // 检查最近6个月是否有逾期记录改善
        // 这里简化处理，实际应该查询付款历史
        return true;
    }

    /**
     * 验证业务增长条件
     */
    private boolean validateBusinessGrowthCondition(Customer customer) {
        // 检查年采购金额是否有显著增长
        BigDecimal currentAmount = customer.getAnnualPurchaseAmount();
        return currentAmount != null && currentAmount.compareTo(BigDecimal.valueOf(1000000)) > 0;
    }

    /**
     * 验证外部担保条件
     */
    private boolean validateExternalGuaranteeCondition(Customer customer, CreditRepairRequest request) {
        // 检查是否提供了有效的担保文件
        return request.getSupportingDocuments() != null && !request.getSupportingDocuments().isEmpty();
    }

    /**
     * 发布等级变更通知事件
     */
    private void publishLevelChangeNotification(Customer customer, CreditLevel oldLevel, 
                                              CreditLevel newLevel, String changeReason) {
        CreditLevelChangeNotification notification = new CreditLevelChangeNotification(
            customer.getId(),
            customer.getCustomerCode(),
            customer.getCustomerName(),
            oldLevel,
            newLevel,
            changeReason,
            LocalDateTime.now()
        );
        
        eventPublisher.publishEvent(notification);
        logger.debug("发布等级变更通知: {}", notification);
    }
}