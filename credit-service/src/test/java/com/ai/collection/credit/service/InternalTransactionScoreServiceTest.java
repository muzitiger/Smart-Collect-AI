package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 内部交易数据评分服务测试类
 */
@ExtendWith(MockitoExtension.class)
class InternalTransactionScoreServiceTest {

    @InjectMocks
    private InternalTransactionScoreService internalTransactionScoreService;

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
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(5)); // 5年合作

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 85, "战略客户应该获得高分");
        assertTrue(score <= 100, "分数不应超过100");
    }

    @Test
    void testCalculateScore_LongTermPartner_GoodScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.LONG_TERM_PARTNER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("8000000")); // 800万
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(3)); // 3年合作

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 70, "长期合作客户应该获得良好分数");
        assertTrue(score <= 95, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_RegularCustomer_MediumScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("2000000")); // 200万
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(1)); // 1年合作

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 60, "普通客户应该获得中等分数");
        assertTrue(score <= 85, "分数应在合理范围内");
    }

    @Test
    void testCalculateScore_NewCustomer_LowerScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.NEW_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("500000")); // 50万
        testCustomer.setCooperationStartDate(LocalDate.now().minusMonths(3)); // 3个月合作

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 40, "新客户分数不应过低");
        assertTrue(score <= 75, "新客户分数应相对较低");
    }

    @Test
    void testCalculateScore_RiskWarningCustomer_LowScore() {
        // Given
        testCustomer.setCustomerType(CustomerType.RISK_WARNING_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("100000")); // 10万
        testCustomer.setCooperationStartDate(LocalDate.now().minusMonths(6)); // 6个月合作

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 20, "风险客户分数应较低但不为0");
        assertTrue(score <= 50, "风险客户分数应明显偏低");
    }

    @Test
    void testCalculateScore_HighAnnualPurchase_BonusPoints() {
        // Given - 测试高采购金额的加分效果
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));

        // 测试不同采购金额档次
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("12000000")); // 1200万
        Integer highAmountScore = internalTransactionScoreService.calculateScore(testCustomer);

        testCustomer.setAnnualPurchaseAmount(new BigDecimal("800000")); // 80万
        Integer mediumAmountScore = internalTransactionScoreService.calculateScore(testCustomer);

        testCustomer.setAnnualPurchaseAmount(new BigDecimal("50000")); // 5万
        Integer lowAmountScore = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(highAmountScore > mediumAmountScore, "高采购金额应获得更高分数");
        assertTrue(mediumAmountScore > lowAmountScore, "中等采购金额应比低采购金额获得更高分数");
    }

    @Test
    void testCalculateScore_LongCooperation_BonusPoints() {
        // Given - 测试合作时间的加分效果
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));

        // 测试不同合作时间
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(4)); // 4年合作
        Integer longCooperationScore = internalTransactionScoreService.calculateScore(testCustomer);

        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(1)); // 1年合作
        Integer mediumCooperationScore = internalTransactionScoreService.calculateScore(testCustomer);

        testCustomer.setCooperationStartDate(LocalDate.now().minusMonths(3)); // 3个月合作
        Integer shortCooperationScore = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertTrue(longCooperationScore > mediumCooperationScore, "长期合作应获得更高分数");
        assertTrue(mediumCooperationScore > shortCooperationScore, "中期合作应比短期合作获得更高分数");
    }

    @Test
    void testCalculateScore_NullAnnualPurchase_HandledGracefully() {
        // Given
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(null); // 没有采购金额数据
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(1));

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100, "即使没有采购金额数据也应返回有效分数");
    }

    @Test
    void testCalculateScore_NullCooperationDate_HandledGracefully() {
        // Given
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));
        testCustomer.setCooperationStartDate(null); // 没有合作开始日期

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertTrue(score >= 0 && score <= 100, "即使没有合作日期也应返回有效分数");
    }

    @Test
    void testCalculateScore_ScoreRange_AlwaysValid() {
        // Given - 测试各种客户类型的分数都在有效范围内
        CustomerType[] customerTypes = CustomerType.values();

        for (CustomerType customerType : customerTypes) {
            testCustomer.setCustomerType(customerType);
            testCustomer.setAnnualPurchaseAmount(new BigDecimal("1000000"));
            testCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));

            // When
            Integer score = internalTransactionScoreService.calculateScore(testCustomer);

            // Then
            assertNotNull(score, "客户类型 " + customerType + " 应返回有效分数");
            assertTrue(score >= 0, "客户类型 " + customerType + " 分数不应小于0");
            assertTrue(score <= 100, "客户类型 " + customerType + " 分数不应大于100");
        }
    }

    @Test
    void testCalculateScore_ExceptionHandling_ReturnsDefaultScore() {
        // Given - 创建一个可能导致异常的场景
        testCustomer = null;

        // When
        Integer score = internalTransactionScoreService.calculateScore(testCustomer);

        // Then
        assertNotNull(score);
        assertEquals(50, score, "异常情况下应返回默认中等分数");
    }
}