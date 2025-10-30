package com.ai.collection.collection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * 销售跟进请求DTO
 */
public class SalesFollowUpRequest {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotBlank(message = "跟进结果不能为空")
    @Size(max = 1000, message = "跟进结果不能超过1000个字符")
    private String followUpResult;

    @NotBlank(message = "销售代表ID不能为空")
    private String salesRepId;

    @Size(max = 2000, message = "备注不能超过2000个字符")
    private String notes;

    private LocalDateTime nextFollowUpDate;

    private Boolean isResolved;

    private String customerResponse;

    // 默认构造函数
    public SalesFollowUpRequest() {}

    // 构造函数
    public SalesFollowUpRequest(Long taskId, String followUpResult, String salesRepId) {
        this.taskId = taskId;
        this.followUpResult = followUpResult;
        this.salesRepId = salesRepId;
        this.isResolved = false;
    }

    // Getters and Setters
    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getFollowUpResult() {
        return followUpResult;
    }

    public void setFollowUpResult(String followUpResult) {
        this.followUpResult = followUpResult;
    }

    public String getSalesRepId() {
        return salesRepId;
    }

    public void setSalesRepId(String salesRepId) {
        this.salesRepId = salesRepId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getNextFollowUpDate() {
        return nextFollowUpDate;
    }

    public void setNextFollowUpDate(LocalDateTime nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }

    public Boolean getIsResolved() {
        return isResolved;
    }

    public void setIsResolved(Boolean isResolved) {
        this.isResolved = isResolved;
    }

    public String getCustomerResponse() {
        return customerResponse;
    }

    public void setCustomerResponse(String customerResponse) {
        this.customerResponse = customerResponse;
    }
}