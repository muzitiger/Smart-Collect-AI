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
 * 外部舆情数据评分服务测试类
 */
@ExtendWith(MockitoExtension.class)
class ExternalReputationScoreServiceTest {

    @InjectMocks
    private ExternalReputationScoreService externalReputationScoreService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("TEST001");
        testCustomer.setCustomerName("测试客户");
    }

    @Test
    void testCalculateScore_StrategicPartner_HighScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("15000000")); // 1500万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 85, "战略客户外部舆情评分应该较高");
        assertTrue(score <= 100, "分数不应超过100");
    }

    @Test
    void testCalculateScore_LongTermPartner_GoodScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.LONG_TERM_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("8000000")); // 800万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 75, "长期合作客户外部舆情评分应该良好");
        assertTrue(score <= 95, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_RegularCustomer_MediumScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("2000000")); // 200万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 65, "普通客户外部舆情评分应该中等");
        assertTrue(score <= 85, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_NewCustomer_ModerateScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("500000")); // 50万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 55, "新客户外部舆情评分应该中等偏下");
        assertTrue(score <= 75, "新客户分数应相对保守");
    }

    @Test
    void testCalculateScore_RiskWarningCustomer_LowScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("100000")); // 10万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 20, "风险客户外部舆情评分应较低");
        assertTrue(score <= 50, "风险客户分数应明显偏低");
    }

    @Test
    void testCalculateScore_HighAnnualPurchase_BetterIndustryReputation() {
        // Given - 测试采购金额对行业信誉度的影响
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);

        // 高采购金额客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("12000000")); // 1200万
        Integer highAmountScore = externalReputationScoreService.calculateScore(testCustomer);

        // 中等采购金额客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("800000")); // 80万
        Integer mediumAmountScore = externalReputationScoreService.calculateScore(testCustomer);

        // 低采购金额客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("50000")); // 5万
        Integer lowAmountScore = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(highAmountScore >= mediumAmountScore, "高采购金额客户行业信誉度应更好");
        assertTrue(mediumAmountScore >= lowAmountScore, "中等采购金额客户行业信誉度应比低采购金额客户更好");
    }

    @Test
    void testCalculateScore_NullAnnualPurchase_HandledGracefully() {
        // Given
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(null); // 没有采购金额数据

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100, "即使没有采购金额数据也应返回有效分数");
    }

    @Test
    void testCalculateScore_ScoreRange_AlwaysValid() {
        // Given - 测试各种客户类型的分数都在有效范围内
        CustomerType[] customerTypes = CustomerType.values();

        for (CustomerType customerType : customerTypes) {
            testCustomer.setCustomerType(customerType);
            testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));

            // When
            Integer score = externalReputationScoreService.calculateScore(testCustomer);

            // Then
            assertNotNull(score, "客户类型 " + customerType + " 应返回有效分数");
            assertTrue(score >= 0, "客户类型 " + customerType + " 分数不应小于0");
            assertTrue(score <= 100, "客户类型 " + customerType + " 分数不应大于100");
        }
    }

    @Test
    void testCalculateScore_CreditCheckScore_DifferentByCustomerType() {
        // Given - 测试不同客户类型的征信评分差异
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));

        // 战略客户
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        Integer strategicScore = externalReputationScoreService.calculateScore(testCustomer);

        // 普通客户
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        Integer regularScore = externalReputationScoreService.calculateScore(testCustomer);

        // 风险客户
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        Integer riskScore = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(strategicScore > regularScore, "战略客户征信评分应高于普通客户");
        assertTrue(regularScore > riskScore, "普通客户征信评分应高于风险客户");
    }

    @Test
    void testCalculateScore_IndustryReputationScore_ReflectsCustomerSize() {
        // Given - 测试行业信誉度评分反映客户规模
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);

        // 大客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("15000000")); // 1500万
        Integer largeCustomerScore = externalReputationScoreService.calculateScore(testCustomer);

        // 小客户
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("200000")); // 20万
        Integer smallCustomerScore = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(largeCustomerScore > smallCustomerScore, "大客户行业信誉度评分应高于小客户");
    }

    @Test
    void testCalculateScore_NegativeNewsScore_HigherForBetterCustomers() {
        // Given - 测试负面舆情评分，好客户应该负面舆情更少
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));

        // 战略客户
        testCustomer.setCustomerType(CustomerType.STRATEGIC_PARTNER);
        Integer strategicScore = externalReputationScoreService.calculateScore(testCustomer);

        // 新客户
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        Integer newCustomerScore = externalReputationScoreService.calculateScore(testCustomer);

        // 风险客户
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        Integer riskScore = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(strategicScore > newCustomerScore, "战略客户负面舆情应少于新客户");
        assertTrue(newCustomerScore > riskScore, "新客户负面舆情应少于风险客户");
    }

    @Test
    void testCalculateScore_ExceptionHandling_ReturnsDefaultScore() {
        // Given - 创建一个可能导致异常的场景
        testCustomer = null;

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertEquals(70, score, "异常情况下应返回默认较好分数");
    }

    @Test
    void testCalculateScore_WeightedCalculation_ReflectsAllDimensions() {
        // Given - 验证加权计算逻辑
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("5000000")); // 500万

        // When
        Integer score = externalReputationScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        // 外部舆情评分应该综合考虑征信评级(50%)、行业信誉(30%)、负面舆情(20%)
        // 对于普通客户，分数应该在合理范围内
        assertTrue(score >= 60 && score <= 90, "外部舆情综合评分应在合理范围内");
    }
}