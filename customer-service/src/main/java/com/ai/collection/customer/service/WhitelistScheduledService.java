package com.ai.collection.customer.service;

import com.ai.collection.customer.dto.WhitelistResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 白名单定时任务服务
 */
@Service
public class WhitelistScheduledService {
    
    private static final Logger logger = LoggerFactory.getLogger(WhitelistScheduledService.class);
    
    @Autowired
    private WhitelistManagementService whitelistManagementService;
    
    @Autowired
    private WhitelistNotificationService whitelistNotificationService;

    /**
     * 每日检查即将到期的白名单并发送提醒
     * 每天上午9点执行
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkExpiringWhitelists() {
        logger.info("开始检查即将到期的白名单");
        
        try {
            List<WhitelistResponse> expiringWhitelists = whitelistManagementService.getExpiringWhitelists();
            
            if (!expiringWhitelists.isEmpty()) {
                logger.info("发现 {} 个即将到期的白名单", expiringWhitelists.size());
                
                for (WhitelistResponse whitelist : expiringWhitelists) {
                    whitelistNotificationService.sendExpiryNotification(whitelist);
                }
            } else {
                logger.info("没有即将到期的白名单");
            }
        } catch (Exception e) {
            logger.error("检查即将到期白名单时发生错误", e);
        }
    }

    /**
     * 每日自动处理过期的白名单
     * 每天凌晨1点执行
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void processExpiredWhitelists() {
        logger.info("开始自动处理过期白名单");
        
        try {
            whitelistManagementService.processExpiredWhitelists();
        } catch (Exception e) {
            logger.error("自动处理过期白名单时发生错误", e);
        }
    }

    /**
     * 每周生成白名单统计报告
     * 每周一上午10点执行
     */
    @Scheduled(cron = "0 0 10 * * MON")
    public void generateWeeklyReport() {
        logger.info("开始生成白名单周报");
        
        try {
            List<WhitelistResponse> activeWhitelists = whitelistManagementService.getActiveWhitelists();
            List<WhitelistResponse> expiringWhitelists = whitelistManagementService.getExpiringWhitelists();
            
            whitelistNotificationService.sendWeeklyReport(activeWhitelists, expiringWhitelists);
            
            logger.info("白名单周报生成完成，活跃白名单: {}, 即将到期: {}", 
                    activeWhitelists.size(), expiringWhitelists.size());
        } catch (Exception e) {
            logger.error("生成白名单周报时发生错误", e);
        }
    }
}