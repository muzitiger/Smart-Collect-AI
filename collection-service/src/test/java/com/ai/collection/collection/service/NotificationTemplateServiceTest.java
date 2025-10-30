package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.NotificationTemplateRequest;
import com.ai.collection.collection.repository.NotificationTemplateRepository;
import com.ai.collection.common.entity.NotificationTemplate;
import com.ai.collection.common.enums.CollectionStage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 通知模板服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class NotificationTemplateServiceTest {
    
    @Mock
    private NotificationTemplateRepository templateRepository;
    
    @InjectMocks
    private NotificationTemplateService templateService;
    
    private NotificationTemplateRequest templateRequest;
    private NotificationTemplate existingTemplate;
    
    @BeforeEach
    void setUp() {
        templateRequest = new NotificationTemplateRequest();
        templateRequest.setTemplateName("测试模板");
        templateRequest.setCollectionStage(CollectionStage.AUTOMATED_NOTIFICATION);
        templateRequest.setNotificationType("SMS");
        templateRequest.setTemplateContent("尊敬的{{customerName}}，您有逾期{{overdueDays}}天的订单{{orderNumbers}}，金额{{overdueAmount}}元。");
        templateRequest.setActive(true);
        
        existingTemplate = new NotificationTemplate();
        existingTemplate.setId(1L);
        existingTemplate.setTemplateName("测试模板");
        existingTemplate.setCollectionStage(CollectionStage.AUTOMATED_NOTIFICATION);
        existingTemplate.setNotificationType("SMS");
        existingTemplate.setTemplateContent("模板内容");
        existingTemplate.setActive(true);
    }
    
    @Test
    void testCreateTemplate_Success() {
        // Given
        when(templateRepository.existsByTemplateNameAndActiveTrue(anyString())).thenReturn(false);
        when(templateRepository.save(any(NotificationTemplate.class))).thenReturn(existingTemplate);
        
        // When
        NotificationTemplate result = templateService.createTemplate(templateRequest);
        
        // Then
        assertNotNull(result);
        assertEquals(existingTemplate.getId(), result.getId());
        verify(templateRepository).existsByTemplateNameAndActiveTrue(templateRequest.getTemplateName());
        verify(templateRepository).save(any(NotificationTemplate.class));
    }
    
    @Test
    void testCreateTemplate_DuplicateName_ShouldThrowException() {
        // Given
        when(templateRepository.existsByTemplateNameAndActiveTrue(anyString())).thenReturn(true);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> templateService.createTemplate(templateRequest));
        
        assertEquals("模板名称已存在: " + templateRequest.getTemplateName(), exception.getMessage());
        verify(templateRepository, never()).save(any());
    }
    
    @Test
    void testCreateTemplate_InvalidTemplateVariable_ShouldThrowException() {
        // Given
        templateRequest.setTemplateContent("无效变量{{invalidVariable}}");
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> templateService.createTemplate(templateRequest));
        
        assertEquals("无效的模板变量: invalidVariable", exception.getMessage());
    }
    
    @Test
    void testCreateTemplate_EmptyContent_ShouldThrowException() {
        // Given
        templateRequest.setTemplateContent("");
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> templateService.createTemplate(templateRequest));
        
        assertEquals("模板内容不能为空", exception.getMessage());
    }
    
    @Test
    void testUpdateTemplate_Success() {
        // Given
        Long templateId = 1L;
        when(templateRepository.findById(templateId)).thenReturn(Optional.of(existingTemplate));
        when(templateRepository.existsByTemplateNameAndActiveTrue(anyString())).thenReturn(false);
        when(templateRepository.save(any(NotificationTemplate.class))).thenReturn(existingTemplate);
        
        // When
        NotificationTemplate result = templateService.updateTemplate(templateId, templateRequest);
        
        // Then
        assertNotNull(result);
        verify(templateRepository).findById(templateId);
        verify(templateRepository).save(existingTemplate);
    }
    
    @Test
    void testUpdateTemplate_NotFound_ShouldThrowException() {
        // Given
        Long templateId = 1L;
        when(templateRepository.findById(templateId)).thenReturn(Optional.empty());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> templateService.updateTemplate(templateId, templateRequest));
        
        assertEquals("模板不存在，ID: " + templateId, exception.getMessage());
    }
    
    @Test
    void testGetTemplateByStageAndType_Success() {
        // Given
        CollectionStage stage = CollectionStage.AUTOMATED_NOTIFICATION;
        String type = "SMS";
        List<NotificationTemplate> templates = Arrays.asList(existingTemplate);
        when(templateRepository.findActiveTemplatesByStageAndType(stage, type)).thenReturn(templates);
        
        // When
        Optional<NotificationTemplate> result = templateService.getTemplateByStageAndType(stage, type);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(existingTemplate, result.get());
    }
    
    @Test
    void testGetTemplateByStageAndType_NotFound() {
        // Given
        CollectionStage stage = CollectionStage.AUTOMATED_NOTIFICATION;
        String type = "SMS";
        when(templateRepository.findActiveTemplatesByStageAndType(stage, type)).thenReturn(Arrays.asList());
        
        // When
        Optional<NotificationTemplate> result = templateService.getTemplateByStageAndType(stage, type);
        
        // Then
        assertFalse(result.isPresent());
    }
    
    @Test
    void testGetTemplateByName_Success() {
        // Given
        String templateName = "测试模板";
        when(templateRepository.findByTemplateNameAndActiveTrue(templateName)).thenReturn(Optional.of(existingTemplate));
        
        // When
        Optional<NotificationTemplate> result = templateService.getTemplateByName(templateName);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals(existingTemplate, result.get());
    }
    
    @Test
    void testGetAllActiveTemplates() {
        // Given
        List<NotificationTemplate> templates = Arrays.asList(existingTemplate);
        when(templateRepository.findByActiveTrue()).thenReturn(templates);
        
        // When
        List<NotificationTemplate> result = templateService.getAllActiveTemplates();
        
        // Then
        assertEquals(1, result.size());
        assertEquals(existingTemplate, result.get(0));
    }
    
    @Test
    void testGetTemplatesByStage() {
        // Given
        CollectionStage stage = CollectionStage.AUTOMATED_NOTIFICATION;
        List<NotificationTemplate> templates = Arrays.asList(existingTemplate);
        when(templateRepository.findByCollectionStageAndActiveTrue(stage)).thenReturn(templates);
        
        // When
        List<NotificationTemplate> result = templateService.getTemplatesByStage(stage);
        
        // Then
        assertEquals(1, result.size());
        assertEquals(existingTemplate, result.get(0));
    }
    
    @Test
    void testDeactivateTemplate_Success() {
        // Given
        Long templateId = 1L;
        when(templateRepository.findById(templateId)).thenReturn(Optional.of(existingTemplate));
        when(templateRepository.save(any(NotificationTemplate.class))).thenReturn(existingTemplate);
        
        // When
        templateService.deactivateTemplate(templateId);
        
        // Then
        assertFalse(existingTemplate.isActive());
        verify(templateRepository).save(existingTemplate);
    }
    
    @Test
    void testDeactivateTemplate_NotFound_ShouldThrowException() {
        // Given
        Long templateId = 1L;
        when(templateRepository.findById(templateId)).thenReturn(Optional.empty());
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> templateService.deactivateTemplate(templateId));
        
        assertEquals("模板不存在，ID: " + templateId, exception.getMessage());
    }
    
    @Test
    void testRenderTemplate_Success() {
        // Given
        existingTemplate.setTemplateContent("尊敬的{{customerName}}，您有逾期{{overdueDays}}天的订单{{orderNumbers}}，金额{{overdueAmount}}元。");
        
        // When
        String result = templateService.renderTemplate(existingTemplate, "张三", "10000.00", "20", "SO001");
        
        // Then
        assertEquals("尊敬的张三，您有逾期20天的订单SO001，金额10000.00元。", result);
    }
    
    @Test
    void testRenderTemplate_WithNullValues() {
        // Given
        existingTemplate.setTemplateContent("尊敬的{{customerName}}，您有逾期{{overdueDays}}天的订单{{orderNumbers}}，金额{{overdueAmount}}元。");
        
        // When
        String result = templateService.renderTemplate(existingTemplate, null, null, null, null);
        
        // Then
        assertEquals("尊敬的，您有逾期天的订单，金额元。", result);
    }
    
    @Test
    void testInitializeDefaultTemplates() {
        // Given
        when(templateRepository.existsByTemplateNameAndActiveTrue("16-30天短信催收模板")).thenReturn(false);
        when(templateRepository.existsByTemplateNameAndActiveTrue("16-30天邮件催收模板")).thenReturn(false);
        when(templateRepository.save(any(NotificationTemplate.class))).thenReturn(existingTemplate);
        
        // When
        templateService.initializeDefaultTemplates();
        
        // Then
        verify(templateRepository, times(2)).save(any(NotificationTemplate.class));
    }
    
    @Test
    void testInitializeDefaultTemplates_AlreadyExists() {
        // Given
        when(templateRepository.existsByTemplateNameAndActiveTrue(anyString())).thenReturn(true);
        
        // When
        templateService.initializeDefaultTemplates();
        
        // Then
        verify(templateRepository, never()).save(any(NotificationTemplate.class));
    }
}