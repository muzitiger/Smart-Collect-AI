package com.ai.collection.collection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 通知发送请求DTO
 */
public class NotificationRequest {
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    @NotBlank(message = "客户姓名不能为空")
    private String customerName;
    
    @NotBlank(message = "通知类型不能为空")
    private String notificationType; // SMS, EMAIL
    
    @NotBlank(message = "接收地址不能为空")
    private String recipient; // 手机号或邮箱
    
    @NotNull(message = "逾期金额不能为空")
    private BigDecimal overdueAmount;
    
    @NotNull(message = "逾期天数不能为空")
    private Integer overdueDays;
    
    private String templateName;
    
    private LocalDateTime scheduledTime;
    
    private String orderNumbers; // 逾期订单号列表
    
    // Constructors
    public NotificationRequest() {}
    
    public NotificationRequest(Long customerId, String customerName, String notificationType, 
                             String recipient, BigDecimal overdueAmount, Integer overdueDays) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.notificationType = notificationType;
        this.recipient = recipient;
        this.overdueAmount = overdueAmount;
        this.overdueDays = overdueDays;
    }
    
    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    public String getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
    
    public String getRecipient() {
        return recipient;
    }
    
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
    
    public BigDecimal getOverdueAmount() {
        return overdueAmount;
    }
    
    public void setOverdueAmount(BigDecimal overdueAmount) {
        this.overdueAmount = overdueAmount;
    }
    
    public Integer getOverdueDays() {
        return overdueDays;
    }
    
    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }
    
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
    
    public String getOrderNumbers() {
        return orderNumbers;
    }
    
    public void setOrderNumbers(String orderNumbers) {
        this.orderNumbers = orderNumbers;
    }
}