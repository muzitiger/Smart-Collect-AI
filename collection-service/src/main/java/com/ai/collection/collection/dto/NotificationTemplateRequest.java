package com.ai.collection.collection.dto;

import com.ai.collection.common.enums.CollectionStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 通知模板请求DTO
 */
public class NotificationTemplateRequest {
    
    @NotBlank(message = "模板名称不能为空")
    private String templateName;
    
    @NotNull(message = "催收阶段不能为空")
    private CollectionStage collectionStage;
    
    @NotBlank(message = "通知类型不能为空")
    private String notificationType; // SMS, EMAIL
    
    @NotBlank(message = "模板内容不能为空")
    private String templateContent;
    
    private String subject; // 邮件主题，短信可为空
    
    private boolean active = true;
    
    // Constructors
    public NotificationTemplateRequest() {}
    
    public NotificationTemplateRequest(String templateName, CollectionStage collectionStage, 
                                     String notificationType, String templateContent) {
        this.templateName = templateName;
        this.collectionStage = collectionStage;
        this.notificationType = notificationType;
        this.templateContent = templateContent;
    }
    
    // Getters and Setters
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public CollectionStage getCollectionStage() {
        return collectionStage;
    }
    
    public void setCollectionStage(CollectionStage collectionStage) {
        this.collectionStage = collectionStage;
    }
    
    public String getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
    
    public String getTemplateContent() {
        return templateContent;
    }
    
    public void setTemplateContent(String templateContent) {
        this.templateContent = templateContent;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
}