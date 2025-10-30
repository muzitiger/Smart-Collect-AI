package com.ai.collection.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 恢复催收任务请求DTO
 */
@Schema(description = "恢复催收任务请求")
public class ResumeCollectionTaskRequest {

    @Schema(description = "操作人ID", required = true)
    @NotBlank(message = "操作人ID不能为空")
    private String operatorId;

    // 默认构造函数
    public ResumeCollectionTaskRequest() {}

    // 构造函数
    public ResumeCollectionTaskRequest(String operatorId) {
        this.operatorId = operatorId;
    }

    // Getters and Setters
    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }
}