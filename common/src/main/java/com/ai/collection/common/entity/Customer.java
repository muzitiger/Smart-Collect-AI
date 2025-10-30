package com.ai.collection.common.entity;

import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 客户实体类 - 聚合根
 */
@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customer_code", columnList = "customer_code"),
    @Index(name = "idx_credit_level", columnList = "credit_level"),
    @Index(name = "idx_customer_type", columnList = "customer_type")
})
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "客户编码不能为空")
    @Size(max = 50, message = "客户编码长度不能超过50个字符")
    @Column(name = "customer_code", nullable = false, unique = true, length = 50)
    private String customerCode;
    
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 200, message = "客户名称长度不能超过200个字符")
    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;
    
    @NotNull(message = "客户类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false)
    private CustomerType customerType;
    
    @NotNull(message = "信用等级不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "credit_level", nullable = false)
    private CreditLevel creditLevel;
    
    @Column(name = "credit_score")
    private Integer creditScore;
    
    @Column(name = "payment_term_days")
    private Integer paymentTermDays;
    
    @Column(name = "annual_purchase_amount", precision = 15, scale = 2)
    private BigDecimal annualPurchaseAmount;
    
    @Column(name = "cooperation_start_date")
    private LocalDate cooperationStartDate;
    
    @Column(name = "contact_person", length = 100)
    private String contactPerson;
    
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    @Column(name = "contact_email", length = 100)
    private String contactEmail;
    
    // 通知用的手机号和邮箱（可能与联系人不同）
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Column(name = "company_address", length = 500)
    private String companyAddress;
    
    @Column(name = "business_license", length = 50)
    private String businessLicense;
    
    @Column(name = "tax_number", length = 50)
    private String taxNumber;
    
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
    
    // 白名单状态 (一对一关系)
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private WhitelistStatus whitelistStatus;
    
    // 质保金记录 (一对多关系)
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<QualityDeposit> qualityDeposits = new ArrayList<>();
    
    // 信用历史记录 (一对多关系)
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CreditHistory> creditHistory = new ArrayList<>();
    
    // 信用分记录 (一对多关系)
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CreditScore> creditScores = new ArrayList<>();

    // 默认构造函数
    public Customer() {}

    // 构造函数
    public Customer(String customerCode, String customerName, CustomerType customerType) {
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.customerType = customerType;
        this.creditLevel = CreditLevel.E; // 新客户默认E级
        this.creditScore = 30; // 默认30分
        this.paymentTermDays = 0; // 默认款到发货
        this.isActive = true;
    }

    /**
     * 更新信用等级和付款条件
     */
    public void updateCreditLevel(CreditLevel newLevel) {
        this.creditLevel = newLevel;
        this.paymentTermDays = newLevel.getPaymentTermDays();
    }

    /**
     * 更新信用分
     */
    public void updateCreditScore(Integer newScore) {
        this.creditScore = newScore;
        // 根据信用分自动调整等级
        CreditLevel newLevel = CreditLevel.fromScore(newScore);
        if (newLevel != this.creditLevel) {
            updateCreditLevel(newLevel);
        }
    }

    /**
     * 检查是否为白名单客户
     */
    public boolean isWhitelisted() {
        return whitelistStatus != null && whitelistStatus.isActive();
    }

    /**
     * 检查是否有有效的质保金
     */
    public boolean hasActiveQualityDeposit() {
        return qualityDeposits.stream()
                .anyMatch(QualityDeposit::isActive);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public CreditLevel getCreditLevel() {
        return creditLevel;
    }

    public void setCreditLevel(CreditLevel creditLevel) {
        this.creditLevel = creditLevel;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public Integer getPaymentTermDays() {
        return paymentTermDays;
    }

    public void setPaymentTermDays(Integer paymentTermDays) {
        this.paymentTermDays = paymentTermDays;
    }

    public BigDecimal getAnnualPurchaseAmount() {
        return annualPurchaseAmount;
    }

    public void setAnnualPurchaseAmount(BigDecimal annualPurchaseAmount) {
        this.annualPurchaseAmount = annualPurchaseAmount;
    }

    public LocalDate getCooperationStartDate() {
        return cooperationStartDate;
    }

    public void setCooperationStartDate(LocalDate cooperationStartDate) {
        this.cooperationStartDate = cooperationStartDate;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getBusinessLicense() {
        return businessLicense;
    }

    public void setBusinessLicense(String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public String getTaxNumber() {
        return taxNumber;
    }

    public void setTaxNumber(String taxNumber) {
        this.taxNumber = taxNumber;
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

    public WhitelistStatus getWhitelistStatus() {
        return whitelistStatus;
    }

    public void setWhitelistStatus(WhitelistStatus whitelistStatus) {
        this.whitelistStatus = whitelistStatus;
        if (whitelistStatus != null) {
            whitelistStatus.setCustomer(this);
        }
    }

    public List<QualityDeposit> getQualityDeposits() {
        return qualityDeposits;
    }

    public void setQualityDeposits(List<QualityDeposit> qualityDeposits) {
        this.qualityDeposits = qualityDeposits;
    }

    public List<CreditHistory> getCreditHistory() {
        return creditHistory;
    }

    public void setCreditHistory(List<CreditHistory> creditHistory) {
        this.creditHistory = creditHistory;
    }

    public List<CreditScore> getCreditScores() {
        return creditScores;
    }

    public void setCreditScores(List<CreditScore> creditScores) {
        this.creditScores = creditScores;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 获取当前有效的信用分记录
     */
    public CreditScore getCurrentCreditScore() {
        return creditScores.stream()
                .filter(CreditScore::isCurrentScore)
                .findFirst()
                .orElse(null);
    }

    /**
     * 添加新的信用分记录
     */
    public void addCreditScore(CreditScore creditScore) {
        creditScores.add(creditScore);
        creditScore.setCustomer(this);
    }
}