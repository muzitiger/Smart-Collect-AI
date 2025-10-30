package com.ai.collection.collection.dto;

import java.time.LocalDateTime;

/**
 * 分期方案推荐响应
 */
public class InstallmentPlanResponse {

    private String planId;
    private String planDetails;
    private String riskAssessment;
    private LocalDateTime generatedAt;
    private boolean success;
    private String message;

    public InstallmentPlanResponse() {
        this.generatedAt = LocalDateTime.now();
    }

    public InstallmentPlanResponse(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }

    public static InstallmentPlanResponse success(String planDetails) {
        InstallmentPlanResponse response = new InstallmentPlanResponse(true, "分期方案生成成功");
        response.planDetails = planDetails;
        response.planId = "PLAN_" + System.currentTimeMillis();
        return response;
    }

    public static InstallmentPlanResponse failed(String message) {
        return new InstallmentPlanResponse(false, message);
    }

    public String getPlanId() {
        return planId;
    }

    public void setPlanId(String planId) {
        this.planId = planId;
    }

    public String getPlanDetails() {
        return planDetails;
    }

    public void setPlanDetails(String planDetails) {
        this.planDetails = planDetails;
    }

    public String getRiskAssessment() {
        return riskAssessment;
    }

    public void setRiskAssessment(String riskAssessment) {
        this.riskAssessment = riskAssessment;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}