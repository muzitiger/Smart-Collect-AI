package com.ai.collection.common.entity;

import com.ai.collection.common.enums.WhitelistType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 白名单状态实体类
 */
@Entity
@Table(name = "whitelist_status")
public class WhitelistStatus {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @ElementCollection(targetClass = WhitelistType.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "whitelist_exemptions", joinColumns = @JoinColumn(name = "whitelist_id"))
    @Column(name = "exemption_type")
    private Set<WhitelistType> exemptionTypes = new HashSet<>();
    
    @Column(name = "approval_document", length = 500)
    private String approvalDocument;
    
    @Column(name = "reason", length = 1000)
    private String reason;
    
    @Column(name = "approved_by", length = 50)
    private String approvedBy;
    
    @Column(name = "approval_date")
    private LocalDate approvalDate;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 默认构造函数
    public WhitelistStatus() {}

    // 构造函数
    public WhitelistStatus(Customer customer, LocalDate startDate, LocalDate endDate, 
                          Set<WhitelistType> exemptionTypes, String reason, String approvedBy) {
        this.customer = customer;
        this.startDate = startDate;
        this.endDate = endDate;
        this.exemptionTypes = exemptionTypes;
        this.reason = reason;
        this.approvedBy = approvedBy;
        this.approvalDate = LocalDate.now();
        this.isActive = true;
    }

    /**
     * 检查白名单是否有效
     */
    public boolean isActive() {
        if (!isActive) return false;
        
        LocalDate now = LocalDate.now();
        if (startDate != null && now.isBefore(startDate)) return false;
        if (endDate != null && now.isAfter(endDate)) return false;
        
        return true;
    }

    /**
     * 检查是否有特定类型的豁免
     */
    public boolean hasExemption(WhitelistType exemptionType) {
        return isActive() && exemptionTypes.contains(exemptionType);
    }

    /**
     * 添加豁免类型
     */
    public void addExemption(WhitelistType exemptionType) {
        this.exemptionTypes.add(exemptionType);
    }

    /**
     * 移除豁免类型
     */
    public void removeExemption(WhitelistType exemptionType) {
        this.exemptionTypes.remove(exemptionType);
    }

    /**
     * 停用白名单
     */
    public void deactivate() {
        this.isActive = false;
        this.endDate = LocalDate.now();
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Set<WhitelistType> getExemptionTypes() {
        return exemptionTypes;
    }

    public void setExemptionTypes(Set<WhitelistType> exemptionTypes) {
        this.exemptionTypes = exemptionTypes;
    }

    public String getApprovalDocument() {
        return approvalDocument;
    }

    public void setApprovalDocument(String approvalDocument) {
        this.approvalDocument = approvalDocument;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDate getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDate approvalDate) {
        this.approvalDate = approvalDate;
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