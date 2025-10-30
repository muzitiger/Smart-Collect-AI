package com.ai.collection.credit.service;

import com.ai.collection.credit.dto.CreditLevelChangeNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 客户等级变更通知服务
 * 负责处理等级变更事件并发送相应通知
 */
@Service
public class CreditLevelChangeNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(CreditLevelChangeNotificationService.class);

    /**
     * 处理客户等级变更通知事件
     */
    @EventListener
    @Async
    public void handleCreditLevelChangeNotification(CreditLevelChangeNotification notification) {
        logger.info("处理客户等级变更通知: {}", notification);

        try {
            // 只有等级真正发生变化时才发送通知
            if (notification.shouldNotify()) {
                sendNotificationToSales(notification);
                sendNotificationToFinance(notification);
                sendNotificationToCustomer(notification);
                
                logger.info("客户等级变更通知发送完成: 客户={}, 等级变化={}", 
                           notification.getCustomerCode(), notification.getLevelChangeDescription());
            } else {
                logger.debug("客户等级无变化，跳过通知: {}", notification.getCustomerCode());
            }
        } catch (Exception e) {
            logger.error("发送客户等级变更通知失败: {}", notification, e);
        }
    }

    /**
     * 向销售团队发送通知
     */
    private void sendNotificationToSales(CreditLevelChangeNotification notification) {
        logger.info("向销售团队发送等级变更通知: 客户={}, 变更={}", 
                   notification.getCustomerCode(), notification.getLevelChangeDescription());

        // 构建销售通知消息
        String message = buildSalesNotificationMessage(notification);
        
        // 这里应该集成企业微信、钉钉等即时通讯工具
        // 暂时使用日志记录
        logger.info("销售通知消息: {}", message);
        
        // TODO: 集成企业微信API发送消息
        // wechatService.sendMessage(getSalesGroupId(), message);
    }

    /**
     * 向财务部门发送通知
     */
    private void sendNotificationToFinance(CreditLevelChangeNotification notification) {
        logger.info("向财务部门发送等级变更通知: 客户={}, 变更={}", 
                   notification.getCustomerCode(), notification.getLevelChangeDescription());

        String message = buildFinanceNotificationMessage(notification);
        logger.info("财务通知消息: {}", message);
        
        // TODO: 发送邮件通知财务部门
        // emailService.sendToFinanceDepartment(message);
    }

    /**
     * 向客户发送通知（如果是等级提升）
     */
    private void sendNotificationToCustomer(CreditLevelChangeNotification notification) {
        // 只有等级提升时才通知客户
        if (notification.isLevelUpgraded()) {
            logger.info("向客户发送等级提升通知: 客户={}, 新等级={}", 
                       notification.getCustomerCode(), notification.getNewLevel());

            String message = buildCustomerNotificationMessage(notification);
            logger.info("客户通知消息: {}", message);
            
            // TODO: 发送短信或邮件通知客户
            // smsService.sendToCustomer(notification.getCustomerId(), message);
        }
    }

    /**
     * 构建销售团队通知消息
     */
    private String buildSalesNotificationMessage(CreditLevelChangeNotification notification) {
        StringBuilder message = new StringBuilder();
        message.append("【客户等级变更通知】\n");
        message.append("客户编码: ").append(notification.getCustomerCode()).append("\n");
        message.append("客户名称: ").append(notification.getCustomerName()).append("\n");
        message.append("等级变化: ").append(notification.getLevelChangeDescription()).append("\n");
        message.append("付款条件: ").append(notification.getPaymentTermChangeDescription()).append("\n");
        message.append("变更原因: ").append(notification.getChangeReason()).append("\n");
        message.append("变更时间: ").append(notification.getChangeTime()).append("\n");
        
        if (notification.isLevelDowngraded()) {
            message.append("\n⚠️ 请注意客户信用等级下调，建议加强跟进和风险控制。");
        } else if (notification.isLevelUpgraded()) {
            message.append("\n✅ 客户信用等级提升，可考虑扩大合作规模。");
        }
        
        return message.toString();
    }

    /**
     * 构建财务部门通知消息
     */
    private String buildFinanceNotificationMessage(CreditLevelChangeNotification notification) {
        StringBuilder message = new StringBuilder();
        message.append("客户信用等级变更通知\n\n");
        message.append("客户信息:\n");
        message.append("- 客户编码: ").append(notification.getCustomerCode()).append("\n");
        message.append("- 客户名称: ").append(notification.getCustomerName()).append("\n");
        message.append("- ").append(notification.getLevelChangeDescription()).append("\n");
        message.append("- ").append(notification.getPaymentTermChangeDescription()).append("\n");
        message.append("- 变更原因: ").append(notification.getChangeReason()).append("\n");
        message.append("- 变更时间: ").append(notification.getChangeTime()).append("\n\n");
        
        message.append("请及时更新客户档案和信用额度设置。\n");
        
        if (notification.isLevelDowngraded()) {
            message.append("注意: 客户等级下调，建议审查现有授信额度。");
        }
        
        return message.toString();
    }

    /**
     * 构建客户通知消息
     */
    private String buildCustomerNotificationMessage(CreditLevelChangeNotification notification) {
        StringBuilder message = new StringBuilder();
        message.append("尊敬的客户，您好！\n\n");
        message.append("恭喜您的信用等级获得提升！\n\n");
        message.append("新的信用等级: ").append(notification.getNewLevel().name()).append("级\n");
        message.append("新的付款条件: ").append(notification.getNewLevel().getPaymentTermDays()).append("天\n\n");
        message.append("感谢您一直以来的信任与合作，我们将继续为您提供优质的服务。\n\n");
        message.append("如有任何疑问，请联系您的专属客户经理。");
        
        return message.toString();
    }

    /**
     * 获取销售群组ID（示例方法）
     */
    private String getSalesGroupId() {
        // 这里应该从配置中获取销售群组ID
        return "sales_group_001";
    }
}