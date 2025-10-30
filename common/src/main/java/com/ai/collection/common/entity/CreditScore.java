package com.ai.collection.common.entity;

import com.ai.collection.common.enums.CreditLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 信用分实体类
 */
@Entity
@Table(name = "credit_scores", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_score", columnList = "score"),
    @Index(name = "idx_calculated_at", columnList = "calculated_at")
})
public class CreditScore {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "客户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @NotNull(message = "信用分不能为空")
    @Column(name = "score", nullable = false)
    private Integer score;
    
    @NotNull(message = "信用等级不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "credit_level", nullable = false)
    private CreditLevel creditLevel;
    
    @Embedded
    private CreditScoreCalculation calculationDetails;
    
    @Column(name = "is_current")
    private Boolean isCurrent = true;
    
    @CreationTimestamp
    @Column(name = "calculated_at", nullable = false, updatable = false)
    private LocalDateTime calculatedAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "calculated_by", length = 50)
    private String calculatedBy;
    
    @Column(name = "remarks", length = 1000)
    private String remarks;

    // 默认构造函数
    public CreditScore() {}

    // 构造函数
    public CreditScore(Customer customer, Integer score, CreditScoreCalculation calculationDetails, String calculatedBy) {
        this.customer = customer;
        this.score = score;
        this.creditLevel = CreditLevel.fromScore(score);
        this.calculationDetails = calculationDetails;
        this.calculatedBy = calculatedBy;
        this.isCurrent = true;
        this.calculatedAt = LocalDateTime.now();
    }

    /**
     * 更新信用分
     */
    public void updateScore(Integer newScore, CreditScoreCalculation newCalculationDetails, String updatedBy) {
        this.score = newScore;
        this.creditLevel = CreditLevel.fromScore(newScore);
        this.calculationDetails = newCalculationDetails;
        this.calculatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 标记为非当前版本
     */
    public void markAsNotCurrent() {
        this.isCurrent = false;
    }

    /**
     * 检查是否为当前有效的信用分
     */
    public boolean isCurrentScore() {
        return Boolean.TRUE.equals(isCurrent);
    }

    /**
     * 获取信用分等级描述
     */
    public String getCreditLevelDescription() {
        return creditLevel != null ? creditLevel.getDescription() : null;
    }

    /**
     * 获取付款条件天数
     */
    public Integer getPaymentTermDays() {
        return creditLevel != null ? creditLevel.getPaymentTermDays() : 0;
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

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
        if (score != null) {
            this.creditLevel = CreditLevel.fromScore(score);
        }
    }

    public CreditLevel getCreditLevel() {
        return creditLevel;
    }

    public void setCreditLevel(CreditLevel creditLevel) {
        this.creditLevel = creditLevel;
    }

    public CreditScoreCalculation getCalculationDetails() {
        return calculationDetails;
    }

    public void setCalculationDetails(CreditScoreCalculation calculationDetails) {
        this.calculationDetails = calculationDetails;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCalculatedBy() {
        return calculatedBy;
    }

    public void setCalculatedBy(String calculatedBy) {
        this.calculatedBy = calculatedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}