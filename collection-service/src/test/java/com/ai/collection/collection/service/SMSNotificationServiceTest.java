package com.ai.collection.collection.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.NotificationLog;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 短信通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class SMSNotificationServiceTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private SMSNotificationService smsNotificationService;
    
    private Customer testCustomer;
    private NotificationLog smsNotification;
    
    @BeforeEach
    void setUp() {
        // 设置配置属性
        ReflectionTestUtils.setField(smsNotificationService, "smsEnabled", true);
        ReflectionTestUtils.setField(smsNotificationService, "smsProviderUrl", "http://sms.provider.com/api/send");
        ReflectionTestUtils.setField(smsNotificationService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(smsNotificationService, "signature", "测试签名");
        
        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setPhoneNumber("13800138000");
        
        // 创建短信通知
        smsNotification = new NotificationLog(testCustomer, "SMS", "13800138000", 
            new BigDecimal("10000"), 20);
        smsNotification.setContent("尊敬的测试客户，您有逾期20天的订单SO001，金额10000.00元。请及时处理。回复TD退订。");
    }
    
    @Test
    void testSendSMS_Success() {
        // Given
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("status", "success");
        successResponse.put("messageId", "MSG123456");
        
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenReturn(successResponse);
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertTrue(result);
        verify(restTemplate).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendSMS_InvalidPhoneNumber() {
        // Given
        smsNotification.setRecipient("invalid-phone");
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendSMS_ContentTooLong() {
        // Given
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longContent.append("a");
        }
        smsNotification.setContent(longContent.toString());
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendSMS_MissingUnsubscribeOption() {
        // Given
        smsNotification.setContent("没有退订选项的短信内容");
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendSMS_ServiceDisabled() {
        // Given
        ReflectionTestUtils.setField(smsNotificationService, "smsEnabled", false);
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertTrue(result); // 模拟发送成功
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendSMS_ProviderError() {
        // Given
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", "error");
        errorResponse.put("message", "发送失败");
        
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenReturn(errorResponse);
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testSendSMS_ProviderException() {
        // Given
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenThrow(new RuntimeException("网络异常"));
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testSendSMS_EmptyProviderUrl() {
        // Given
        ReflectionTestUtils.setField(smsNotificationService, "smsProviderUrl", "");
        
        // When
        boolean result = smsNotificationService.sendSMS(smsNotification);
        
        // Then
        assertFalse(result);
        verify(restTemplate, never()).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testSendBatchSMS() {
        // Given
        NotificationLog sms1 = new NotificationLog(testCustomer, "SMS", "13800138001", 
            new BigDecimal("5000"), 18);
        sms1.setContent("短信内容1，回复TD退订。");
        
        NotificationLog sms2 = new NotificationLog(testCustomer, "SMS", "13800138002", 
            new BigDecimal("8000"), 22);
        sms2.setContent("短信内容2，回复TD退订。");
        
        List<NotificationLog> notifications = Arrays.asList(sms1, sms2);
        
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("status", "success");
        successResponse.put("messageId", "MSG123456");
        
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenReturn(successResponse);
        
        // When
        Map<String, Boolean> results = smsNotificationService.sendBatchSMS(notifications);
        
        // Then
        assertEquals(2, results.size());
        assertTrue(results.values().stream().allMatch(Boolean::booleanValue));
        verify(restTemplate, times(2)).postForObject(anyString(), any(), eq(Map.class));
    }
    
    @Test
    void testValidPhoneNumber() {
        // 使用反射调用私有方法进行测试
        assertTrue(isValidPhoneNumber("13800138000"));
        assertTrue(isValidPhoneNumber("15912345678"));
        assertTrue(isValidPhoneNumber("18612345678"));
        assertTrue(isValidPhoneNumber("+8613800138000"));
        assertTrue(isValidPhoneNumber("86 138 0013 8000"));
        
        assertFalse(isValidPhoneNumber("12345678901")); // 不是1开头
        assertFalse(isValidPhoneNumber("1380013800")); // 位数不够
        assertFalse(isValidPhoneNumber("138001380001")); // 位数过多
        assertFalse(isValidPhoneNumber("abc"));
        assertFalse(isValidPhoneNumber(""));
        assertFalse(isValidPhoneNumber(null));
    }
    
    @Test
    void testHandleSMSStatusCallback() {
        // Given
        String messageId = "MSG123456";
        String status = "DELIVERED";
        String deliveryTime = "2024-01-01 10:00:00";
        
        // When
        smsNotificationService.handleSMSStatusCallback(messageId, status, deliveryTime);
        
        // Then
        // 这里主要测试方法不抛异常，实际实现需要根据messageId更新数据库
        // 由于当前实现只是记录日志，所以测试通过即可
    }
    
    // 辅助方法：通过反射调用私有方法
    private boolean isValidPhoneNumber(String phoneNumber) {
        try {
            return (Boolean) ReflectionTestUtils.invokeMethod(smsNotificationService, "isValidPhoneNumber", phoneNumber);
        } catch (Exception e) {
            return false;
        }
    }
}