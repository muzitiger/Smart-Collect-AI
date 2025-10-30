package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用分计算基础测试
 */
class CreditScoreCalculationBasicTest {

    private InternalTransactionScoreService internalTransactionScoreService;
    private ExternalReputationScoreService externalReputationScoreService;
    private FinancialDataScoreService financialDataScoreService;

    @BeforeEach
    void setUp() {
        internalTransactionScoreService = new InternalTransactionScoreService();
        externalReputationScoreService = new ExternalReputationScoreService();
        financialDataScoreService = new FinancialDataScoreService();
    }

    @Test
    void testInternalTransactionScoreCalculation() {
        // Given
        Customer customer = createTestCustomer(CustomerType.STRATEGIC_PARTNER, new BigDecimal("10000000"));

        // When
        Integer score = internalTransactionScoreService.calculateScore(customer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100, "内部交易得分应在0-100范围内");
        assertTrue(score >= 80, "战略客户内部交易得分应较高");
    }

    @Test
    void testExternalReputationScoreCalculation() {
        // Given
        Customer customer = createTestCustomer(CustomerType.REGULAR_CUSTOMER, new BigDecimal("2000000"));

        // When
        Integer score = externalReputationScoreService.calculateScore(customer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100, "外部舆情得分应在0-100范围内");
        assertTrue(score >= 60, "普通客户外部舆情得分应中等");
    }

    @Test
    void testFinancialDataScoreCalculation() {
        // Given
        Customer strategicCustomer = createTestCustomer(CustomerType.STRATEGIC_PARTNER, new BigDecimal("15000000"));
        Customer newCustomer = createTestCustomer(CustomerType.NEW_CUSTOMER, new BigDecimal("500000"));

        // When
        Integer strategicScore = financialDataScoreService.calculateScore(strategicCustomer);
        Integer newScore = financialDataScoreService.calculateScore(newCustomer);

        // Then
        assertNotNull(strategicScore, "战略客户应有财务数据评分");
        assertTrue(strategicScore >= 70, "战略客户财务数据评分应较高");
        
        assertNull(newScore, "新客户通常没有财务数据评分");
    }

    @Test
    void testScoreConsistency() {
        // Given
        Customer customer = createTestCustomer(CustomerType.REGULAR_CUSTOMER, new BigDecimal("1000000"));

        // When - 多次计算同一客户
        Integer score1 = internalTransactionScoreService.calculateScore(customer);
        Integer score2 = internalTransactionScoreService.calculateScore(customer);

        // Then
        assertEquals(score1, score2, "相同条件下计算结果应一致");
    }

    @Test
    void testDifferentCustomerTypes() {
        // Given
        Customer strategic = createTestCustomer(CustomerType.STRATEGIC_PARTNER, new BigDecimal("10000000"));
        Customer regular = createTestCustomer(CustomerType.REGULAR_CUSTOMER, new BigDecimal("2000000"));
        Customer risk = createTestCustomer(CustomerType.RISK_WARNING_CUSTOMER, new BigDecimal("100000"));

        // When
        Integer strategicScore = internalTransactionScoreService.calculateScore(strategic);
        Integer regularScore = internalTransactionScoreService.calculateScore(regular);
        Integer riskScore = internalTransactionScoreService.calculateScore(risk);

        // Then
        assertTrue(strategicScore > regularScore, "战略客户得分应高于普通客户");
        assertTrue(regularScore > riskScore, "普通客户得分应高于风险客户");
    }

    private Customer createTestCustomer(CustomerType type, BigDecimal annualAmount) {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerCode("TEST001");
        customer.setCustomerName("测试客户");
        customer.setCustomerType(type);
        customer.setAnnualPurchaseAmount(annualAmount);
        customer.setCooperationStartDate(LocalDate.now().minusYears(2));
        return customer;
    }
}