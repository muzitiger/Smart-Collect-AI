package com.ai.collection.credit.service;

import com.ai.collection.common.entity.*;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.credit.dto.CreditCalculationResult;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 信用分计算服务测试类
 */
@ExtendWith(MockitoExtension.class)
class CreditScoreCalculationServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CreditScoreRepository creditScoreRepository;

    @Mock
    private CreditHistoryRepository creditHistoryRepository;

    @Mock
    private InternalTransactionScoreService internalTransactionScoreService;

    @Mock
    private ExternalReputationScoreService externalReputationScoreService;

    @Mock
    private FinancialDataScoreService financialDataScoreService;

    @InjectMocks
    private CreditScoreCalculationService creditScoreCalculationService;

    private Customer testCustomer;
    private CreditScore existingCreditScore;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("TEST001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.C);
        testCustomer.setPaymentTermDays(60);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));

        // 创建现有信用分记录
        existingCreditScore = new CreditScore();
        existingCreditScore.setId(1L);
        existingCreditScore.setCustomer(testCustomer);
        existingCreditScore.setScore(60);
        existingCreditScore.setCreditLevel(CreditLevel.C);
        existingCreditScore.setIsCurrent(true);
    }

    @Test
    void testCalculateCreditScore_NewCustomer_Success() {
        // Given
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.empty());
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(75);
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(80);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(70);

        // When
        CreditCalculationResult result = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(75, result.getCreditScore()); // 75*0.55 + 80*0.25 + 70*0.20 = 75.25 ≈ 75
        assertEquals(CreditLevel.B, result.getCreditLevel());
        assertNotNull(result.getCalculationDetails());
        assertNotNull(result.getCalculatedAt());

        // 验证保存操作
        verify(creditScoreRepository, times(1)).save(any(CreditScore.class));
        verify(creditHistoryRepository, times(1)).save(any(CreditHistory.class));
        verify(customerRepository, times(1)).save(testCustomer);
    }

    @Test
    void testCalculateCreditScore_ExistingCustomer_Success() {
        // Given
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.of(existingCreditScore));
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(85);
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(90);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(80);

        // When
        CreditCalculationResult result = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(86, result.getCreditScore()); // 85*0.55 + 90*0.25 + 80*0.20 = 85.25 ≈ 85
        assertEquals(CreditLevel.B, result.getCreditLevel());

        // 验证旧记录被标记为非当前
        verify(creditScoreRepository, times(1)).save(existingCreditScore);
        assertTrue(existingCreditScore.getIsCurrent() == false);

        // 验证新记录保存
        verify(creditScoreRepository, times(2)).save(any(CreditScore.class));
        verify(creditHistoryRepository, times(1)).save(any(CreditHistory.class));
    }

    @Test
    void testCalculateCreditScore_OnlyInternalScore_Success() {
        // Given - 只有内部交易数据，外部数据为null
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.empty());
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(80);
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(null);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(null);

        // When
        CreditCalculationResult result = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);

        // Then
        assertNotNull(result);
        assertEquals(44, result.getCreditScore()); // 80*0.55 = 44
        assertEquals(CreditLevel.D, result.getCreditLevel());
    }

    @Test
    void testCalculateCreditScore_CustomerNotFound_ThrowsException() {
        // Given
        Long customerId = 999L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        });

        assertEquals("客户不存在: " + customerId, exception.getMessage());
    }

    @Test
    void testManualAdjustCreditScore_Success() {
        // Given
        Long customerId = 1L;
        Integer newScore = 95;
        String reason = "客户提供了额外担保";
        String adjustedBy = "MANAGER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.of(existingCreditScore));

        // When
        CreditCalculationResult result = creditScoreCalculationService.manualAdjustCreditScore(
            customerId, newScore, reason, adjustedBy);

        // Then
        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals(newScore, result.getCreditScore());
        assertEquals(CreditLevel.A, result.getCreditLevel());

        // 验证历史记录
        verify(creditHistoryRepository, times(1)).save(any(CreditHistory.class));
        verify(customerRepository, times(1)).save(testCustomer);
    }

    @Test
    void testManualAdjustCreditScore_InvalidScore_ThrowsException() {
        // Given
        Long customerId = 1L;
        Integer invalidScore = 150; // 超出范围
        String reason = "测试";
        String adjustedBy = "MANAGER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            creditScoreCalculationService.manualAdjustCreditScore(customerId, invalidScore, reason, adjustedBy);
        });

        assertEquals("信用分必须在0-100之间", exception.getMessage());
    }

    @Test
    void testCreditLevelAutoAdjustment() {
        // Given - 测试不同分数对应的等级
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.empty());
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(null);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(null);

        // Test A级 (90分以上)
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(95);
        CreditCalculationResult resultA = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        assertEquals(CreditLevel.A, resultA.getCreditLevel());
        assertEquals(120, resultA.getPaymentTermDays());

        // Test B级 (75-89分)
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(80);
        CreditCalculationResult resultB = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        assertEquals(CreditLevel.B, resultB.getCreditLevel());
        assertEquals(90, resultB.getPaymentTermDays());

        // Test C级 (60-74分)
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(65);
        CreditCalculationResult resultC = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        assertEquals(CreditLevel.C, resultC.getCreditLevel());
        assertEquals(60, resultC.getPaymentTermDays());

        // Test D级 (45-59分)
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(50);
        CreditCalculationResult resultD = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        assertEquals(CreditLevel.D, resultD.getCreditLevel());
        assertEquals(30, resultD.getPaymentTermDays());

        // Test E级 (45分以下)
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(30);
        CreditCalculationResult resultE = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
        assertEquals(CreditLevel.E, resultE.getCreditLevel());
        assertEquals(0, resultE.getPaymentTermDays());
    }

    @Test
    void testCalculationDetailsGeneration() {
        // Given
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.empty());
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(75);
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(80);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(70);

        // When
        CreditCalculationResult result = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);

        // Then
        CreditScoreCalculation details = result.getCalculationDetails();
        assertNotNull(details);
        assertEquals(Integer.valueOf(75), details.getInternalTransactionScore());
        assertEquals(Integer.valueOf(80), details.getExternalReputationScore());
        assertEquals(Integer.valueOf(70), details.getFinancialDataScore());
        assertEquals(Integer.valueOf(75), details.getTotalScore()); // 75*0.55 + 80*0.25 + 70*0.20 = 75.25 ≈ 75
        assertNotNull(details.getCalculatedAt());
        assertTrue(details.getCalculationDetails().contains("内部交易得分: 75"));
        assertTrue(details.getCalculationDetails().contains("外部舆情得分: 80"));
        assertTrue(details.getCalculationDetails().contains("财务数据得分: 70"));
    }

    @Test
    void testCreditHistoryRecording() {
        // Given
        Long customerId = 1L;
        String calculatedBy = "TEST_USER";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));
        when(creditScoreRepository.findCurrentByCustomerId(customerId)).thenReturn(Optional.of(existingCreditScore));
        when(internalTransactionScoreService.calculateScore(testCustomer)).thenReturn(85);
        when(externalReputationScoreService.calculateScore(testCustomer)).thenReturn(90);
        when(financialDataScoreService.calculateScore(testCustomer)).thenReturn(null);

        // When
        creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);

        // Then - 验证历史记录保存
        verify(creditHistoryRepository, times(1)).save(argThat(history -> 
            history.getCustomer().equals(testCustomer) &&
            history.getOldCreditScore().equals(60) &&
            history.getNewCreditScore().equals(69) && // 85*0.55 + 90*0.25 = 69.25 ≈ 69
            history.getOldCreditLevel().equals(CreditLevel.C) &&
            history.getNewCreditLevel().equals(CreditLevel.C) &&
            history.getChangeType().equals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION) &&
            history.getChangedBy().equals(calculatedBy)
        ));
    }
}