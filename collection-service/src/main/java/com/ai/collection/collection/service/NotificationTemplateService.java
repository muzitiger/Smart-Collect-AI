package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.NotificationTemplateRequest;
import com.ai.collection.collection.repository.NotificationTemplateRepository;
import com.ai.collection.common.entity.NotificationTemplate;
import com.ai.collection.common.enums.CollectionStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通知模板管理服务
 */
@Service
@Transactional
public class NotificationTemplateService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationTemplateService.class);
    
    @Autowired
    private NotificationTemplateRepository templateRepository;
    
    /**
     * 创建通知模板
     */
    public NotificationTemplate createTemplate(NotificationTemplateRequest request) {
        logger.info("创建通知模板: {}", request.getTemplateName());
        
        // 检查模板名称是否已存在
        if (templateRepository.existsByTemplateNameAndActiveTrue(request.getTemplateName())) {
            throw new IllegalArgumentException("模板名称已存在: " + request.getTemplateName());
        }
        
        // 验证模板内容
        validateTemplateContent(request.getTemplateContent());
        
        NotificationTemplate template = new NotificationTemplate();
        template.setTemplateName(request.getTemplateName());
        template.setCollectionStage(request.getCollectionStage());
        template.setNotificationType(request.getNotificationType());
        template.setTemplateContent(request.getTemplateContent());
        template.setSubject(request.getSubject());
        template.setActive(request.isActive());
        
        NotificationTemplate saved = templateRepository.save(template);
        logger.info("通知模板创建成功，ID: {}", saved.getId());
        
        return saved;
    }
    
    /**
     * 更新通知模板
     */
    public NotificationTemplate updateTemplate(Long templateId, NotificationTemplateRequest request) {
        logger.info("更新通知模板，ID: {}", templateId);
        
        NotificationTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new IllegalArgumentException("模板不存在，ID: " + templateId));
        
        // 如果模板名称发生变化，检查新名称是否已存在
        if (!template.getTemplateName().equals(request.getTemplateName()) &&
            templateRepository.existsByTemplateNameAndActiveTrue(request.getTemplateName())) {
            throw new IllegalArgumentException("模板名称已存在: " + request.getTemplateName());
        }
        
        // 验证模板内容
        validateTemplateContent(request.getTemplateContent());
        
        template.setTemplateName(request.getTemplateName());
        template.setCollectionStage(request.getCollectionStage());
        template.setNotificationType(request.getNotificationType());
        template.setTemplateContent(request.getTemplateContent());
        template.setSubject(request.getSubject());
        template.setActive(request.isActive());
        
        NotificationTemplate updated = templateRepository.save(template);
        logger.info("通知模板更新成功，ID: {}", updated.getId());
        
        return updated;
    }
    
    /**
     * 根据催收阶段和通知类型获取模板
     */
    public Optional<NotificationTemplate> getTemplateByStageAndType(CollectionStage stage, String notificationType) {
        List<NotificationTemplate> templates = templateRepository.findActiveTemplatesByStageAndType(stage, notificationType);
        return templates.isEmpty() ? Optional.empty() : Optional.of(templates.get(0));
    }
    
    /**
     * 根据模板名称获取模板
     */
    public Optional<NotificationTemplate> getTemplateByName(String templateName) {
        return templateRepository.findByTemplateNameAndActiveTrue(templateName);
    }
    
    /**
     * 获取所有活跃模板
     */
    public List<NotificationTemplate> getAllActiveTemplates() {
        return templateRepository.findByActiveTrue();
    }
    
    /**
     * 根据催收阶段获取模板
     */
    public List<NotificationTemplate> getTemplatesByStage(CollectionStage stage) {
        return templateRepository.findByCollectionStageAndActiveTrue(stage);
    }
    
    /**
     * 停用模板
     */
    public void deactivateTemplate(Long templateId) {
        logger.info("停用通知模板，ID: {}", templateId);
        
        NotificationTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new IllegalArgumentException("模板不存在，ID: " + templateId));
        
        template.setActive(false);
        templateRepository.save(template);
        
        logger.info("通知模板已停用，ID: {}", templateId);
    }
    
    /**
     * 渲染模板内容
     */
    public String renderTemplate(NotificationTemplate template, String customerName, 
                               String overdueAmount, String overdueDays, String orderNumbers) {
        String content = template.getTemplateContent();
        
        // 替换模板变量
        content = content.replace("{{customerName}}", customerName != null ? customerName : "");
        content = content.replace("{{overdueAmount}}", overdueAmount != null ? overdueAmount : "");
        content = content.replace("{{overdueDays}}", overdueDays != null ? overdueDays : "");
        content = content.replace("{{orderNumbers}}", orderNumbers != null ? orderNumbers : "");
        
        return content;
    }
    
    /**
     * 验证模板内容格式
     */
    private void validateTemplateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("模板内容不能为空");
        }
        
        // 检查模板变量格式
        Pattern pattern = Pattern.compile("\\{\\{([^}]+)\\}\\}");
        Matcher matcher = pattern.matcher(content);
        
        while (matcher.find()) {
            String variable = matcher.group(1);
            if (!isValidTemplateVariable(variable)) {
                throw new IllegalArgumentException("无效的模板变量: " + variable);
            }
        }
    }
    
    /**
     * 检查是否为有效的模板变量
     */
    private boolean isValidTemplateVariable(String variable) {
        return "customerName".equals(variable) || 
               "overdueAmount".equals(variable) || 
               "overdueDays".equals(variable) || 
               "orderNumbers".equals(variable);
    }
    
    /**
     * 初始化默认模板
     */
    @Transactional
    public void initializeDefaultTemplates() {
        logger.info("初始化默认通知模板");
        
        // 16-30天短信模板
        if (!templateRepository.existsByTemplateNameAndActiveTrue("16-30天短信催收模板")) {
            NotificationTemplate smsTemplate = new NotificationTemplate(
                "16-30天短信催收模板",
                CollectionStage.AUTOMATED_NOTIFICATION,
                "SMS",
                "尊敬的{{customerName}}，您有订单{{orderNumbers}}逾期{{overdueDays}}天，" +
                "逾期金额{{overdueAmount}}元，请及时处理。如有疑问请联系我们。回复TD退订。"
            );
            templateRepository.save(smsTemplate);
        }
        
        // 16-30天邮件模板
        if (!templateRepository.existsByTemplateNameAndActiveTrue("16-30天邮件催收模板")) {
            NotificationTemplate emailTemplate = new NotificationTemplate(
                "16-30天邮件催收模板",
                CollectionStage.AUTOMATED_NOTIFICATION,
                "EMAIL",
                "尊敬的{{customerName}}，\n\n" +
                "您的订单{{orderNumbers}}已逾期{{overdueDays}}天，逾期金额为{{overdueAmount}}元。\n" +
                "为避免影响您的信用记录，请尽快处理逾期款项。\n\n" +
                "如有任何疑问，请及时与我们联系。\n\n" +
                "此致\n敬礼"
            );
            emailTemplate.setSubject("逾期付款提醒 - 订单{{orderNumbers}}");
            templateRepository.save(emailTemplate);
        }
        
        logger.info("默认通知模板初始化完成");
    }
}