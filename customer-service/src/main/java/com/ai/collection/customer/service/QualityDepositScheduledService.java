package com.ai.collection.customer.service;

import com.ai.collection.customer.dto.QualityDepositResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 质保金定时任务服务
 */
@Service
public class QualityDepositScheduledService {
    
    private static final Logger logger = LoggerFactory.getLogger(QualityDepositScheduledService.class);
    
    @Autowired
    private QualityDepositManagementService qualityDepositManagementService;
    
    @Autowired
    private QualityDepositNotificationService qualityDepositNotificationService;

    /**
     * 每日检查即将到期的质保金并发送提醒
     * 每天上午9点执行
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkExpiringQualityDeposits() {
        logger.info("开始检查即将到期的质保金");
        
        try {
            List<QualityDepositResponse> expiringDeposits = qualityDepositManagementService.getExpiringQualityDeposits();
            
            if (!expiringDeposits.isEmpty()) {
                logger.info("发现 {} 个即将到期的质保金", expiringDeposits.size());
                
                for (QualityDepositResponse deposit : expiringDeposits) {
                    qualityDepositNotificationService.sendExpiryNotification(deposit);
                }
            } else {
                logger.info("没有即将到期的质保金");
            }
        } catch (Exception e) {
            logger.error("检查即将到期质保金时发生错误", e);
        }
    }

    /**
     * 每日自动处理过期的质保金
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void processExpiredQualityDeposits() {
        logger.info("开始自动处理过期质保金");
        
        try {
            qualityDepositManagementService.processExpiredQualityDeposits();
        } catch (Exception e) {
            logger.error("自动处理过期质保金时发生错误", e);
        }
    }

    /**
     * 每周生成质保金统计报告
     * 每周一上午10点执行
     */
    @Scheduled(cron = "0 0 10 * * MON")
    public void generateWeeklyReport() {
        logger.info("开始生成质保金周报");
        
        try {
            List<QualityDepositResponse> expiringDeposits = qualityDepositManagementService.getExpiringQualityDeposits();
            List<QualityDepositResponse> reminderDeposits = qualityDepositManagementService.getDepositsNeedingReminder();
            
            qualityDepositNotificationService.sendWeeklyReport(expiringDeposits, reminderDeposits);
            
            logger.info("质保金周报生成完成，即将到期: {}, 需要提醒: {}", 
                    expiringDeposits.size(), reminderDeposits.size());
        } catch (Exception e) {
            logger.error("生成质保金周报时发生错误", e);
        }
    }

    /**
     * 每月生成质保金月度统计
     * 每月1号上午11点执行
     */
    @Scheduled(cron = "0 0 11 1 * ?")
    public void generateMonthlyStatistics() {
        logger.info("开始生成质保金月度统计");
        
        try {
            qualityDepositNotificationService.sendMonthlyStatistics();
            
            logger.info("质保金月度统计生成完成");
        } catch (Exception e) {
            logger.error("生成质保金月度统计时发生错误", e);
        }
    }
}