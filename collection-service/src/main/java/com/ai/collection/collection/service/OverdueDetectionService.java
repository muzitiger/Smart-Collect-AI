package com.ai.collection.collection.service;

import com.ai.collection.collection.repository.OverdueAccountRepository;
import com.ai.collection.common.entity.OverdueAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 逾期检测服务
 * 负责自动检测逾期账户并更新逾期信息
 */
@Service
@Transactional
public class OverdueDetectionService {

    private static final Logger logger = LoggerFactory.getLogger(OverdueDetectionService.class);

    @Autowired
    private OverdueAccountRepository overdueAccountRepository;

    @Autowired
    private CollectionTaskGenerationService collectionTaskGenerationService;

    // 催收金额阈值
    private static final BigDecimal THRESHOLD_1_15_DAYS = new BigDecimal("1000");   // 1-15天: ≥1000元
    private static final BigDecimal THRESHOLD_16_30_DAYS = new BigDecimal("5000");  // 16-30天: ≥5000元
    private static final BigDecimal THRESHOLD_31_60_DAYS = new BigDecimal("10000"); // 31-60天: ≥10000元
    private static final BigDecimal THRESHOLD_60_PLUS_DAYS = new BigDecimal("50000"); // >60天: ≥50000元

    /**
     * 定时任务：每日凌晨2点执行逾期检测
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledOverdueDetection() {
        logger.info("开始执行定时逾期检测任务");
        try {
            detectAndProcessOverdueAccounts();
            logger.info("定时逾期检测任务执行完成");
        } catch (Exception e) {
            logger.error("定时逾期检测任务执行失败", e);
        }
    }

    /**
     * 手动触发逾期检测
     */
    public void manualOverdueDetection() {
        logger.info("手动触发逾期检测");
        detectAndProcessOverdueAccounts();
    }

    /**
     * 检测并处理逾期账户
     */
    public void detectAndProcessOverdueAccounts() {
        // 1. 更新所有逾期账户的逾期天数
        updateOverdueDays();
        
        // 2. 查找需要催收的逾期账户
        List<OverdueAccount> accountsNeedingCollection = findAccountsNeedingCollection();
        
        // 3. 为符合条件的账户生成催收任务
        for (OverdueAccount account : accountsNeedingCollection) {
            try {
                collectionTaskGenerationService.generateCollectionTaskIfNeeded(account);
            } catch (Exception e) {
                logger.error("为逾期账户生成催收任务失败: 客户ID={}, 订单号={}", 
                           account.getCustomer().getId(), account.getOrderNumber(), e);
            }
        }
        
        logger.info("逾期检测完成，处理了 {} 个逾期账户", accountsNeedingCollection.size());
    }

    /**
     * 更新逾期天数
     */
    private void updateOverdueDays() {
        logger.info("开始更新逾期天数");
        
        List<OverdueAccount> accountsToUpdate = overdueAccountRepository.findAccountsNeedingOverdueDaysUpdate();
        
        for (OverdueAccount account : accountsToUpdate) {
            try {
                account.updateOverdueDays();
                account.calculateEffectiveOverdueAmount();
                overdueAccountRepository.save(account);
            } catch (Exception e) {
                logger.error("更新逾期天数失败: 账户ID={}", account.getId(), e);
            }
        }
        
        logger.info("逾期天数更新完成，更新了 {} 个账户", accountsToUpdate.size());
    }

    /**
     * 查找需要催收的逾期账户
     */
    private List<OverdueAccount> findAccountsNeedingCollection() {
        return overdueAccountRepository.findAccountsNeedingCollection(
                THRESHOLD_1_15_DAYS,
                THRESHOLD_16_30_DAYS,
                THRESHOLD_31_60_DAYS,
                THRESHOLD_60_PLUS_DAYS
        );
    }

    /**
     * 检查特定客户的逾期情况
     */
    public List<OverdueAccount> checkCustomerOverdueStatus(Long customerId) {
        logger.info("检查客户逾期状态: 客户ID={}", customerId);
        return overdueAccountRepository.findActiveByCustomerId(customerId);
    }

    /**
     * 获取客户总逾期金额
     */
    public BigDecimal getCustomerTotalOverdueAmount(Long customerId) {
        return overdueAccountRepository.getTotalOverdueAmountByCustomerId(customerId);
    }

    /**
     * 查找高风险逾期账户（逾期时间长或金额大）
     */
    public List<OverdueAccount> findHighRiskOverdueAccounts() {
        // 查找逾期超过90天的账户
        List<OverdueAccount> longOverdueAccounts = overdueAccountRepository.findAccountsOverdueLongerThan(90);
        
        // 查找逾期金额最大的前20个账户
        List<OverdueAccount> highAmountAccounts = overdueAccountRepository.findTopOverdueAccountsByAmount(
                org.springframework.data.domain.PageRequest.of(0, 20)
        );
        
        // 合并结果并去重
        java.util.Set<OverdueAccount> combinedSet = new java.util.HashSet<>(longOverdueAccounts);
        combinedSet.addAll(highAmountAccounts);
        return new java.util.ArrayList<>(combinedSet);
    }

    /**
     * 查找白名单客户的逾期账户（需要特殊处理）
     */
    public List<OverdueAccount> findWhitelistedOverdueAccounts() {
        return overdueAccountRepository.findWhitelistedOverdueAccounts();
    }

    /**
     * 查找有质保金的逾期账户
     */
    public List<OverdueAccount> findAccountsWithQualityDeposit() {
        return overdueAccountRepository.findAccountsWithQualityDeposit();
    }

    /**
     * 根据逾期天数范围查找账户
     */
    public List<OverdueAccount> findAccountsByOverdueDaysRange(Integer minDays, Integer maxDays, BigDecimal minAmount) {
        return overdueAccountRepository.findByOverdueDaysRangeAndMinAmount(minDays, maxDays, minAmount);
    }

    /**
     * 获取逾期检测统计信息
     */
    public OverdueDetectionStats getOverdueDetectionStats() {
        List<OverdueAccount> allOverdueAccounts = overdueAccountRepository.findAll();
        
        long stage1Count = allOverdueAccounts.stream()
                .filter(account -> account.getOverdueDays() >= 1 && account.getOverdueDays() <= 15)
                .filter(account -> account.getEffectiveOverdueAmount().compareTo(THRESHOLD_1_15_DAYS) >= 0)
                .count();
                
        long stage2Count = allOverdueAccounts.stream()
                .filter(account -> account.getOverdueDays() >= 16 && account.getOverdueDays() <= 30)
                .filter(account -> account.getEffectiveOverdueAmount().compareTo(THRESHOLD_16_30_DAYS) >= 0)
                .count();
                
        long stage3Count = allOverdueAccounts.stream()
                .filter(account -> account.getOverdueDays() >= 31 && account.getOverdueDays() <= 60)
                .filter(account -> account.getEffectiveOverdueAmount().compareTo(THRESHOLD_31_60_DAYS) >= 0)
                .count();
                
        long stage4Count = allOverdueAccounts.stream()
                .filter(account -> account.getOverdueDays() > 60)
                .filter(account -> account.getEffectiveOverdueAmount().compareTo(THRESHOLD_60_PLUS_DAYS) >= 0)
                .count();

        BigDecimal totalOverdueAmount = allOverdueAccounts.stream()
                .map(OverdueAccount::getEffectiveOverdueAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OverdueDetectionStats(
                allOverdueAccounts.size(),
                stage1Count,
                stage2Count,
                stage3Count,
                stage4Count,
                totalOverdueAmount,
                LocalDateTime.now()
        );
    }

    /**
     * 逾期检测统计信息类
     */
    public static class OverdueDetectionStats {
        private final int totalOverdueAccounts;
        private final long stage1Count;  // 1-15天
        private final long stage2Count;  // 16-30天
        private final long stage3Count;  // 31-60天
        private final long stage4Count;  // >60天
        private final BigDecimal totalOverdueAmount;
        private final LocalDateTime lastDetectionTime;

        public OverdueDetectionStats(int totalOverdueAccounts, long stage1Count, long stage2Count, 
                                   long stage3Count, long stage4Count, BigDecimal totalOverdueAmount, 
                                   LocalDateTime lastDetectionTime) {
            this.totalOverdueAccounts = totalOverdueAccounts;
            this.stage1Count = stage1Count;
            this.stage2Count = stage2Count;
            this.stage3Count = stage3Count;
            this.stage4Count = stage4Count;
            this.totalOverdueAmount = totalOverdueAmount;
            this.lastDetectionTime = lastDetectionTime;
        }

        // Getters
        public int getTotalOverdueAccounts() { return totalOverdueAccounts; }
        public long getStage1Count() { return stage1Count; }
        public long getStage2Count() { return stage2Count; }
        public long getStage3Count() { return stage3Count; }
        public long getStage4Count() { return stage4Count; }
        public BigDecimal getTotalOverdueAmount() { return totalOverdueAmount; }
        public LocalDateTime getLastDetectionTime() { return lastDetectionTime; }
    }
}