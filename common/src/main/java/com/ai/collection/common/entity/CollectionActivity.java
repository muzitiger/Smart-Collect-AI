package com.ai.collection.common.entity;

import com.ai.collection.common.enums.CollectionActivityType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 催收活动记录实体类
 */
@Entity
@Table(name = "collection_activities", indexes = {
    @Index(name = "idx_collection_task_id", columnList = "collection_task_id"),
    @Index(name = "idx_activity_type", columnList = "activity_type"),
    @Index(name = "idx_activity_date", columnList = "activity_date"),
    @Index(name = "idx_performed_by", columnList = "performed_by")
})
public class CollectionActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "催收任务不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_task_id", nullable = false)
    private CollectionTask collectionTask;
    
    @NotNull(message = "活动类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false)
    private CollectionActivityType activityType;
    
    @NotNull(message = "活动时间不能为空")
    @Column(name = "activity_date", nullable = false)
    private LocalDateTime activityDate;
    
    @Column(name = "performed_by", length = 100)
    private String performedBy;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "result", length = 500)
    private String result;
    
    @Column(name = "customer_response", length = 1000)
    private String customerResponse;
    
    @Column(name = "next_follow_up_date")
    private LocalDateTime nextFollowUpDate;
    
    @Column(name = "contact_method", length = 50)
    private String contactMethod; // 电话、短信、邮件、微信等
    
    @Column(name = "contact_number", length = 50)
    private String contactNumber;
    
    @Column(name = "duration_minutes")
    private Integer durationMinutes;
    
    @Column(name = "is_successful")
    private Boolean isSuccessful;
    
    @Column(name = "notes", length = 2000)
    private String notes;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;

    // 默认构造函数
    public CollectionActivity() {}

    // 构造函数
    public CollectionActivity(CollectionTask collectionTask, CollectionActivityType activityType, 
                             String performedBy, String description) {
        this.collectionTask = collectionTask;
        this.activityType = activityType;
        this.activityDate = LocalDateTime.now();
        this.performedBy = performedBy;
        this.description = description;
    }

    /**
     * 记录成功的催收活动
     */
    public void recordSuccess(String result, String customerResponse) {
        this.isSuccessful = true;
        this.result = result;
        this.customerResponse = customerResponse;
    }

    /**
     * 记录失败的催收活动
     */
    public void recordFailure(String result, String reason) {
        this.isSuccessful = false;
        this.result = result;
        this.notes = reason;
    }

    /**
     * 设置下次跟进时间
     */
    public void scheduleNextFollowUp(LocalDateTime nextDate) {
        this.nextFollowUpDate = nextDate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CollectionTask getCollectionTask() {
        return collectionTask;
    }

    public void setCollectionTask(CollectionTask collectionTask) {
        this.collectionTask = collectionTask;
    }

    public CollectionActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(CollectionActivityType activityType) {
        this.activityType = activityType;
    }

    public LocalDateTime getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDateTime activityDate) {
        this.activityDate = activityDate;
    }

    public String getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(String performedBy) {
        this.performedBy = performedBy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getCustomerResponse() {
        return customerResponse;
    }

    public void setCustomerResponse(String customerResponse) {
        this.customerResponse = customerResponse;
    }

    public LocalDateTime getNextFollowUpDate() {
        return nextFollowUpDate;
    }

    public void setNextFollowUpDate(LocalDateTime nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }

    public String getContactMethod() {
        return contactMethod;
    }

    public void setContactMethod(String contactMethod) {
        this.contactMethod = contactMethod;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Boolean getIsSuccessful() {
        return isSuccessful;
    }

    public void setIsSuccessful(Boolean isSuccessful) {
        this.isSuccessful = isSuccessful;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}