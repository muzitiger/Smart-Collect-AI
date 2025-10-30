package com.ai.collection.customer.service;

import com.ai.collection.customer.dto.WhitelistResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 白名单通知服务
 */
@Service
public class WhitelistNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(WhitelistNotificationService.class);

    /**
     * 发送白名单到期提醒
     */
    public void sendExpiryNotification(WhitelistResponse whitelist) {
        logger.info("发送白名单到期提醒，客户: {} ({}), 剩余天数: {}", 
                whitelist.getCustomerName(), 
                whitelist.getCustomerCode(), 
                whitelist.getDaysUntilExpiry());
        
        // TODO: 集成实际的通知服务（邮件、短信、企业微信等）
        // 这里先记录日志，后续可以集成具体的通知实现
        
        String message = String.format(
                "白名单到期提醒：客户 %s (%s) 的白名单将在 %d 天后到期，请及时处理。" +
                "豁免类型: %s, 到期日期: %s",
                whitelist.getCustomerName(),
                whitelist.getCustomerCode(),
                whitelist.getDaysUntilExpiry(),
                whitelist.getExemptionTypes(),
                whitelist.getEndDate()
        );
        
        logger.warn("白名单到期提醒: {}", message);
    }

    /**
     * 发送白名单周报
     */
    public void sendWeeklyReport(List<WhitelistResponse> activeWhitelists, 
                                List<WhitelistResponse> expiringWhitelists) {
        logger.info("生成白名单周报，活跃白名单: {}, 即将到期: {}", 
                activeWhitelists.size(), expiringWhitelists.size());
        
        StringBuilder report = new StringBuilder();
        report.append("=== 白名单周报 ===\n");
        report.append(String.format("活跃白名单总数: %d\n", activeWhitelists.size()));
        report.append(String.format("即将到期白名单: %d\n", expiringWhitelists.size()));
        
        if (!expiringWhitelists.isEmpty()) {
            report.append("\n即将到期的白名单详情:\n");
            for (WhitelistResponse whitelist : expiringWhitelists) {
                report.append(String.format("- %s (%s): %d天后到期\n",
                        whitelist.getCustomerName(),
                        whitelist.getCustomerCode(),
                        whitelist.getDaysUntilExpiry()));
            }
        }
        
        logger.info("白名单周报内容:\n{}", report.toString());
        
        // TODO: 发送到管理员邮箱或企业微信群
    }

    /**
     * 发送白名单申请通知
     */
    public void sendApplicationNotification(WhitelistResponse whitelist) {
        logger.info("发送白名单申请通知，客户: {} ({})", 
                whitelist.getCustomerName(), whitelist.getCustomerCode());
        
        String message = String.format(
                "新的白名单申请：客户 %s (%s) 申请了白名单，" +
                "豁免类型: %s, 有效期: %s 至 %s, 申请原因: %s",
                whitelist.getCustomerName(),
                whitelist.getCustomerCode(),
                whitelist.getExemptionTypes(),
                whitelist.getStartDate(),
                whitelist.getEndDate(),
                whitelist.getReason()
        );
        
        logger.info("白名单申请通知: {}", message);
        
        // TODO: 发送给相关审批人员
    }

    /**
     * 发送白名单停用通知
     */
    public void sendDeactivationNotification(WhitelistResponse whitelist, String reason) {
        logger.info("发送白名单停用通知，客户: {} ({})", 
                whitelist.getCustomerName(), whitelist.getCustomerCode());
        
        String message = String.format(
                "白名单已停用：客户 %s (%s) 的白名单已被停用，原因: %s",
                whitelist.getCustomerName(),
                whitelist.getCustomerCode(),
                reason != null ? reason : "到期自动停用"
        );
        
        logger.warn("白名单停用通知: {}", message);
        
        // TODO: 通知相关业务人员
    }
}