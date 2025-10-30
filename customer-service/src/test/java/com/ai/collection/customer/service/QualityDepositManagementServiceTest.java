package com.ai.collection.customer.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.customer.dto.QualityDepositRequest;
import com.ai.collection.customer.dto.QualityDepositResponse;
import com.ai.collection.customer.dto.QualityDepositReleaseRequest;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.QualityDepositRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 质保金管理服务测试
 */
@ExtendWith(MockitoExtension.class)
class QualityDepositManagementServiceTest {

    @Mock
    private QualityDepositRepository qualityDepositRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private QualityDepositManagementService qualityDepositManagementService;

    private Customer testCustomer;
    private QualityDepositRequest validRequest;
    private QualityDeposit testDeposit;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setCreditLevel(CreditLevel.B);
        testCustomer.setIsActive(true);

        // 创建有效的质保金请求
        validRequest = new QualityDepositRequest();
        validRequest.setCustomerId(1L);
        validRequest.setDepositAmount(new BigDecimal("50000"));
        validRequest.setContractNumber("CONTRACT001");
        validRequest.setProjectName("测试项目");
        validRequest.setDueDate(LocalDate.now().plusDays(60)); // More than 30 days to avoid "expiring soon"
        validRequest.setDepositDate(LocalDate.now());
        validRequest.setRemarks("测试质保金");
        validRequest.setCreatedBy("测试人员");

        // 创建测试质保金
        testDeposit = new QualityDeposit(
                testCustomer,
                new BigDecimal("50000"),
                LocalDate.now().plusDays(60), // More than 30 days to avoid "expiring soon"
                "CONTRACT001",
                "测试项目"
        );
        testDeposit.setId(1L);
    }

    @Test
    void testCreateQualityDeposit_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(qualityDepositRepository.findByContractNumber("CONTRACT001")).thenReturn(Collections.emptyList());
        when(qualityDepositRepository.save(any(QualityDeposit.class))).thenAnswer(invocation -> {
            QualityDeposit deposit = invocation.getArgument(0);
            deposit.setId(1L);
            return deposit;
        });

        // When
        QualityDepositResponse response = qualityDepositManagementService.createQualityDeposit(validRequest);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        assertEquals("测试客户", response.getCustomerName());
        assertEquals("TEST001", response.getCustomerCode());
        assertEquals(new BigDecimal("50000"), response.getDepositAmount());
        assertEquals("CONTRACT001", response.getContractNumber());
        assertEquals("测试项目", response.getProjectName());
        assertTrue(response.getIsActive());
        // Status should be either "有效" or "即将到期" depending on the exact timing
        assertTrue(response.getStatus().equals("有效") || response.getStatus().equals("即将到期"));

        verify(qualityDepositRepository).save(any(QualityDeposit.class));
    }

    @Test
    void testCreateQualityDeposit_CustomerNotFound_ThrowsException() {
        // Given
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        validRequest.setCustomerId(999L);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("客户不存在: 999", exception.getMessage());
        verify(qualityDepositRepository, never()).save(any());
    }

    @Test
    void testCreateQualityDeposit_DuplicateContractNumber_ThrowsException() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(qualityDepositRepository.findByContractNumber("CONTRACT001")).thenReturn(Arrays.asList(testDeposit));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("合同号已存在: CONTRACT001", exception.getMessage());
        verify(qualityDepositRepository, never()).save(any());
    }

    @Test
    void testCreateQualityDeposit_InvalidDueDate_ThrowsException() {
        // Given
        validRequest.setDueDate(LocalDate.now().minusDays(1)); // 过去的日期
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("质保金到期日不能早于当前日期", exception.getMessage());
    }

    @Test
    void testCreateQualityDeposit_ExceedsMaxDuration_ThrowsException() {
        // Given
        validRequest.setDueDate(LocalDate.now().plusYears(6)); // 超过5年限制
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("质保金期限不能超过5年", exception.getMessage());
    }

    @Test
    void testCreateQualityDeposit_AmountTooSmall_ThrowsException() {
        // Given
        validRequest.setDepositAmount(new BigDecimal("500")); // 少于1000元
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("质保金金额不能少于1000元", exception.getMessage());
    }

    @Test
    void testCreateQualityDeposit_AmountTooLarge_ThrowsException() {
        // Given
        validRequest.setDepositAmount(new BigDecimal("20000000")); // 超过1000万
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(validRequest));
        
        assertEquals("质保金金额不能超过1000万元", exception.getMessage());
    }

    @Test
    void testUpdateQualityDeposit_Success() {
        // Given
        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));
        when(qualityDepositRepository.save(any(QualityDeposit.class))).thenReturn(testDeposit);

        validRequest.setDepositAmount(new BigDecimal("60000"));
        validRequest.setProjectName("更新后的项目");

        // When
        QualityDepositResponse response = qualityDepositManagementService.updateQualityDeposit(1L, validRequest);

        // Then
        assertNotNull(response);
        verify(qualityDepositRepository).save(testDeposit);
    }

    @Test
    void testUpdateQualityDeposit_DepositNotFound_ThrowsException() {
        // Given
        when(qualityDepositRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.updateQualityDeposit(999L, validRequest));
        
        assertEquals("质保金记录不存在: 999", exception.getMessage());
    }

    @Test
    void testUpdateQualityDeposit_InactiveDeposit_ThrowsException() {
        // Given
        testDeposit.setIsActive(false);
        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
                () -> qualityDepositManagementService.updateQualityDeposit(1L, validRequest));
        
        assertEquals("非活跃质保金不能更新", exception.getMessage());
    }

    @Test
    void testUpdateQualityDeposit_ReleasedDeposit_ThrowsException() {
        // Given
        testDeposit.setReleaseDate(LocalDate.now());
        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
                () -> qualityDepositManagementService.updateQualityDeposit(1L, validRequest));
        
        assertEquals("已释放的质保金不能更新", exception.getMessage());
    }

    @Test
    void testReleaseQualityDeposit_Success() {
        // Given
        QualityDepositReleaseRequest releaseRequest = new QualityDepositReleaseRequest();
        releaseRequest.setReleaseAmount(new BigDecimal("50000"));
        releaseRequest.setReleaseReason("项目完成");
        releaseRequest.setReleasedBy("财务人员");

        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));
        when(qualityDepositRepository.save(any(QualityDeposit.class))).thenReturn(testDeposit);

        // When
        QualityDepositResponse response = qualityDepositManagementService.releaseQualityDeposit(1L, releaseRequest);

        // Then
        assertNotNull(response);
        verify(qualityDepositRepository).save(testDeposit);
        assertFalse(testDeposit.getIsActive());
        assertEquals(LocalDate.now(), testDeposit.getReleaseDate());
        assertEquals(new BigDecimal("50000"), testDeposit.getReleaseAmount());
    }

    @Test
    void testReleaseQualityDeposit_ExceedsDepositAmount_ThrowsException() {
        // Given
        QualityDepositReleaseRequest releaseRequest = new QualityDepositReleaseRequest();
        releaseRequest.setReleaseAmount(new BigDecimal("60000")); // 超过质保金总额
        releaseRequest.setReleaseReason("项目完成");

        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.releaseQualityDeposit(1L, releaseRequest));
        
        assertEquals("释放金额不能超过质保金总额", exception.getMessage());
    }

    @Test
    void testReleaseQualityDeposit_AlreadyReleased_ThrowsException() {
        // Given
        testDeposit.setReleaseDate(LocalDate.now());
        QualityDepositReleaseRequest releaseRequest = new QualityDepositReleaseRequest();
        releaseRequest.setReleaseAmount(new BigDecimal("50000"));

        when(qualityDepositRepository.findById(1L)).thenReturn(Optional.of(testDeposit));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
                () -> qualityDepositManagementService.releaseQualityDeposit(1L, releaseRequest));
        
        assertEquals("质保金已经释放", exception.getMessage());
    }

    @Test
    void testGetCustomerQualityDeposits_Success() {
        // Given
        List<QualityDeposit> deposits = Arrays.asList(testDeposit);
        when(qualityDepositRepository.findByCustomerId(1L)).thenReturn(deposits);

        // When
        List<QualityDepositResponse> responses = qualityDepositManagementService.getCustomerQualityDeposits(1L);

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(testDeposit.getId(), responses.get(0).getId());
    }

    @Test
    void testGetCustomerActiveQualityDeposits_Success() {
        // Given
        List<QualityDeposit> activeDeposits = Arrays.asList(testDeposit);
        when(qualityDepositRepository.findByCustomerIdAndIsActiveTrue(1L)).thenReturn(activeDeposits);

        // When
        List<QualityDepositResponse> responses = qualityDepositManagementService.getCustomerActiveQualityDeposits(1L);

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertTrue(responses.get(0).getIsActive());
    }

    @Test
    void testCalculateEffectiveDepositAmount_Success() {
        // Given
        LocalDate asOfDate = LocalDate.now().plusMonths(6);
        
        // 创建两个质保金：一个在指定日期前到期，一个在指定日期后到期
        QualityDeposit expiredDeposit = new QualityDeposit(
                testCustomer, new BigDecimal("30000"), asOfDate.minusDays(1), "CONTRACT002", "项目2");
        QualityDeposit validDeposit = new QualityDeposit(
                testCustomer, new BigDecimal("40000"), asOfDate.plusDays(1), "CONTRACT003", "项目3");
        
        List<QualityDeposit> activeDeposits = Arrays.asList(expiredDeposit, validDeposit);
        when(qualityDepositRepository.findByCustomerIdAndIsActiveTrue(1L)).thenReturn(activeDeposits);

        // When
        BigDecimal effectiveAmount = qualityDepositManagementService.calculateEffectiveDepositAmount(1L, asOfDate);

        // Then
        assertEquals(new BigDecimal("40000"), effectiveAmount); // 只有在指定日期后到期的质保金有效
    }

    @Test
    void testProcessExpiredQualityDeposits_Success() {
        // Given
        QualityDeposit expiredDeposit = new QualityDeposit(
                testCustomer, new BigDecimal("30000"), LocalDate.now().minusDays(1), "CONTRACT002", "过期项目");
        expiredDeposit.setId(2L);
        expiredDeposit.setIsActive(true);
        
        List<QualityDeposit> expiredDeposits = Arrays.asList(expiredDeposit);
        when(qualityDepositRepository.findExpiredActiveDeposits(any(LocalDate.class))).thenReturn(expiredDeposits);
        when(qualityDepositRepository.save(any(QualityDeposit.class))).thenReturn(expiredDeposit);

        // When
        qualityDepositManagementService.processExpiredQualityDeposits();

        // Then
        verify(qualityDepositRepository).save(expiredDeposit);
        assertFalse(expiredDeposit.getIsActive());
        assertTrue(expiredDeposit.getRemarks().contains("自动处理: 质保金已到期"));
    }

    @Test
    void testCalculateCustomerTotalDeposit_Success() {
        // Given
        BigDecimal expectedTotal = new BigDecimal("100000");
        when(qualityDepositRepository.calculateTotalActiveDepositByCustomerId(1L)).thenReturn(expectedTotal);

        // When
        BigDecimal actualTotal = qualityDepositManagementService.calculateCustomerTotalDeposit(1L);

        // Then
        assertEquals(expectedTotal, actualTotal);
    }

    @Test
    void testGetQualityDepositsByContract_Success() {
        // Given
        List<QualityDeposit> deposits = Arrays.asList(testDeposit);
        when(qualityDepositRepository.findByContractNumber("CONTRACT001")).thenReturn(deposits);

        // When
        List<QualityDepositResponse> responses = qualityDepositManagementService.getQualityDepositsByContract("CONTRACT001");

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("CONTRACT001", responses.get(0).getContractNumber());
    }
}