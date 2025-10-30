package com.ai.collection.collection.integration;

import com.ai.collection.collection.CollectionTestConfiguration;
import com.ai.collection.collection.repository.NotificationLogRepository;
import com.ai.collection.collection.repository.NotificationTemplateRepository;
import com.ai.collection.collection.service.AutomatedNotificationService;
import com.ai.collection.collection.service.NotificationTemplateService;
import com.ai.collection.common.entity.*;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 自动化通知功能集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(classes = CollectionTestConfiguration.class)
@Transactional
public class AutomatedNotificationIntegrationTest {
    
    @Autowired
    private AutomatedNotificationService automatedNotificationService;
    
    @Autowired
    private NotificationTemplateService templateService;
    
    @Autowired
    private NotificationLogRepository notificationLogRepository;
    
    @Autowired
    private NotificationTemplateRepository templateRepository;
    
    @Autowired
    private EntityManager entityManager;
    
    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;
    
    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.C);
        testCustomer.setPhoneNumber("13800138000");
        testCustomer.setEmail("test@example.com");
        entityManager.persist(testCustomer);
        
        // 创建逾期账户
        testOverdueAccount = new OverdueAccount();
        testOverdueAccount.setCustomer(testCustomer);
        testOverdueAccount.setOrderNumber("SO202401001");
        testOverdueAccount.setOrderAmount(new BigDecimal("10000.00"));
        testOverdueAccount.setPaidAmount(BigDecimal.ZERO);
        testOverdueAccount.setOverdueAmount(new BigDecimal("10000.00"));
        testOverdueAccount.setDueDate(LocalDate.now().minusDays(20));
        testOverdueAccount.setOverdueDays(20);
        entityManager.persist(testOverdueAccount);
        
        // 初始化默认模板
        templateService.initializeDefaultTemplates();
        
        entityManager.flush();
    }
    
    @Test
    void testCreateAutomatedNotifications_Success() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> notifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        assertFalse(notifications.isEmpty(), "应该创建通知记录");
        
        // 验证短信通知
        boolean hasSMS = notifications.stream()
            .anyMatch(n -> "SMS".equals(n.getNotificationType()));
        assertTrue(hasSMS, "应该创建短信通知");
        
        // 验证邮件通知
        boolean hasEmail = notifications.stream()
            .anyMatch(n -> "EMAIL".equals(n.getNotificationType()));
        assertTrue(hasEmail, "应该创建邮件通知");
    }
    
    @Test
    void testCreateAutomatedNotifications_WhitelistCustomer_ShouldSkip() {
        // Given
        WhitelistStatus whitelistStatus = new WhitelistStatus();
        whitelistStatus.setCustomer(testCustomer);
        whitelistStatus.setIsActive(true);
        whitelistStatus.setEndDate(LocalDate.now().plusMonths(1));
        testCustomer.setWhitelistStatus(whitelistStatus);
        entityManager.persist(whitelistStatus);
        entityManager.flush();
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> notifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        assertTrue(notifications.isEmpty(), "白名单客户不应该创建通知");
    }
    
    @Test
    void testCreateAutomatedNotifications_LowAmount_ShouldSkip() {
        // Given
        testOverdueAccount.setOverdueAmount(new BigDecimal("1000.00")); // 低于5000元阈值
        entityManager.merge(testOverdueAccount);
        entityManager.flush();
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> notifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        assertTrue(notifications.isEmpty(), "低于阈值金额不应该创建通知");
    }
    
    @Test
    void testCreateAutomatedNotifications_WrongOverdueDays_ShouldSkip() {
        // Given
        testOverdueAccount.setOverdueDays(10); // 不在16-30天范围内
        entityManager.merge(testOverdueAccount);
        entityManager.flush();
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> notifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        assertTrue(notifications.isEmpty(), "不在16-30天范围内不应该创建通知");
    }
    
    @Test
    void testFrequencyControl_SMS_MaxPerDay() {
        // Given - 创建今日已发送的短信记录
        NotificationLog existingSMS1 = new NotificationLog(testCustomer, "SMS", testCustomer.getPhoneNumber(),
            new BigDecimal("5000"), 18);
        existingSMS1.setCreatedAt(LocalDateTime.now().minusHours(2));
        notificationLogRepository.save(existingSMS1);
        
        NotificationLog existingSMS2 = new NotificationLog(testCustomer, "SMS", testCustomer.getPhoneNumber(),
            new BigDecimal("5000"), 18);
        existingSMS2.setCreatedAt(LocalDateTime.now().minusHours(1));
        notificationLogRepository.save(existingSMS2);
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> newNotifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        long smsCount = newNotifications.stream()
            .filter(n -> "SMS".equals(n.getNotificationType()))
            .filter(n -> n.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(5)))
            .count();
        
        assertEquals(0, smsCount, "今日短信发送次数已达上限，不应该创建新的短信通知");
    }
    
    @Test
    void testFrequencyControl_Email_MaxPerDay() {
        // Given - 创建今日已发送的邮件记录
        NotificationLog existingEmail = new NotificationLog(testCustomer, "EMAIL", testCustomer.getEmail(),
            new BigDecimal("5000"), 18);
        existingEmail.setCreatedAt(LocalDateTime.now().minusHours(1));
        notificationLogRepository.save(existingEmail);
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> newNotifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        long emailCount = newNotifications.stream()
            .filter(n -> "EMAIL".equals(n.getNotificationType()))
            .filter(n -> n.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(5)))
            .count();
        
        assertEquals(0, emailCount, "今日邮件发送次数已达上限，不应该创建新的邮件通知");
    }
    
    @Test
    void testTemplateRendering() {
        // Given
        NotificationTemplate template = templateRepository.findByTemplateNameAndActiveTrue("16-30天短信催收模板")
            .orElseThrow(() -> new AssertionError("模板不存在"));
        
        // When
        String renderedContent = templateService.renderTemplate(
            template, "测试客户", "10000.00", "20", "SO202401001");
        
        // Then
        assertNotNull(renderedContent);
        assertTrue(renderedContent.contains("测试客户"), "应该包含客户名称");
        assertTrue(renderedContent.contains("10000.00"), "应该包含逾期金额");
        assertTrue(renderedContent.contains("20"), "应该包含逾期天数");
        assertTrue(renderedContent.contains("SO202401001"), "应该包含订单号");
        assertTrue(renderedContent.contains("TD"), "应该包含退订选项");
    }
    
    @Test
    void testNotificationStatusTracking() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // When
        var statusList = automatedNotificationService.getNotificationStatus(testCustomer.getId());
        
        // Then
        assertFalse(statusList.isEmpty(), "应该有通知状态记录");
        
        statusList.forEach(status -> {
            assertNotNull(status.getNotificationId());
            assertEquals(testCustomer.getId(), status.getCustomerId());
            assertEquals(testCustomer.getCustomerName(), status.getCustomerName());
            assertNotNull(status.getNotificationType());
            assertEquals("PENDING", status.getStatus());
        });
    }
    
    @Test
    void testMissingContactInfo_ShouldSkipNotification() {
        // Given - 客户没有手机号和邮箱
        testCustomer.setPhoneNumber(null);
        testCustomer.setEmail(null);
        entityManager.merge(testCustomer);
        entityManager.flush();
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        List<NotificationLog> notifications = notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(
            testCustomer.getId(), org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        
        assertTrue(notifications.isEmpty(), "没有联系方式的客户不应该创建通知");
    }
}