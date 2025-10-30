package com.ai.collection.common.event;

/**
 * AI服务调用事件
 */
public class AIServiceCallEvent {
    private final String serviceName;
    private final String modelName;
    private final String status;
    private final long responseTime;
    private final String errorType;

    public AIServiceCallEvent(String serviceName, String modelName, String status, long responseTime) {
        this(serviceName, modelName, status, responseTime, null);
    }

    public AIServiceCallEvent(String serviceName, String modelName, String status, long responseTime, String errorType) {
        this.serviceName = serviceName;
        this.modelName = modelName;
        this.status = status;
        this.responseTime = responseTime;
        this.errorType = errorType;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getModelName() {
        return modelName;
    }

    public String getStatus() {
        return status;
    }

    public long getResponseTime() {
        return responseTime;
    }

    public String getErrorType() {
        return errorType;
    }
}