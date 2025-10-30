package com.ai.collection.collection.service;

import com.ai.collection.common.entity.NotificationLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 短信通知服务
 */
@Service
public class SMSNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(SMSNotificationService.class);
    
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    @Value("${sms.provider.url:}")
    private String smsProviderUrl;
    
    @Value("${sms.provider.apiKey:}")
    private String apiKey;
    
    @Value("${sms.provider.signature:}")
    private String signature;
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    private final RestTemplate restTemplate;
    
    public SMSNotificationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * 发送短信通知
     */
    public boolean sendSMS(NotificationLog notification) {
        try {
            logger.info("发送短信通知，客户: {}, 手机号: {}", 
                notification.getCustomer().getCustomerName(), 
                maskPhoneNumber(notification.getRecipient()));
            
            // 验证手机号格式
            if (!isValidPhoneNumber(notification.getRecipient())) {
                logger.warn("无效的手机号格式: {}", maskPhoneNumber(notification.getRecipient()));
                return false;
            }
            
            // 检查短信内容长度
            if (notification.getContent().length() > 500) {
                logger.warn("短信内容过长，长度: {}", notification.getContent().length());
                return false;
            }
            
            // 检查是否包含退订选项
            if (!notification.getContent().contains("TD")) {
                logger.warn("短信内容缺少退订选项");
                return false;
            }
            
            if (!smsEnabled) {
                logger.info("短信服务未启用，模拟发送成功");
                return true;
            }
            
            return sendSMSToProvider(notification);
            
        } catch (Exception e) {
            logger.error("发送短信时发生错误", e);
            return false;
        }
    }
    
    /**
     * 调用短信服务商API发送短信
     */
    private boolean sendSMSToProvider(NotificationLog notification) {
        try {
            if (smsProviderUrl == null || smsProviderUrl.trim().isEmpty()) {
                logger.warn("短信服务商URL未配置");
                return false;
            }
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("apiKey", apiKey);
            requestBody.put("phoneNumber", notification.getRecipient());
            requestBody.put("content", notification.getContent());
            requestBody.put("signature", signature);
            
            // 调用短信服务商API
            Map<String, Object> response = restTemplate.postForObject(
                smsProviderUrl, requestBody, Map.class);
            
            if (response != null && "success".equals(response.get("status"))) {
                logger.info("短信发送成功，消息ID: {}", response.get("messageId"));
                return true;
            } else {
                logger.warn("短信发送失败，响应: {}", response);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("调用短信服务商API时发生错误", e);
            return false;
        }
    }
    
    /**
     * 验证手机号格式
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        // 移除可能的空格和特殊字符
        String cleanPhone = phoneNumber.replaceAll("[\\s-()]", "");
        
        // 如果以+86开头，移除国家代码
        if (cleanPhone.startsWith("+86")) {
            cleanPhone = cleanPhone.substring(3);
        } else if (cleanPhone.startsWith("86") && cleanPhone.length() == 13) {
            cleanPhone = cleanPhone.substring(2);
        }
        
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }
    
    /**
     * 掩码手机号（用于日志记录）
     */
    private String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 7) {
            return "***";
        }
        
        String cleanPhone = phoneNumber.replaceAll("[\\s-()]", "");
        if (cleanPhone.length() >= 11) {
            return cleanPhone.substring(0, 3) + "****" + cleanPhone.substring(7);
        } else {
            return phoneNumber.substring(0, 3) + "***";
        }
    }
    
    /**
     * 批量发送短信
     */
    public Map<String, Boolean> sendBatchSMS(java.util.List<NotificationLog> notifications) {
        Map<String, Boolean> results = new HashMap<>();
        
        for (NotificationLog notification : notifications) {
            String key = notification.getCustomer().getId() + "_" + notification.getId();
            boolean success = sendSMS(notification);
            results.put(key, success);
            
            // 批量发送时添加延迟，避免频率限制
            try {
                Thread.sleep(100); // 100ms延迟
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        return results;
    }
    
    /**
     * 检查短信发送状态（回调处理）
     */
    public void handleSMSStatusCallback(String messageId, String status, String deliveryTime) {
        logger.info("收到短信状态回调，消息ID: {}, 状态: {}, 送达时间: {}", 
            messageId, status, deliveryTime);
        
        // 这里可以根据messageId更新NotificationLog的状态
        // 实际实现需要在NotificationLog中添加messageId字段来关联
    }
}