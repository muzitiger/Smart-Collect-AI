package com.ai.collection.common.entity;

import com.ai.collection.common.enums.CreditLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 信用历史记录实体类
 */
@Entity
@Table(name = "credit_history", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_change_date", columnList = "change_date"),
    @Index(name = "idx_change_type", columnList = "change_type")
})
public class CreditHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @Column(name = "old_credit_score")
    private Integer oldCreditScore;
    
    @Column(name = "new_credit_score")
    private Integer newCreditScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "old_credit_level")
    private CreditLevel oldCreditLevel;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "new_credit_level")
    private CreditLevel newCreditLevel;
    
    @NotNull(message = "变更类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false)
    private CreditChangeType changeType;
    
    @Column(name = "change_reason", length = 500)
    private String changeReason;
    
    @Embedded
    private CreditScoreCalculation calculationDetails;
    
    @CreationTimestamp
    @Column(name = "change_date", nullable = false, updatable = false)
    private LocalDateTime changeDate;
    
    @Column(name = "changed_by", length = 50)
    private String changedBy;
    
    @Column(name = "remarks", length = 1000)
    private String remarks;

    // 默认构造函数
    public CreditHistory() {}

    // 构造函数
    public CreditHistory(Customer customer, Integer oldCreditScore, Integer newCreditScore,
                        CreditLevel oldCreditLevel, CreditLevel newCreditLevel,
                        CreditChangeType changeType, String changeReason, String changedBy) {
        this.customer = customer;
        this.oldCreditScore = oldCreditScore;
        this.newCreditScore = newCreditScore;
        this.oldCreditLevel = oldCreditLevel;
        this.newCreditLevel = newCreditLevel;
        this.changeType = changeType;
        this.changeReason = changeReason;
        this.changedBy = changedBy;
        this.changeDate = LocalDateTime.now();
    }

    /**
     * 信用变更类型枚举
     */
    public enum CreditChangeType {
        AUTOMATIC_CALCULATION("自动计算"),
        MANUAL_ADJUSTMENT("人工调整"),
        SYSTEM_INITIALIZATION("系统初始化"),
        WHITELIST_EXEMPTION("白名单豁免"),
        RISK_WARNING("风险预警"),
        PAYMENT_BEHAVIOR("付款行为"),
        EXTERNAL_DATA_UPDATE("外部数据更新");

        private final String description;

        CreditChangeType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取信用分变化量
     */
    public Integer getScoreChange() {
        if (oldCreditScore == null || newCreditScore == null) {
            return null;
        }
        return newCreditScore - oldCreditScore;
    }

    /**
     * 检查是否为等级变更
     */
    public boolean isLevelChanged() {
        return oldCreditLevel != newCreditLevel;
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

    public Integer getOldCreditScore() {
        return oldCreditScore;
    }

    public void setOldCreditScore(Integer oldCreditScore) {
        this.oldCreditScore = oldCreditScore;
    }

    public Integer getNewCreditScore() {
        return newCreditScore;
    }

    public void setNewCreditScore(Integer newCreditScore) {
        this.newCreditScore = newCreditScore;
    }

    public CreditLevel getOldCreditLevel() {
        return oldCreditLevel;
    }

    public void setOldCreditLevel(CreditLevel oldCreditLevel) {
        this.oldCreditLevel = oldCreditLevel;
    }

    public CreditLevel getNewCreditLevel() {
        return newCreditLevel;
    }

    public void setNewCreditLevel(CreditLevel newCreditLevel) {
        this.newCreditLevel = newCreditLevel;
    }

    public CreditChangeType getChangeType() {
        return changeType;
    }

    public void setChangeType(CreditChangeType changeType) {
        this.changeType = changeType;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public CreditScoreCalculation getCalculationDetails() {
        return calculationDetails;
    }

    public void setCalculationDetails(CreditScoreCalculation calculationDetails) {
        this.calculationDetails = calculationDetails;
    }

    public LocalDateTime getChangeDate() {
        return changeDate;
    }

    public void setChangeDate(LocalDateTime changeDate) {
        this.changeDate = changeDate;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}