package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.NotificationStatusResponse;
import com.ai.collection.collection.repository.NotificationLogRepository;
import com.ai.collection.common.entity.*;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 自动化通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class AutomatedNotificationServiceTest {
    
    @Mock
    private NotificationLogRepository notificationLogRepository;
    
    @Mock
    private NotificationTemplateService templateService;
    
    @Mock
    private SMSNotificationService smsNotificationService;
    
    @Mock
    private EmailNotificationService emailNotificationService;
    
    @InjectMocks
    private AutomatedNotificationService automatedNotificationService;
    
    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;
    private NotificationTemplate smsTemplate;
    private NotificationTemplate emailTemplate;
    
    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setCreditLevel(CreditLevel.C);
        testCustomer.setPhoneNumber("13800138000");
        testCustomer.setEmail("test@example.com");
        
        // 创建逾期账户
        testOverdueAccount = new OverdueAccount();
        testOverdueAccount.setCustomer(testCustomer);
        testOverdueAccount.setOrderNumber("SO202401001");
        testOverdueAccount.setOrderAmount(new BigDecimal("10000.00"));
        testOverdueAccount.setOverdueAmount(new BigDecimal("10000.00"));
        testOverdueAccount.setOverdueDays(20);
        
        // 创建模板
        smsTemplate = new NotificationTemplate("SMS模板", CollectionStage.AUTOMATED_NOTIFICATION, "SMS", 
            "尊敬的{{customerName}}，您有逾期{{overdueDays}}天的订单。");
        emailTemplate = new NotificationTemplate("EMAIL模板", CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL", 
            "尊敬的{{customerName}}，您有逾期{{overdueDays}}天的订单。");
    }
    
    @Test
    void testCreateAutomatedNotifications_Success() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "SMS"))
            .thenReturn(Optional.of(smsTemplate));
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL"))
            .thenReturn(Optional.of(emailTemplate));
        when(templateService.renderTemplate(any(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn("渲染后的内容");
        
        // 模拟频率控制检查通过
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("SMS"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("EMAIL"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.findRecentNotificationsByCustomerAndType(anyLong(), anyString(), any()))
            .thenReturn(Arrays.asList());
        
        when(notificationLogRepository.save(any(NotificationLog.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, times(2)).save(any(NotificationLog.class)); // SMS + EMAIL
    }
    
    @Test
    void testCreateAutomatedNotifications_WhitelistCustomer_ShouldSkip() {
        // Given
        WhitelistStatus whitelistStatus = new WhitelistStatus();
        whitelistStatus.setIsActive(true);
        testCustomer.setWhitelistStatus(whitelistStatus);
        
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(any(NotificationLog.class));
    }
    
    @Test
    void testCreateAutomatedNotifications_LowAmount_ShouldSkip() {
        // Given
        testOverdueAccount.setOverdueAmount(new BigDecimal("1000.00")); // 低于5000元阈值
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(any(NotificationLog.class));
    }
    
    @Test
    void testCreateAutomatedNotifications_WrongOverdueDays_ShouldSkip() {
        // Given
        testOverdueAccount.setOverdueDays(10); // 不在16-30天范围内
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(any(NotificationLog.class));
    }
    
    @Test
    void testCreateAutomatedNotifications_NoPhoneNumber_ShouldSkipSMS() {
        // Given
        testCustomer.setPhoneNumber(null);
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL"))
            .thenReturn(Optional.of(emailTemplate));
        when(templateService.renderTemplate(any(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn("渲染后的内容");
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("EMAIL"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.findRecentNotificationsByCustomerAndType(anyLong(), eq("EMAIL"), any()))
            .thenReturn(Arrays.asList());
        when(notificationLogRepository.save(any(NotificationLog.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, times(1)).save(any(NotificationLog.class)); // 只有EMAIL
    }
    
    @Test
    void testCreateAutomatedNotifications_NoEmail_ShouldSkipEmail() {
        // Given
        testCustomer.setEmail(null);
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "SMS"))
            .thenReturn(Optional.of(smsTemplate));
        when(templateService.renderTemplate(any(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn("渲染后的内容");
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("SMS"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.findRecentNotificationsByCustomerAndType(anyLong(), eq("SMS"), any()))
            .thenReturn(Arrays.asList());
        when(notificationLogRepository.save(any(NotificationLog.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, times(1)).save(any(NotificationLog.class)); // 只有SMS
    }
    
    @Test
    void testFrequencyControl_SMS_ExceedsMaxPerDay() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "SMS"))
            .thenReturn(Optional.of(smsTemplate));
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("SMS"), any()))
            .thenReturn(2L); // 已达到每日上限
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(argThat(log -> "SMS".equals(log.getNotificationType())));
    }
    
    @Test
    void testFrequencyControl_SMS_TooSoon() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        NotificationLog recentSMS = new NotificationLog();
        recentSMS.setCreatedAt(LocalDateTime.now().minusHours(2)); // 2小时前，小于4小时间隔
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "SMS"))
            .thenReturn(Optional.of(smsTemplate));
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("SMS"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.findRecentNotificationsByCustomerAndType(anyLong(), eq("SMS"), any()))
            .thenReturn(Arrays.asList(recentSMS));
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(argThat(log -> "SMS".equals(log.getNotificationType())));
    }
    
    @Test
    void testFrequencyControl_Email_ExceedsMaxPerDay() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL"))
            .thenReturn(Optional.of(emailTemplate));
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("EMAIL"), any()))
            .thenReturn(1L); // 已达到每日上限
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(argThat(log -> "EMAIL".equals(log.getNotificationType())));
    }
    
    @Test
    void testFrequencyControl_Email_TooSoon() {
        // Given
        List<OverdueAccount> overdueAccounts = Arrays.asList(testOverdueAccount);
        
        NotificationLog recentEmail = new NotificationLog();
        recentEmail.setCreatedAt(LocalDateTime.now().minusHours(12)); // 12小时前，小于24小时间隔
        
        when(templateService.getTemplateByStageAndType(CollectionStage.AUTOMATED_NOTIFICATION, "EMAIL"))
            .thenReturn(Optional.of(emailTemplate));
        when(notificationLogRepository.countNotificationsByCustomerAndTypeAfter(anyLong(), eq("EMAIL"), any()))
            .thenReturn(0L);
        when(notificationLogRepository.findRecentNotificationsByCustomerAndType(anyLong(), eq("EMAIL"), any()))
            .thenReturn(Arrays.asList(recentEmail));
        
        // When
        automatedNotificationService.createAutomatedNotifications(overdueAccounts);
        
        // Then
        verify(notificationLogRepository, never()).save(argThat(log -> "EMAIL".equals(log.getNotificationType())));
    }
    
    @Test
    void testGetNotificationStatus() {
        // Given
        Long customerId = 1L;
        
        NotificationLog smsLog = new NotificationLog(testCustomer, "SMS", "13800138000", 
            new BigDecimal("10000"), 20);
        smsLog.setId(1L);
        smsLog.setStatus("SENT");
        
        NotificationLog emailLog = new NotificationLog(testCustomer, "EMAIL", "test@example.com", 
            new BigDecimal("10000"), 20);
        emailLog.setId(2L);
        emailLog.setStatus("PENDING");
        
        Page<NotificationLog> page = new PageImpl<>(Arrays.asList(smsLog, emailLog));
        when(notificationLogRepository.findByCustomerIdOrderByCreatedAtDesc(eq(customerId), any(PageRequest.class)))
            .thenReturn(page);
        
        // When
        List<NotificationStatusResponse> result = automatedNotificationService.getNotificationStatus(customerId);
        
        // Then
        assertEquals(2, result.size());
        
        NotificationStatusResponse smsStatus = result.stream()
            .filter(s -> "SMS".equals(s.getNotificationType()))
            .findFirst().orElse(null);
        assertNotNull(smsStatus);
        assertEquals("SENT", smsStatus.getStatus());
        
        NotificationStatusResponse emailStatus = result.stream()
            .filter(s -> "EMAIL".equals(s.getNotificationType()))
            .findFirst().orElse(null);
        assertNotNull(emailStatus);
        assertEquals("PENDING", emailStatus.getStatus());
    }
    
    @Test
    void testProcessNotification_OutsideBusinessHours_ShouldReschedule() {
        // Given
        NotificationLog notification = new NotificationLog(testCustomer, "SMS", "13800138000", 
            new BigDecimal("10000"), 20);
        notification.setScheduledTime(LocalDateTime.now().withHour(23)); // 23:00，超出营业时间
        
        when(notificationLogRepository.save(any(NotificationLog.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        // 由于processNotification是私有方法，我们通过processPendingNotifications来测试
        when(notificationLogRepository.findPendingNotifications(any()))
            .thenReturn(Arrays.asList(notification));
        
        automatedNotificationService.processPendingNotifications();
        
        // Then
        verify(notificationLogRepository).save(argThat(log -> 
            log.getScheduledTime().getHour() == 8 && 
            log.getScheduledTime().isAfter(LocalDateTime.now())
        ));
    }
}