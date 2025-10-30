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
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.mail.internet.MimeMessage;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 邮件通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class EmailNotificationServiceTest {
    
    @Mock
    private JavaMailSender mailSender;
    
    @Mock
    private MimeMessage mimeMessage;
    
    @InjectMocks
    private EmailNotificationService emailNotificationService;
    
    private Customer testCustomer;
    private NotificationLog emailNotification;
    
    @BeforeEach
    void setUp() {
        // 设置配置属性
        ReflectionTestUtils.setField(emailNotificationService, "mailEnabled", true);
        ReflectionTestUtils.setField(emailNotificationService, "fromEmail", "noreply@company.com");
        ReflectionTestUtils.setField(emailNotificationService, "companyName", "测试公司");
        
        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setEmail("test@example.com");
        
        // 创建邮件通知
        emailNotification = new NotificationLog(testCustomer, "EMAIL", "test@example.com", 
            new BigDecimal("10000"), 20);
        emailNotification.setContent("尊敬的测试客户，您有逾期20天的订单SO001，金额10000.00元。请及时处理。");
        emailNotification.setSubject("逾期付款提醒");
    }
    
    @Test
    void testSendEmail_Success() {
        // Given
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertTrue(result);
        verify(mailSender).createMimeMessage();
        verify(mailSender).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendEmail_InvalidEmailAddress() {
        // Given
        emailNotification.setRecipient("invalid-email");
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertFalse(result);
        verify(mailSender, never()).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendEmail_EmptyContent() {
        // Given
        emailNotification.setContent("");
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertFalse(result);
        verify(mailSender, never()).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendEmail_NullContent() {
        // Given
        emailNotification.setContent(null);
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertFalse(result);
        verify(mailSender, never()).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendEmail_ServiceDisabled() {
        // Given
        ReflectionTestUtils.setField(emailNotificationService, "mailEnabled", false);
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertTrue(result); // 模拟发送成功
        verify(mailSender, never()).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendEmail_MailSenderException() {
        // Given
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new RuntimeException("邮件发送异常")).when(mailSender).send(any(MimeMessage.class));
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertFalse(result);
    }
    
    @Test
    void testSendEmail_DefaultSubject() {
        // Given
        emailNotification.setSubject(null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));
        
        // When
        boolean result = emailNotificationService.sendEmail(emailNotification);
        
        // Then
        assertTrue(result);
        verify(mailSender).send(any(MimeMessage.class));
    }
    
    @Test
    void testSendSimpleEmail_Success() {
        // Given
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        
        // When
        boolean result = emailNotificationService.sendSimpleEmail(
            "test@example.com", "测试主题", "测试内容");
        
        // Then
        assertTrue(result);
        verify(mailSender).send(any(SimpleMailMessage.class));
    }
    
    @Test
    void testSendSimpleEmail_InvalidEmail() {
        // When
        boolean result = emailNotificationService.sendSimpleEmail(
            "invalid-email", "测试主题", "测试内容");
        
        // Then
        assertFalse(result);
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
    
    @Test
    void testSendSimpleEmail_ServiceDisabled() {
        // Given
        ReflectionTestUtils.setField(emailNotificationService, "mailEnabled", false);
        
        // When
        boolean result = emailNotificationService.sendSimpleEmail(
            "test@example.com", "测试主题", "测试内容");
        
        // Then
        assertTrue(result); // 模拟发送成功
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
    
    @Test
    void testSendBatchEmails() {
        // Given
        NotificationLog email1 = new NotificationLog(testCustomer, "EMAIL", "test1@example.com", 
            new BigDecimal("5000"), 18);
        email1.setContent("邮件内容1");
        email1.setSubject("主题1");
        
        NotificationLog email2 = new NotificationLog(testCustomer, "EMAIL", "test2@example.com", 
            new BigDecimal("8000"), 22);
        email2.setContent("邮件内容2");
        email2.setSubject("主题2");
        
        List<NotificationLog> notifications = Arrays.asList(email1, email2);
        
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));
        
        // When
        Map<String, Boolean> results = emailNotificationService.sendBatchEmails(notifications);
        
        // Then
        assertEquals(2, results.size());
        assertTrue(results.values().stream().allMatch(Boolean::booleanValue));
        verify(mailSender, times(2)).send(any(MimeMessage.class));
    }
    
    @Test
    void testValidEmail() {
        // 使用反射调用私有方法进行测试
        assertTrue(isValidEmail("test@example.com"));
        assertTrue(isValidEmail("user.name@domain.co.uk"));
        assertTrue(isValidEmail("user+tag@example.org"));
        assertTrue(isValidEmail("123@456.com"));
        
        assertFalse(isValidEmail("invalid-email"));
        assertFalse(isValidEmail("@example.com"));
        assertFalse(isValidEmail("test@"));
        assertFalse(isValidEmail("test.example.com"));
        assertFalse(isValidEmail(""));
        assertFalse(isValidEmail(null));
    }
    
    @Test
    void testMaskEmail() {
        // 使用反射调用私有方法进行测试
        assertEquals("tes***@example.com", maskEmail("test@example.com"));
        assertEquals("use***@domain.co.uk", maskEmail("user.name@domain.co.uk"));
        assertEquals("***@example.com", maskEmail("ab@example.com"));
        assertEquals("***", maskEmail("invalid"));
        assertEquals("***", maskEmail(null));
    }
    
    @Test
    void testBuildHtmlContent() {
        // Given
        emailNotification.setOrderNumbers("SO001,SO002");
        
        // When
        String htmlContent = buildHtmlContent(emailNotification);
        
        // Then
        assertNotNull(htmlContent);
        assertTrue(htmlContent.contains("<!DOCTYPE html>"));
        assertTrue(htmlContent.contains("测试客户"));
        assertTrue(htmlContent.contains("10000"));
        assertTrue(htmlContent.contains("20"));
        assertTrue(htmlContent.contains("SO001,SO002"));
        assertTrue(htmlContent.contains("测试公司"));
    }
    
    // 辅助方法：通过反射调用私有方法
    private boolean isValidEmail(String email) {
        try {
            return (Boolean) ReflectionTestUtils.invokeMethod(emailNotificationService, "isValidEmail", email);
        } catch (Exception e) {
            return false;
        }
    }
    
    private String maskEmail(String email) {
        try {
            return (String) ReflectionTestUtils.invokeMethod(emailNotificationService, "maskEmail", email);
        } catch (Exception e) {
            return "***";
        }
    }
    
    private String buildHtmlContent(NotificationLog notification) {
        try {
            return (String) ReflectionTestUtils.invokeMethod(emailNotificationService, "buildHtmlContent", notification);
        } catch (Exception e) {
            return "";
        }
    }
}