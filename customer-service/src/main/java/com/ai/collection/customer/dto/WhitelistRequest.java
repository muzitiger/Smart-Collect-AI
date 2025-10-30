package com.ai.collection.customer.dto;

import com.ai.collection.common.enums.WhitelistType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

/**
 * 白名单申请请求DTO
 */
public class WhitelistRequest {
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    @NotEmpty(message = "豁免类型不能为空")
    private Set<WhitelistType> exemptionTypes;
    
    @NotBlank(message = "申请原因不能为空")
    @Size(max = 1000, message = "申请原因长度不能超过1000个字符")
    private String reason;
    
    @Size(max = 500, message = "审批文档路径长度不能超过500个字符")
    private String approvalDocument;
    
    @NotBlank(message = "审批人不能为空")
    @Size(max = 50, message = "审批人长度不能超过50个字符")
    private String approvedBy;

    // 默认构造函数
    public WhitelistRequest() {}

    // 构造函数
    public WhitelistRequest(Long customerId, LocalDate startDate, LocalDate endDate, 
                           Set<WhitelistType> exemptionTypes, String reason, String approvedBy) {
        this.customerId = customerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.exemptionTypes = exemptionTypes;
        this.reason = reason;
        this.approvedBy = approvedBy;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getApprovalDocument() {
        return approvalDocument;
    }

    public void setApprovalDocument(String approvalDocument) {
        this.approvalDocument = approvalDocument;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
}