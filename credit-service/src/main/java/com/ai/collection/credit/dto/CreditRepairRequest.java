package com.ai.collection.credit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 信用修复请求DTO
 */
public class CreditRepairRequest {

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotNull(message = "修复类型不能为空")
    private RepairType repairType;

    @NotBlank(message = "修复原因不能为空")
    @Size(max = 500, message = "修复原因长度不能超过500个字符")
    private String repairReason;

    @NotBlank(message = "操作员ID不能为空")
    private String operatorId;

    private List<String> supportingDocuments;

    private String remarks;

    /**
     * 信用修复类型枚举
     */
    public enum RepairType {
        PAYMENT_IMPROVEMENT("付款行为改善"),
        BUSINESS_GROWTH("业务规模增长"),
        EXTERNAL_GUARANTEE("外部担保增信");

        private final String description;

        RepairType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 默认构造函数
    public CreditRepairRequest() {}

    // 构造函数
    public CreditRepairRequest(Long customerId, RepairType repairType, String repairReason, String operatorId) {
        this.customerId = customerId;
        this.repairType = repairType;
        this.repairReason = repairReason;
        this.operatorId = operatorId;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public RepairType getRepairType() {
        return repairType;
    }

    public void setRepairType(RepairType repairType) {
        this.repairType = repairType;
    }

    public String getRepairReason() {
        return repairReason;
    }

    public void setRepairReason(String repairReason) {
        this.repairReason = repairReason;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public List<String> getSupportingDocuments() {
        return supportingDocuments;
    }

    public void setSupportingDocuments(List<String> supportingDocuments) {
        this.supportingDocuments = supportingDocuments;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    @Override
    public String toString() {
        return "CreditRepairRequest{" +
                "customerId=" + customerId +
                ", repairType=" + repairType +
                ", repairReason='" + repairReason + '\'' +
                ", operatorId='" + operatorId + '\'' +
                ", supportingDocuments=" + supportingDocuments +
                ", remarks='" + remarks + '\'' +
                '}';
    }
}