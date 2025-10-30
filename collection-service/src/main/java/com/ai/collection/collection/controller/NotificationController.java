package com.ai.collection.collection.controller;

import com.ai.collection.collection.dto.ApiResponse;
import com.ai.collection.collection.dto.NotificationRequest;
import com.ai.collection.collection.dto.NotificationStatusResponse;
import com.ai.collection.collection.dto.NotificationTemplateRequest;
import com.ai.collection.collection.service.AutomatedNotificationService;
import com.ai.collection.collection.service.NotificationTemplateService;
import com.ai.collection.common.entity.NotificationTemplate;
import com.ai.collection.common.enums.CollectionStage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知管理控制器
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "通知管理", description = "自动化通知功能API")
public class NotificationController {
    
    @Autowired
    private AutomatedNotificationService automatedNotificationService;
    
    @Autowired
    private NotificationTemplateService templateService;
    
    /**
     * 创建通知模板
     */
    @PostMapping("/templates")
    @Operation(summary = "创建通知模板", description = "创建新的短信或邮件通知模板")
    public ResponseEntity<ApiResponse<NotificationTemplate>> createTemplate(
            @Valid @RequestBody NotificationTemplateRequest request) {
        
        NotificationTemplate template = templateService.createTemplate(request);
        return ResponseEntity.ok(ApiResponse.success(template, "模板创建成功"));
    }
    
    /**
     * 更新通知模板
     */
    @PutMapping("/templates/{templateId}")
    @Operation(summary = "更新通知模板", description = "更新指定的通知模板")
    public ResponseEntity<ApiResponse<NotificationTemplate>> updateTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId,
            @Valid @RequestBody NotificationTemplateRequest request) {
        
        NotificationTemplate template = templateService.updateTemplate(templateId, request);
        return ResponseEntity.ok(ApiResponse.success(template, "模板更新成功"));
    }
    
    /**
     * 获取所有活跃模板
     */
    @GetMapping("/templates")
    @Operation(summary = "获取所有活跃模板", description = "获取系统中所有活跃的通知模板")
    public ResponseEntity<ApiResponse<List<NotificationTemplate>>> getAllActiveTemplates() {
        List<NotificationTemplate> templates = templateService.getAllActiveTemplates();
        return ResponseEntity.ok(ApiResponse.success(templates, "获取模板列表成功"));
    }
    
    /**
     * 根据催收阶段获取模板
     */
    @GetMapping("/templates/stage/{stage}")
    @Operation(summary = "根据催收阶段获取模板", description = "获取指定催收阶段的所有模板")
    public ResponseEntity<ApiResponse<List<NotificationTemplate>>> getTemplatesByStage(
            @Parameter(description = "催收阶段") @PathVariable CollectionStage stage) {
        
        List<NotificationTemplate> templates = templateService.getTemplatesByStage(stage);
        return ResponseEntity.ok(ApiResponse.success(templates, "获取模板列表成功"));
    }
    
    /**
     * 停用模板
     */
    @DeleteMapping("/templates/{templateId}")
    @Operation(summary = "停用模板", description = "停用指定的通知模板")
    public ResponseEntity<ApiResponse<Void>> deactivateTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {
        
        templateService.deactivateTemplate(templateId);
        return ResponseEntity.ok(ApiResponse.success(null, "模板已停用"));
    }
    
    /**
     * 获取客户通知状态
     */
    @GetMapping("/status/{customerId}")
    @Operation(summary = "获取客户通知状态", description = "获取指定客户的通知发送状态")
    public ResponseEntity<ApiResponse<List<NotificationStatusResponse>>> getNotificationStatus(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        
        List<NotificationStatusResponse> status = automatedNotificationService.getNotificationStatus(customerId);
        return ResponseEntity.ok(ApiResponse.success(status, "获取通知状态成功"));
    }
    
    /**
     * 初始化默认模板
     */
    @PostMapping("/templates/initialize")
    @Operation(summary = "初始化默认模板", description = "初始化系统默认的通知模板")
    public ResponseEntity<ApiResponse<Void>> initializeDefaultTemplates() {
        templateService.initializeDefaultTemplates();
        return ResponseEntity.ok(ApiResponse.success(null, "默认模板初始化成功"));
    }
    
    /**
     * 预览模板渲染效果
     */
    @PostMapping("/templates/{templateId}/preview")
    @Operation(summary = "预览模板渲染效果", description = "预览模板使用示例数据渲染后的效果")
    public ResponseEntity<ApiResponse<String>> previewTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId,
            @RequestParam(defaultValue = "示例客户") String customerName,
            @RequestParam(defaultValue = "10000.00") String overdueAmount,
            @RequestParam(defaultValue = "25") String overdueDays,
            @RequestParam(defaultValue = "SO202401001") String orderNumbers) {
        
        NotificationTemplate template = templateService.getTemplateByName("模板名称")
            .orElseThrow(() -> new IllegalArgumentException("模板不存在"));
        
        String renderedContent = templateService.renderTemplate(
            template, customerName, overdueAmount, overdueDays, orderNumbers);
        
        return ResponseEntity.ok(ApiResponse.success(renderedContent, "模板预览成功"));
    }
}