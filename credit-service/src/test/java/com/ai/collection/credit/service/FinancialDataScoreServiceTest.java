package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 财务数据评分服务测试类
 */
@ExtendWith(MockitoExtension.class)
class FinancialDataScoreServiceTest {

    @InjectMocks
    private FinancialDataScoreService financialDataScoreService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("TEST001");
        testCustomer.setCustomerName("测试客户");
    }

    @Test
    void testCalculateScore_StrategicPartner_HasFinancialData() {
        // Given
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("15000000")); // 1500万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 80, "战略客户财务数据评分应该较高");
        assertTrue(score <= 100, "分数不应超过100");
    }

    @Test
    void testCalculateScore_LongTermPartner_HasFinancialData() {
        // Given
        testCustomer.setCustomerType(CustomerType.LONG_TERM_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("8000000")); // 800万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 75, "长期合作客户财务数据评分应该良好");
        assertTrue(score <= 95, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_RegularCustomer_HighPurchase_HasFinancialData() {
        // Given - 普通客户但采购金额超过100万
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("2000000")); // 200万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 70, "高采购金额的普通客户应有财务数据评分");
        assertTrue(score <= 90, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_RegularCustomer_LowPurchase_NoFinancialData() {
        // Given - 普通客户但采购金额低于100万
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("500000")); // 50万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNull(score, "低采购金额的普通客户通常没有财务数据");
    }

    @Test
    void testCalculateScore_NewCustomer_NoFinancialData() {
        // Given
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("500000")); // 50万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNull(score, "新客户通常没有财务数据");
    }

    @Test
    void testCalculateScore_RiskWarningCustomer_NoFinancialData() {
        // Given
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("100000")); // 10万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNull(score, "风险预警客户通常没有财务数据");
    }

    @Test
    void testCalculateScore_HighAnnualPurchase_BetterFinancialHealth() {
        // Given - 测试采购金额对财务健康度的影响
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);

        // 超高采购金额
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("15000000")); // 1500万
        Integer veryHighAmountScore = financialDataScoreService.calculateScore(testCustomer);

        // 高采购金额
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("8000000")); // 800万
        Integer highAmountScore = financialDataScoreService.calculateScore(testCustomer);

        // 中等采购金额
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("2000000")); // 200万
        Integer mediumAmountScore = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(veryHighAmountScore >= highAmountScore, "超高采购金额客户财务健康度应更好");
        assertTrue(highAmountScore >= mediumAmountScore, "高采购金额客户财务健康度应比中等采购金额客户更好");
    }

    @Test
    void testCalculateScore_NullAnnualPurchase_HandledGracefully() {
        // Given
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        testCustomer.setAnnualPurchaseAmount(null); // 没有采购金额数据

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        // 战略客户即使没有采购金额数据也应该有财务数据评分
        assertNotNull(score);
        assertTrue(score >= 70 && score <= 100, "战略客户即使没有采购金额也应有基础财务评分");
    }

    @Test
    void testHasFinancialData_DifferentCustomerTypes() {
        // Given & When & Then
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));

        // 战略客户应该有财务数据
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        Integer strategicScore = financialDataScoreService.calculateScore(testCustomer);
        assertNotNull(strategicScore, "战略客户应该有财务数据");

        // 长期合作客户应该有财务数据
        testCustomer.setCustomerType(CustomerType.LONG_TERM_PARTNER);
        Integer longTermScore = financialDataScoreService.calculateScore(testCustomer);
        assertNotNull(longTermScore, "长期合作客户应该有财务数据");

        // 新客户通常没有财务数据
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        Integer newCustomerScore = financialDataScoreService.calculateScore(testCustomer);
        assertNull(newCustomerScore, "新客户通常没有财务数据");

        // 风险客户通常没有财务数据
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        Integer riskScore = financialDataScoreService.calculateScore(testCustomer);
        assertNull(riskScore, "风险客户通常没有财务数据");
    }

    @Test
    void testCalculateScore_FinancialHealthScore_ReflectsCustomerType() {
        // Given - 测试不同客户类型的财务健康度评分差异
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("5000000")); // 500万

        // 战略客户
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        Integer strategicScore = financialDataScoreService.calculateScore(testCustomer);

        // 长期合作客户
        testCustomer.setCustomerType(CustomerType.LONG_TERM_PARTNER);
        Integer longTermScore = financialDataScoreService.calculateScore(testCustomer);

        // 普通客户
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        Integer regularScore = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(strategicScore >= longTermScore, "战略客户财务健康度应不低于长期合作客户");
        assertTrue(longTermScore >= regularScore, "长期合作客户财务健康度应不低于普通客户");
    }

    @Test
    void testCalculateScore_DebtRatioScore_DiffersByCustomerType() {
        // Given - 测试不同客户类型的资产负债率评分
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("3000000")); // 300万

        // 战略客户资产负债率通常较低
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        Integer strategicScore = financialDataScoreService.calculateScore(testCustomer);

        // 普通客户资产负债率中等
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        Integer regularScore = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(strategicScore >= regularScore, "战略客户资产负债率评分应不低于普通客户");
    }

    @Test
    void testCalculateScore_CashFlowScore_ReflectsCustomerSize() {
        // Given - 测试现金流评分反映客户规模
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);

        // 大客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("15000000")); // 1500万
        Integer largeCustomerScore = financialDataScoreService.calculateScore(testCustomer);

        // 中等客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("3000000")); // 300万
        Integer mediumCustomerScore = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(largeCustomerScore >= mediumCustomerScore, "大客户现金流评分应不低于中等客户");
    }

    @Test
    void testCalculateScore_ExceptionHandling_ReturnsNull() {
        // Given - 创建一个可能导致异常的场景
        testCustomer = null;

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNull(score, "异常情况下应返回null，不影响总分计算");
    }

    @Test
    void testCalculateScore_WeightedCalculation_ReflectsAllDimensions() {
        // Given - 验证加权计算逻辑
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("10000000")); // 1000万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        // 财务数据评分应该综合考虑财务健康度(40%)、资产负债率(30%)、现金流(30%)
        // 对于战略客户，分数应该在较高范围内
        assertTrue(score >= 80 && score <= 100, "战略客户财务数据综合评分应在较高范围内");
    }

    @Test
    void testCalculateScore_OptionalNature_DoesNotAffectOtherScores() {
        // Given - 验证财务数据是可选的，不影响其他维度计算
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("200000")); // 20万

        // When
        Integer score = financialDataScoreService.calculateScore(testCustomer);

        // Then
        assertNull(score, "财务数据是可选的，没有数据时应返回null");
        // 这样在总分计算时，只会考虑内部交易(55%)和外部舆情(25%)的权重
        // 财务数据的20%权重会被忽略，其他两个维度的权重会相应调整
    }
}