package com.ai.collection.collection.dto;

import java.time.LocalDateTime;

/**
 * 通知状态响应DTO
 */
public class NotificationStatusResponse {
    
    private Long notificationId;
    private Long customerId;
    private String customerName;
    private String notificationType;
    private String recipient;
    private String status; // PENDING, SENT, FAILED, DELIVERED
    private String templateName;
    private LocalDateTime scheduledTime;
    private LocalDateTime sentTime;
    private LocalDateTime deliveredTime;
    private String failureReason;
    private Integer retryCount;
    private LocalDateTime nextRetryTime;
    
    // Constructors
    public NotificationStatusResponse() {}
    
    public NotificationStatusResponse(Long notificationId, Long customerId, String customerName,
                                    String notificationType, String recipient, String status) {
        this.notificationId = notificationId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.notificationType = notificationType;
        this.recipient = recipient;
        this.status = status;
    }
    
    // Getters and Setters
    public Long getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
    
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public LocalDateTime getSentTime() {
        return sentTime;
    }
    
    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
    }
    
    public LocalDateTime getDeliveredTime() {
        return deliveredTime;
    }
    
    public void setDeliveredTime(LocalDateTime deliveredTime) {
        this.deliveredTime = deliveredTime;
    }
    
    public String getFailureReason() {
        return failureReason;
    }
    
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
    
    public LocalDateTime getNextRetryTime() {
        return nextRetryTime;
    }
    
    public void setNextRetryTime(LocalDateTime nextRetryTime) {
        this.nextRetryTime = nextRetryTime;
    }
}