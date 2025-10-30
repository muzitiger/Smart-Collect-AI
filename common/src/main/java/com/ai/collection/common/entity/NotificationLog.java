package com.ai.collection.common.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 通知日志实体
 */
@Entity
@Table(name = "notification_logs")
public class NotificationLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_task_id")
    private CollectionTask collectionTask;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private NotificationTemplate template;
    
    @Column(nullable = false)
    private String notificationType; // SMS, EMAIL
    
    @Column(nullable = false)
    private String recipient;
    
    @Column(nullable = false)
    private String status; // PENDING, SENT, FAILED, DELIVERED
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String subject;
    
    private BigDecimal overdueAmount;
    private Integer overdueDays;
    private String orderNumbers;
    
    @Column(nullable = false)
    private LocalDateTime scheduledTime;
    
    private LocalDateTime sentTime;
    private LocalDateTime deliveredTime;
    
    private String failureReason;
    
    @Column(nullable = false)
    private Integer retryCount = 0;
    
    private LocalDateTime nextRetryTime;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Constructors
    public NotificationLog() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = "PENDING";
    }
    
    public NotificationLog(Customer customer, String notificationType, String recipient,
                          BigDecimal overdueAmount, Integer overdueDays) {
        this();
        this.customer = customer;
        this.notificationType = notificationType;
        this.recipient = recipient;
        this.overdueAmount = overdueAmount;
        this.overdueDays = overdueDays;
        this.scheduledTime = LocalDateTime.now();
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Business methods
    public void markAsSent() {
        this.status = "SENT";
        this.sentTime = LocalDateTime.now();
    }
    
    public void markAsDelivered() {
        this.status = "DELIVERED";
        this.deliveredTime = LocalDateTime.now();
    }
    
    public void markAsFailed(String reason) {
        this.status = "FAILED";
        this.failureReason = reason;
        this.retryCount++;
        // 设置下次重试时间（指数退避）
        this.nextRetryTime = LocalDateTime.now().plusMinutes((long) Math.pow(2, retryCount));
    }
    
    public boolean canRetry() {
        return retryCount < 3 && "FAILED".equals(status);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public CollectionTask getCollectionTask() {
        return collectionTask;
    }
    
    public void setCollectionTask(CollectionTask collectionTask) {
        this.collectionTask = collectionTask;
    }
    
    public NotificationTemplate getTemplate() {
        return template;
    }
    
    public void setTemplate(NotificationTemplate template) {
        this.template = template;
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
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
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
    
    public String getOrderNumbers() {
        return orderNumbers;
    }
    
    public void setOrderNumbers(String orderNumbers) {
        this.orderNumbers = orderNumbers;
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}