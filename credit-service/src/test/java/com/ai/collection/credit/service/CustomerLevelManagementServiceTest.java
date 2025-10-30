package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.credit.dto.CreditLevelChangeNotification;
import com.ai.collection.credit.dto.CreditRepairRequest;
import com.ai.collection.credit.dto.CreditRepairResult;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 客户等级管理服务测试类
 */
@ExtendWith(MockitoExtension.class)
class CustomerLevelManagementServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CreditScoreRepository creditScoreRepository;

    @Mock
    private CreditHistoryRepository creditHistoryRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CustomerLevelManagementService customerLevelManagementService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.NEW_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setCreditLevel(CreditLevel.E);
        testCustomer.setCreditScore(30);
        testCustomer.setIsActive(true);
    }

    @Test
    void testAssignInitialCreditLevel_NewCustomer() {
        // Given
        Customer newCustomer = new Customer("CUST002", "新客户", CustomerType.NEW_CUSTOMER);
        newCustomer.setId(2L);

        // When
        CreditLevel result = customerLevelManagementService.assignInitialCreditLevel(newCustomer);

        // Then
        assertEquals(CreditLevel.E, result);
        assertEquals(CreditLevel.E, newCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(30), newCustomer.getCreditScore());
        
        verify(creditHistoryRepository).save(any(CreditHistory.class));
        verify(creditScoreRepository).save(any(CreditScore.class));
        verify(eventPublisher).publishEvent(any(CreditLevelChangeNotification.class));
    }

    @Test
    void testAssignInitialCreditLevel_StrategicPartner() {
        // Given
        Customer strategicCustomer = new Customer("CUST003", "战略客户", CustomerType.STRATEGIC_PARTNER);
        strategicCustomer.setId(3L);

        // When
        CreditLevel result = customerLevelManagementService.assignInitialCreditLevel(strategicCustomer);

        // Then
        assertEquals(CreditLevel.B, result);
        assertEquals(CreditLevel.B, strategicCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(75), strategicCustomer.getCreditScore());
    }

    @Test
    void testAssignInitialCreditLevel_LongTermPartner() {
        // Given
        Customer longTermCustomer = new Customer("CUST004", "长期合作客户", CustomerType.LONG_TERM_PARTNER);
        longTermCustomer.setId(4L);

        // When
        CreditLevel result = customerLevelManagementService.assignInitialCreditLevel(longTermCustomer);

        // Then
        assertEquals(CreditLevel.C, result);
        assertEquals(CreditLevel.C, longTermCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(60), longTermCustomer.getCreditScore());
    }

    @Test
    void testAssignInitialCreditLevel_RegularCustomer() {
        // Given
        Customer regularCustomer = new Customer("CUST005", "普通客户", CustomerType.REGULAR_CUSTOMER);
        regularCustomer.setId(5L);

        // When
        CreditLevel result = customerLevelManagementService.assignInitialCreditLevel(regularCustomer);

        // Then
        assertEquals(CreditLevel.D, result);
        assertEquals(CreditLevel.D, regularCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(45), regularCustomer.getCreditScore());
    }

    @Test
    void testUpdateCustomerLevelByScore_LevelUpgrade() {
        // Given
        Long customerId = 1L;
        Integer newScore = 80; // 应该升级到B级
        String updatedBy = "TEST_USER";
        
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));

        // When
        boolean result = customerLevelManagementService.updateCustomerLevelByScore(customerId, newScore, updatedBy);

        // Then
        assertTrue(result);
        assertEquals(CreditLevel.B, testCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(80), testCustomer.getCreditScore());
        
        verify(customerRepository).save(testCustomer);
        verify(creditHistoryRepository).save(any(CreditHistory.class));
        verify(eventPublisher).publishEvent(any(CreditLevelChangeNotification.class));
    }

    @Test
    void testUpdateCustomerLevelByScore_LevelDowngrade() {
        // Given
        testCustomer.setCreditLevel(CreditLevel.B);
        testCustomer.setCreditScore(75);
        
        Long customerId = 1L;
        Integer newScore = 40; // 应该降级到E级 (40 < 45)
        String updatedBy = "TEST_USER";
        
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));

        // When
        boolean result = customerLevelManagementService.updateCustomerLevelByScore(customerId, newScore, updatedBy);

        // Then
        assertTrue(result);
        assertEquals(CreditLevel.E, testCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(40), testCustomer.getCreditScore());
        
        verify(customerRepository).save(testCustomer);
        verify(creditHistoryRepository).save(any(CreditHistory.class));
        verify(eventPublisher).publishEvent(any(CreditLevelChangeNotification.class));
    }

    @Test
    void testUpdateCustomerLevelByScore_NoChange() {
        // Given
        Long customerId = 1L;
        Integer newScore = 30; // 相同分数，无变化
        String updatedBy = "TEST_USER";
        
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(testCustomer));

        // When
        boolean result = customerLevelManagementService.updateCustomerLevelByScore(customerId, newScore, updatedBy);

        // Then
        assertFalse(result);
        
        verify(customerRepository, never()).save(any());
        verify(creditHistoryRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void testUpdateCustomerLevelByScore_CustomerNotFound() {
        // Given
        Long customerId = 999L;
        Integer newScore = 80;
        String updatedBy = "TEST_USER";
        
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When
        boolean result = customerLevelManagementService.updateCustomerLevelByScore(customerId, newScore, updatedBy);

        // Then
        assertFalse(result);
        
        verify(customerRepository, never()).save(any());
        verify(creditHistoryRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void testRepairCreditScore_PaymentImprovement_Success() {
        // Given
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT, 
            "客户付款行为显著改善", 
            "ADMIN"
        );
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            eq(testCustomer), eq(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT), any(LocalDateTime.class)))
            .thenReturn(0L);

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(30), result.getOldScore());
        assertEquals(Integer.valueOf(40), result.getNewScore());
        assertEquals(Integer.valueOf(10), result.getScoreImprovement());
        assertEquals(CreditLevel.E, result.getNewLevel()); // 40分仍然是E级
        
        verify(customerRepository).save(testCustomer);
        verify(creditHistoryRepository).save(any(CreditHistory.class));
    }

    @Test
    void testRepairCreditScore_BusinessGrowth_Success() {
        // Given
        testCustomer.setAnnualPurchaseAmount(BigDecimal.valueOf(2000000)); // 满足业务增长条件
        
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.BUSINESS_GROWTH, 
            "客户业务规模显著增长", 
            "ADMIN"
        );
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            eq(testCustomer), eq(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT), any(LocalDateTime.class)))
            .thenReturn(0L);

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(30), result.getOldScore());
        assertEquals(Integer.valueOf(45), result.getNewScore());
        assertEquals(Integer.valueOf(15), result.getScoreImprovement());
        assertEquals(CreditLevel.D, result.getNewLevel());
    }

    @Test
    void testRepairCreditScore_ExternalGuarantee_Success() {
        // Given
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.EXTERNAL_GUARANTEE, 
            "提供银行担保函", 
            "ADMIN"
        );
        request.setSupportingDocuments(Arrays.asList("guarantee_letter.pdf"));
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            eq(testCustomer), eq(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT), any(LocalDateTime.class)))
            .thenReturn(0L);

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(30), result.getOldScore());
        assertEquals(Integer.valueOf(50), result.getNewScore());
        assertEquals(Integer.valueOf(20), result.getScoreImprovement());
        assertEquals(CreditLevel.D, result.getNewLevel());
    }

    @Test
    void testRepairCreditScore_CustomerNotFound() {
        // Given
        CreditRepairRequest request = new CreditRepairRequest(
            999L, 
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT, 
            "测试", 
            "ADMIN"
        );
        
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("客户不存在", result.getMessage());
    }

    @Test
    void testRepairCreditScore_ExceedRepairLimit() {
        // Given
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT, 
            "测试", 
            "ADMIN"
        );
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            eq(testCustomer), eq(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT), any(LocalDateTime.class)))
            .thenReturn(2L); // 已达到年度修复上限

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("不满足信用修复条件", result.getMessage());
    }

    @Test
    void testRepairCreditScore_InactiveCustomer() {
        // Given
        testCustomer.setIsActive(false);
        
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT, 
            "测试", 
            "ADMIN"
        );
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertFalse(result.isSuccess());
        assertEquals("不满足信用修复条件", result.getMessage());
    }

    @Test
    void testBatchUpdateCustomerLevels() {
        // Given
        Customer customer1 = new Customer("CUST001", "客户1", CustomerType.NEW_CUSTOMER);
        customer1.setId(1L);
        customer1.setCreditScore(80);
        customer1.setCreditLevel(CreditLevel.E);
        customer1.setIsActive(true);
        
        Customer customer2 = new Customer("CUST002", "客户2", CustomerType.REGULAR_CUSTOMER);
        customer2.setId(2L);
        customer2.setCreditScore(65);
        customer2.setCreditLevel(CreditLevel.D);
        customer2.setIsActive(true);
        
        List<Customer> customers = Arrays.asList(customer1, customer2);
        
        when(customerRepository.findAllActiveCustomers()).thenReturn(customers);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer1));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer2));

        // When
        customerLevelManagementService.batchUpdateCustomerLevels();

        // Then
        verify(customerRepository).findAllActiveCustomers();
        verify(customerRepository, atLeast(2)).save(any(Customer.class));
        verify(creditHistoryRepository, atLeast(2)).save(any(CreditHistory.class));
    }

    @Test
    void testScoreCapAt100() {
        // Given
        testCustomer.setCreditScore(95); // 接近满分
        
        CreditRepairRequest request = new CreditRepairRequest(
            1L, 
            CreditRepairRequest.RepairType.EXTERNAL_GUARANTEE, 
            "提供担保", 
            "ADMIN"
        );
        request.setSupportingDocuments(Arrays.asList("guarantee.pdf"));
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(creditHistoryRepository.countByCustomerAndChangeTypeAndChangeDateAfter(
            eq(testCustomer), eq(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT), any(LocalDateTime.class)))
            .thenReturn(0L);

        // When
        CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

        // Then
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(95), result.getOldScore());
        assertEquals(Integer.valueOf(100), result.getNewScore()); // 不超过100分
        assertEquals(Integer.valueOf(5), result.getScoreImprovement());
    }
}