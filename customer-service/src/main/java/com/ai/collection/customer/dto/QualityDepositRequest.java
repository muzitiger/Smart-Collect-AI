package com.ai.collection.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 质保金请求DTO
 */
public class QualityDepositRequest {
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    @NotNull(message = "质保金金额不能为空")
    @Positive(message = "质保金金额必须大于0")
    private BigDecimal depositAmount;
    
    @NotBlank(message = "合同号不能为空")
    @Size(max = 100, message = "合同号长度不能超过100个字符")
    private String contractNumber;
    
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称长度不能超过200个字符")
    private String projectName;
    
    @NotNull(message = "质保金到期日不能为空")
    private LocalDate dueDate;
    
    private LocalDate depositDate;
    
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remarks;
    
    @Size(max = 50, message = "创建人长度不能超过50个字符")
    private String createdBy;

    // 默认构造函数
    public QualityDepositRequest() {}

    // 构造函数
    public QualityDepositRequest(Long customerId, BigDecimal depositAmount, String contractNumber,
                               String projectName, LocalDate dueDate) {
        this.customerId = customerId;
        this.depositAmount = depositAmount;
        this.contractNumber = contractNumber;
        this.projectName = projectName;
        this.dueDate = dueDate;
        this.depositDate = LocalDate.now();
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getDepositDate() {
        return depositDate;
    }

    public void setDepositDate(LocalDate depositDate) {
        this.depositDate = depositDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}