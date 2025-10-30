package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.NotificationRequest;
import com.ai.collection.collection.dto.NotificationStatusResponse;
import com.ai.collection.collection.repository.NotificationLogRepository;
import com.ai.collection.collection.repository.NotificationTemplateRepository;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.NotificationLog;
import com.ai.collection.common.entity.NotificationTemplate;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 自动化通知服务
 * 处理16-30天逾期客户的短信和邮件通知
 */
@Service
@Transactional
public class AutomatedNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AutomatedNotificationService.class);
    
    // 频率控制常量
    private static final int MAX_SMS_PER_DAY = 2;
    private static final int MAX_EMAIL_PER_DAY = 1;
    private static final int MIN_HOURS_BETWEEN_SMS = 4;
    private static final int MIN_HOURS_BETWEEN_EMAIL = 24;
    private static final BigDecimal MIN_AMOUNT_FOR_NOTIFICATION = new BigDecimal("5000");
    
    @Autowired
    private NotificationLogRepository notificationLogRepository;
    
    @Autowired
    private NotificationTemplateRepository templateRepository;
    
    @Autowired
    private NotificationTemplateService templateService;
    
    @Autowired
    private SMSNotificationService smsNotificationService;
    
    @Autowired
    private EmailNotificationService emailNotificationService;
    
    /**
     * 为16-30天逾期客户创建自动化通知
     */
    public void createAutomatedNotifications(List<OverdueAccount> overdueAccounts) {
        logger.info("开始创建自动化通知，逾期账户数量: {}", overdueAccounts.size());
        
        for (OverdueAccount account : overdueAccounts) {
            try {
                // 检查是否符合通知条件
                if (shouldSendNotification(account)) {
                    createNotificationsForAccount(account);
                }
            } catch (Exception e) {
                logger.error("创建通知失败，客户ID: {}, 错误: {}", account.getCustomer().getId(), e.getMessage(), e);
            }
        }
        
        logger.info("自动化通知创建完成");
    }
    
    /**
     * 为单个逾期账户创建通知
     */
    private void createNotificationsForAccount(OverdueAccount account) {
        Customer customer = account.getCustomer();
        
        // 创建短信通知
        if (canSendSMS(customer.getId())) {
            createSMSNotification(account);
        }
        
        // 创建邮件通知
        if (canSendEmail(customer.getId())) {
            createEmailNotification(account);
        }
    }
    
    /**
     * 创建短信通知
     */
    private void createSMSNotification(OverdueAccount account) {
        Optional<NotificationTemplate> templateOpt = templateService.getTemplateByStageAndType(
            CollectionStage.AUTOMATED_NOTIFICATION, "SMS");
        
        if (templateOpt.isEmpty()) {
            logger.warn("未找到短信通知模板");
            return;
        }
        
        NotificationTemplate template = templateOpt.get();
        Customer customer = account.getCustomer();
        
        // 检查客户是否有手机号
        if (customer.getPhoneNumber() == null || customer.getPhoneNumber().trim().isEmpty()) {
            logger.warn("客户{}没有手机号，跳过短信通知", customer.getId());
            return;
        }
        
        NotificationLog log = new NotificationLog(
            customer, "SMS", customer.getPhoneNumber(),
            account.getOverdueAmount(), account.getOverdueDays());
        
        log.setTemplate(template);
        log.setOrderNumbers(account.getOrderNumber());
        
        // 渲染模板内容
        String content = templateService.renderTemplate(
            template, customer.getCustomerName(),
            account.getOverdueAmount().toString(),
            account.getOverdueDays().toString(),
            account.getOrderNumber());
        
        log.setContent(content);
        log.setScheduledTime(LocalDateTime.now());
        
        notificationLogRepository.save(log);
        logger.info("短信通知已创建，客户: {}, 通知ID: {}", customer.getCustomerName(), log.getId());
    }
    
    /**
     * 创建邮件通知
     */
    private void createEmailNotification(OverdueAccount account) {
        Optional<NotificationTemplate> templateOpt = templateService.getTemplateByStageAndType(
            CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL");
        
        if (templateOpt.isEmpty()) {
            logger.warn("未找到邮件通知模板");
            return;
        }
        
        NotificationTemplate template = templateOpt.get();
        Customer customer = account.getCustomer();
        
        // 检查客户是否有邮箱
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            logger.warn("客户{}没有邮箱，跳过邮件通知", customer.getId());
            return;
        }
        
        NotificationLog log = new NotificationLog(
            customer, "EMAIL", customer.getEmail(),
            account.getOverdueAmount(), account.getOverdueDays());
        
        log.setTemplate(template);
        log.setOrderNumbers(account.getOrderNumber());
        
        // 渲染模板内容
        String content = templateService.renderTemplate(
            template, customer.getCustomerName(),
            account.getOverdueAmount().toString(),
            account.getOverdueDays().toString(),
            account.getOrderNumber());
        
        String subject = templateService.renderTemplate(
            new NotificationTemplate("temp", CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL", template.getSubject()),
            customer.getCustomerName(),
            account.getOverdueAmount().toString(),
            account.getOverdueDays().toString(),
            account.getOrderNumber());
        
        log.setContent(content);
        log.setSubject(subject);
        log.setScheduledTime(LocalDateTime.now());
        
        notificationLogRepository.save(log);
        logger.info("邮件通知已创建，客户: {}, 通知ID: {}", customer.getCustomerName(), log.getId());
    }
    
    /**
     * 检查是否应该发送通知
     */
    private boolean shouldSendNotification(OverdueAccount account) {
        // 检查逾期天数范围（16-30天）
        if (account.getOverdueDays() < 16 || account.getOverdueDays() > 30) {
            return false;
        }
        
        // 检查逾期金额阈值
        if (account.getOverdueAmount().compareTo(MIN_AMOUNT_FOR_NOTIFICATION) < 0) {
            return false;
        }
        
        // 检查客户是否在白名单中
        Customer customer = account.getCustomer();
        if (customer.getWhitelistStatus() != null && customer.getWhitelistStatus().isActive()) {
            logger.info("客户{}在白名单中，跳过通知", customer.getId());
            return false;
        }
        
        return true;
    }
    
    /**
     * 检查是否可以发送短信
     */
    private boolean canSendSMS(Long customerId) {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        
        // 检查今日短信发送次数
        Long todayCount = notificationLogRepository.countNotificationsByCustomerAndTypeAfter(
            customerId, "SMS", today);
        
        if (todayCount >= MAX_SMS_PER_DAY) {
            logger.info("客户{}今日短信发送次数已达上限: {}", customerId, todayCount);
            return false;
        }
        
        // 检查最近发送时间间隔
        List<NotificationLog> recentSMS = notificationLogRepository.findRecentNotificationsByCustomerAndType(
            customerId, "SMS", PageRequest.of(0, 1));
        
        if (!recentSMS.isEmpty()) {
            NotificationLog lastSMS = recentSMS.get(0);
            LocalDateTime minNextTime = lastSMS.getCreatedAt().plusHours(MIN_HOURS_BETWEEN_SMS);
            if (LocalDateTime.now().isBefore(minNextTime)) {
                logger.info("客户{}短信发送间隔不足{}小时", customerId, MIN_HOURS_BETWEEN_SMS);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 检查是否可以发送邮件
     */
    private boolean canSendEmail(Long customerId) {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        
        // 检查今日邮件发送次数
        Long todayCount = notificationLogRepository.countNotificationsByCustomerAndTypeAfter(
            customerId, "EMAIL", today);
        
        if (todayCount >= MAX_EMAIL_PER_DAY) {
            logger.info("客户{}今日邮件发送次数已达上限: {}", customerId, todayCount);
            return false;
        }
        
        // 检查最近发送时间间隔
        List<NotificationLog> recentEmails = notificationLogRepository.findRecentNotificationsByCustomerAndType(
            customerId, "EMAIL", PageRequest.of(0, 1));
        
        if (!recentEmails.isEmpty()) {
            NotificationLog lastEmail = recentEmails.get(0);
            LocalDateTime minNextTime = lastEmail.getCreatedAt().plusHours(MIN_HOURS_BETWEEN_EMAIL);
            if (LocalDateTime.now().isBefore(minNextTime)) {
                logger.info("客户{}邮件发送间隔不足{}小时", customerId, MIN_HOURS_BETWEEN_EMAIL);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 定时处理待发送通知
     */
    @Scheduled(fixedDelay = 60000) // 每分钟执行一次
    @Async
    public void processPendingNotifications() {
        try {
            List<NotificationLog> pendingNotifications = notificationLogRepository.findPendingNotifications(LocalDateTime.now());
            
            if (!pendingNotifications.isEmpty()) {
                logger.info("处理待发送通知，数量: {}", pendingNotifications.size());
                
                for (NotificationLog notification : pendingNotifications) {
                    processNotification(notification);
                }
            }
        } catch (Exception e) {
            logger.error("处理待发送通知时发生错误", e);
        }
    }
    
    /**
     * 定时重试失败通知
     */
    @Scheduled(fixedDelay = 300000) // 每5分钟执行一次
    @Async
    public void retryFailedNotifications() {
        try {
            List<NotificationLog> failedNotifications = notificationLogRepository.findFailedNotificationsForRetry(LocalDateTime.now());
            
            if (!failedNotifications.isEmpty()) {
                logger.info("重试失败通知，数量: {}", failedNotifications.size());
                
                for (NotificationLog notification : failedNotifications) {
                    processNotification(notification);
                }
            }
        } catch (Exception e) {
            logger.error("重试失败通知时发生错误", e);
        }
    }
    
    /**
     * 处理单个通知
     */
    private void processNotification(NotificationLog notification) {
        try {
            // 检查发送时间限制（8:00-22:00）
            LocalDateTime now = LocalDateTime.now();
            int hour = now.getHour();
            if (hour < 8 || hour >= 22) {
                // 延迟到第二天8点发送
                LocalDateTime nextMorning = now.plusDays(1).withHour(8).withMinute(0).withSecond(0);
                notification.setScheduledTime(nextMorning);
                notificationLogRepository.save(notification);
                return;
            }
            
            boolean success = false;
            
            if ("SMS".equals(notification.getNotificationType())) {
                success = smsNotificationService.sendSMS(notification);
            } else if ("EMAIL".equals(notification.getNotificationType())) {
                success = emailNotificationService.sendEmail(notification);
            }
            
            if (success) {
                notification.markAsSent();
                logger.info("通知发送成功，ID: {}, 类型: {}", notification.getId(), notification.getNotificationType());
            } else {
                notification.markAsFailed("发送失败");
                logger.warn("通知发送失败，ID: {}, 类型: {}", notification.getId(), notification.getNotificationType());
            }
            
            notificationLogRepository.save(notification);
            
        } catch (Exception e) {
            logger.error("处理通知时发生错误，ID: {}", notification.getId(), e);
            notification.markAsFailed("处理异常: " + e.getMessage());
            notificationLogRepository.save(notification);
        }
    }
    
    /**
     * 获取通知状态
     */
    public List<NotificationStatusResponse> getNotificationStatus(Long customerId) {
        List<NotificationLog> logs = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            customerId, PageRequest.of(0, 50)).getContent();
        
        return logs.stream().map(this::convertToStatusResponse).collect(Collectors.toList());
    }
    
    /**
     * 转换为状态响应DTO
     */
    private NotificationStatusResponse convertToStatusResponse(NotificationLog log) {
        NotificationStatusResponse response = new NotificationStatusResponse(
            log.getId(), log.getCustomer().getId(), log.getCustomer().getCustomerName(),
            log.getNotificationType(), log.getRecipient(), log.getStatus());
        
        response.setTemplateName(log.getTemplate() != null ? log.getTemplate().getTemplateName() : null);
        response.setScheduledTime(log.getScheduledTime());
        response.setSentTime(log.getSentTime());
        response.setDeliveredTime(log.getDeliveredTime());
        response.setFailureReason(log.getFailureReason());
        response.setRetryCount(log.getRetryCount());
        response.setNextRetryTime(log.getNextRetryTime());
        
        return response;
    }
}