package com.ai.collection.collection.service;

import com.ai.collection.collection.repository.OverdueAccountRepository;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 逾期检测服务测试类
 */
@ExtendWith(MockitoExtension.class)
class OverdueDetectionServiceTest {

    @Mock
    private OverdueAccountRepository overdueAccountRepository;

    @Mock
    private CollectionTaskGenerationService collectionTaskGenerationService;

    @InjectMocks
    private OverdueDetectionService overdueDetectionService;

    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setCreditLevel(CreditLevel.C);

        // 创建测试逾期账户
        testOverdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER001",
                new BigDecimal("10000"),
                new BigDecimal("8000"),
                LocalDate.now().minusDays(20),
                20
        );
        testOverdueAccount.setId(1L);
    }

    @Test
    void testDetectAndProcessOverdueAccounts() {
        // 准备测试数据
        List<OverdueAccount> needsUpdateAccounts = Arrays.asList(testOverdueAccount);
        List<OverdueAccount> needsCollectionAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findAccountsNeedingOverdueDaysUpdate())
                .thenReturn(needsUpdateAccounts);
        when(overdueAccountRepository.findAccountsNeedingCollection(any(), any(), any(), any()))
                .thenReturn(needsCollectionAccounts);
        when(overdueAccountRepository.save(any(OverdueAccount.class)))
                .thenReturn(testOverdueAccount);

        // 执行测试
        overdueDetectionService.detectAndProcessOverdueAccounts();

        // 验证调用
        verify(overdueAccountRepository).findAccountsNeedingOverdueDaysUpdate();
        verify(overdueAccountRepository).findAccountsNeedingCollection(any(), any(), any(), any());
        verify(overdueAccountRepository).save(testOverdueAccount);
        verify(collectionTaskGenerationService).generateCollectionTaskIfNeeded(testOverdueAccount);
    }

    @Test
    void testCheckCustomerOverdueStatus() {
        // 准备测试数据
        Long customerId = 1L;
        List<OverdueAccount> expectedAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findActiveByCustomerId(customerId))
                .thenReturn(expectedAccounts);

        // 执行测试
        List<OverdueAccount> result = overdueDetectionService.checkCustomerOverdueStatus(customerId);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testOverdueAccount, result.get(0));
        verify(overdueAccountRepository).findActiveByCustomerId(customerId);
    }

    @Test
    void testGetCustomerTotalOverdueAmount() {
        // 准备测试数据
        Long customerId = 1L;
        BigDecimal expectedAmount = new BigDecimal("15000");

        // 模拟repository调用
        when(overdueAccountRepository.getTotalOverdueAmountByCustomerId(customerId))
                .thenReturn(expectedAmount);

        // 执行测试
        BigDecimal result = overdueDetectionService.getCustomerTotalOverdueAmount(customerId);

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedAmount, result);
        verify(overdueAccountRepository).getTotalOverdueAmountByCustomerId(customerId);
    }

    @Test
    void testFindHighRiskOverdueAccounts() {
        // 准备测试数据
        List<OverdueAccount> longOverdueAccounts = Arrays.asList(testOverdueAccount);
        List<OverdueAccount> highAmountAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findAccountsOverdueLongerThan(90))
                .thenReturn(longOverdueAccounts);
        when(overdueAccountRepository.findTopOverdueAccountsByAmount(any()))
                .thenReturn(highAmountAccounts);

        // 执行测试
        List<OverdueAccount> result = overdueDetectionService.findHighRiskOverdueAccounts();

        // 验证结果
        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(overdueAccountRepository).findAccountsOverdueLongerThan(90);
        verify(overdueAccountRepository).findTopOverdueAccountsByAmount(any());
    }

    @Test
    void testFindWhitelistedOverdueAccounts() {
        // 准备测试数据
        List<OverdueAccount> expectedAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findWhitelistedOverdueAccounts())
                .thenReturn(expectedAccounts);

        // 执行测试
        List<OverdueAccount> result = overdueDetectionService.findWhitelistedOverdueAccounts();

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedAccounts, result);
        verify(overdueAccountRepository).findWhitelistedOverdueAccounts();
    }

    @Test
    void testFindAccountsWithQualityDeposit() {
        // 准备测试数据
        List<OverdueAccount> expectedAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findAccountsWithQualityDeposit())
                .thenReturn(expectedAccounts);

        // 执行测试
        List<OverdueAccount> result = overdueDetectionService.findAccountsWithQualityDeposit();

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedAccounts, result);
        verify(overdueAccountRepository).findAccountsWithQualityDeposit();
    }

    @Test
    void testFindAccountsByOverdueDaysRange() {
        // 准备测试数据
        Integer minDays = 10;
        Integer maxDays = 30;
        BigDecimal minAmount = new BigDecimal("1000");
        List<OverdueAccount> expectedAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findByOverdueDaysRangeAndMinAmount(minDays, maxDays, minAmount))
                .thenReturn(expectedAccounts);

        // 执行测试
        List<OverdueAccount> result = overdueDetectionService.findAccountsByOverdueDaysRange(
                minDays, maxDays, minAmount);

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedAccounts, result);
        verify(overdueAccountRepository).findByOverdueDaysRangeAndMinAmount(minDays, maxDays, minAmount);
    }

    @Test
    void testGetOverdueDetectionStats() {
        // 准备测试数据
        List<OverdueAccount> allAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findAll()).thenReturn(allAccounts);

        // 执行测试
        OverdueDetectionService.OverdueDetectionStats stats = 
                overdueDetectionService.getOverdueDetectionStats();

        // 验证结果
        assertNotNull(stats);
        assertTrue(stats.getTotalOverdueAccounts() >= 0);
        assertNotNull(stats.getTotalOverdueAmount());
        assertNotNull(stats.getLastDetectionTime());
        verify(overdueAccountRepository).findAll();
    }

    @Test
    void testManualOverdueDetection() {
        // 准备测试数据
        List<OverdueAccount> needsUpdateAccounts = Arrays.asList(testOverdueAccount);
        List<OverdueAccount> needsCollectionAccounts = Arrays.asList(testOverdueAccount);

        // 模拟repository调用
        when(overdueAccountRepository.findAccountsNeedingOverdueDaysUpdate())
                .thenReturn(needsUpdateAccounts);
        when(overdueAccountRepository.findAccountsNeedingCollection(any(), any(), any(), any()))
                .thenReturn(needsCollectionAccounts);
        when(overdueAccountRepository.save(any(OverdueAccount.class)))
                .thenReturn(testOverdueAccount);

        // 执行测试
        assertDoesNotThrow(() -> overdueDetectionService.manualOverdueDetection());

        // 验证调用
        verify(overdueAccountRepository).findAccountsNeedingOverdueDaysUpdate();
        verify(overdueAccountRepository).findAccountsNeedingCollection(any(), any(), any(), any());
        verify(collectionTaskGenerationService).generateCollectionTaskIfNeeded(testOverdueAccount);
    }
}