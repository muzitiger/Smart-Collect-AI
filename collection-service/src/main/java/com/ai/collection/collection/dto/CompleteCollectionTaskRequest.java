package com.ai.collection.collection.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 完成催收任务请求DTO
 */
@Schema(description = "完成催收任务请求")
public class CompleteCollectionTaskRequest {

    @Schema(description = "完成结果", required = true)
    @NotBlank(message = "完成结果不能为空")
    private String result;

    @Schema(description = "操作人ID", required = true)
    @NotBlank(message = "操作人ID不能为空")
    private String operatorId;

    // 默认构造函数
    public CompleteCollectionTaskRequest() {}

    // 构造函数
    public CompleteCollectionTaskRequest(String result, String operatorId) {
        this.result = result;
        this.operatorId = operatorId;
    }

    // Getters and Setters
    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }
}