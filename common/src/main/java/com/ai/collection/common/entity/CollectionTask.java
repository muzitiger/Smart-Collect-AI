package com.ai.collection.common.entity;

import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 催收任务实体类 - 聚合根
 */
@Entity
@Table(name = "collection_tasks", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_overdue_account_id", columnList = "overdue_account_id"),
    @Index(name = "idx_stage", columnList = "stage"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_next_action_date", columnList = "next_action_date"),
    @Index(name = "idx_assigned_to", columnList = "assigned_to")
})
public class CollectionTask {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "客户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @NotNull(message = "逾期账户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "overdue_account_id", nullable = false)
    private OverdueAccount overdueAccount;
    
    @NotNull(message = "逾期金额不能为空")
    @Column(name = "overdue_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal overdueAmount;
    
    @NotNull(message = "逾期天数不能为空")
    @Column(name = "overdue_days", nullable = false)
    private Integer overdueDays;
    
    @NotNull(message = "催收阶段不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false)
    private CollectionStage stage;
    
    @NotNull(message = "催收状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CollectionStatus status;
    
    @Column(name = "next_action_date")
    private LocalDateTime nextActionDate;
    
    @Column(name = "assigned_to", length = 100)
    private String assignedTo;
    
    @Column(name = "priority")
    private Integer priority = 1; // 1-低, 2-中, 3-高, 4-紧急
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "notes", length = 2000)
    private String notes;
    
    @Column(name = "pause_reason", length = 500)
    private String pauseReason;
    
    @Column(name = "pause_until")
    private LocalDateTime pauseUntil;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    @Column(name = "updated_by", length = 50)
    private String updatedBy;
    
    // 催收活动记录 (一对多关系)
    @OneToMany(mappedBy = "collectionTask", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CollectionActivity> activities = new ArrayList<>();

    // 默认构造函数
    public CollectionTask() {}

    // 构造函数
    public CollectionTask(Customer customer, OverdueAccount overdueAccount, 
                         CollectionStage stage, String assignedTo) {
        this.customer = customer;
        this.overdueAccount = overdueAccount;
        this.overdueAmount = overdueAccount.getEffectiveOverdueAmount();
        this.overdueDays = overdueAccount.getOverdueDays();
        this.stage = stage;
        this.status = CollectionStatus.PENDING;
        this.assignedTo = assignedTo;
        this.isActive = true;
        calculateNextActionDate();
        calculatePriority();
    }

    /**
     * 计算下次行动时间
     */
    public void calculateNextActionDate() {
        LocalDateTime now = LocalDateTime.now();
        
        switch (stage) {
            case SALES_FOLLOW_UP:
                // 销售协同：每日跟进
                this.nextActionDate = now.plusDays(1);
                break;
            case AUTOMATED_NOTIFICATION:
                // 自动通知：每3天一次
                this.nextActionDate = now.plusDays(3);
                break;
            case AI_VOICE_CALL:
                // AI外呼：每周一次
                this.nextActionDate = now.plusDays(7);
                break;
            case LEGAL_ESCALATION:
                // 法务升级：3个工作日内处理
                this.nextActionDate = now.plusDays(3);
                break;
            default:
                this.nextActionDate = now.plusDays(1);
        }
    }

    /**
     * 计算优先级
     */
    public void calculatePriority() {
        // 根据逾期金额和天数计算优先级
        BigDecimal amount = this.overdueAmount;
        int days = this.overdueDays;
        
        if (amount.compareTo(new BigDecimal("100000")) >= 0 || days > 90) {
            this.priority = 4; // 紧急
        } else if (amount.compareTo(new BigDecimal("50000")) >= 0 || days > 60) {
            this.priority = 3; // 高
        } else if (amount.compareTo(new BigDecimal("10000")) >= 0 || days > 30) {
            this.priority = 2; // 中
        } else {
            this.priority = 1; // 低
        }
    }

    /**
     * 暂停催收
     */
    public void pause(String reason, LocalDateTime pauseUntil) {
        this.status = CollectionStatus.PAUSED;
        this.pauseReason = reason;
        this.pauseUntil = pauseUntil;
    }

    /**
     * 恢复催收
     */
    public void resume() {
        this.status = CollectionStatus.PENDING;
        this.pauseReason = null;
        this.pauseUntil = null;
        calculateNextActionDate();
    }

    /**
     * 升级到下一阶段
     */
    public void escalateToNextStage() {
        switch (this.stage) {
            case SALES_FOLLOW_UP:
                this.stage = CollectionStage.AUTOMATED_NOTIFICATION;
                break;
            case AUTOMATED_NOTIFICATION:
                this.stage = CollectionStage.AI_VOICE_CALL;
                break;
            case AI_VOICE_CALL:
                this.stage = CollectionStage.LEGAL_ESCALATION;
                break;
            case LEGAL_ESCALATION:
                // 已经是最高级别，标记为升级状态
                this.status = CollectionStatus.ESCALATED;
                break;
        }
        calculateNextActionDate();
        calculatePriority();
    }

    /**
     * 完成催收任务
     */
    public void complete() {
        this.status = CollectionStatus.COMPLETED;
        this.isActive = false;
    }

    /**
     * 检查是否需要执行
     */
    public boolean needsAction() {
        if (!isActive || status == CollectionStatus.COMPLETED || status == CollectionStatus.ESCALATED) {
            return false;
        }
        
        if (status == CollectionStatus.PAUSED) {
            return pauseUntil != null && LocalDateTime.now().isAfter(pauseUntil);
        }
        
        return nextActionDate != null && LocalDateTime.now().isAfter(nextActionDate);
    }

    /**
     * 添加催收活动
     */
    public void addActivity(CollectionActivity activity) {
        activities.add(activity);
        activity.setCollectionTask(this);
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

    public OverdueAccount getOverdueAccount() {
        return overdueAccount;
    }

    public void setOverdueAccount(OverdueAccount overdueAccount) {
        this.overdueAccount = overdueAccount;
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

    public CollectionStage getStage() {
        return stage;
    }

    public void setStage(CollectionStage stage) {
        this.stage = stage;
    }

    public CollectionStatus getStatus() {
        return status;
    }

    public void setStatus(CollectionStatus status) {
        this.status = status;
    }

    public LocalDateTime getNextActionDate() {
        return nextActionDate;
    }

    public void setNextActionDate(LocalDateTime nextActionDate) {
        this.nextActionDate = nextActionDate;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPauseReason() {
        return pauseReason;
    }

    public void setPauseReason(String pauseReason) {
        this.pauseReason = pauseReason;
    }

    public LocalDateTime getPauseUntil() {
        return pauseUntil;
    }

    public void setPauseUntil(LocalDateTime pauseUntil) {
        this.pauseUntil = pauseUntil;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public List<CollectionActivity> getActivities() {
        return activities;
    }

    public void setActivities(List<CollectionActivity> activities) {
        this.activities = activities;
    }
}