package com.ai.collection.credit.integration;

import com.ai.collection.common.entity.*;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.credit.dto.CreditCalculationResult;
import com.ai.collection.credit.service.CreditScoreCalculationService;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用分计算准确性集成测试
 * 验证信用分计算算法的准确性和一致性
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CreditScoreCalculationAccuracyTest {

    @Autowired
    private CreditScoreCalculationService creditScoreCalculationService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditScoreRepository creditScoreRepository;

    @Autowired
    private CreditHistoryRepository creditHistoryRepository;

    private Customer strategicCustomer;
    private Customer regularCustomer;
    private Customer newCustomer;
    private Customer riskCustomer;

    @BeforeEach
    void setUp() {
        // 创建战略客户
        strategicCustomer = createCustomer(
            "STRATEGIC001", "战略客户A", CustomerType.STRATEGIC_PARTNER,
            new BigDecimal("15000000"), LocalDate.now().minusYears(5)
        );

        // 创建普通客户
        regularCustomer = createCustomer(
            "REGULAR001", "普通客户B", CustomerType.REGULAR_CUSTOMER,
            new BigDecimal("2000000"), LocalDate.now().minusYears(2)
        );

        // 创建新客户
        newCustomer = createCustomer(
            "NEW001", "新客户C", CustomerType.NEW_CUSTOMER,
            new BigDecimal("500000"), LocalDate.now().minusMonths(3)
        );

        // 创建风险客户
        riskCustomer = createCustomer(
            "RISK001", "风险客户D", CustomerType.RISK_WARNING_CUSTOMER,
            new BigDecimal("100000"), LocalDate.now().minusMonths(6)
        );
    }

    @Test
    void testCreditScoreCalculation_WeightAccuracy() {
        // Given
        String calculatedBy = "ACCURACY_TEST";

        // When - 计算各类客户的信用分
        CreditCalculationResult strategicResult = creditScoreCalculationService
            .calculateCreditScore(strategicCustomer.getId(), calculatedBy);
        CreditCalculationResult regularResult = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);
        CreditCalculationResult newResult = creditScoreCalculationService
            .calculateCreditScore(newCustomer.getId(), calculatedBy);
        CreditCalculationResult riskResult = creditScoreCalculationService
            .calculateCreditScore(riskCustomer.getId(), calculatedBy);

        // Then - 验证权重计算准确性
        verifyWeightCalculation(strategicResult);
        verifyWeightCalculation(regularResult);
        verifyWeightCalculation(newResult);
        verifyWeightCalculation(riskResult);

        // 验证客户等级排序
        assertTrue(strategicResult.getCreditScore() > regularResult.getCreditScore(),
            "战略客户信用分应高于普通客户");
        assertTrue(regularResult.getCreditScore() > newResult.getCreditScore(),
            "普通客户信用分应高于新客户");
        assertTrue(newResult.getCreditScore() > riskResult.getCreditScore(),
            "新客户信用分应高于风险客户");
    }

    @Test
    void testCreditLevelMapping_Accuracy() {
        // Given
        String calculatedBy = "LEVEL_TEST";

        // When
        CreditCalculationResult strategicResult = creditScoreCalculationService
            .calculateCreditScore(strategicCustomer.getId(), calculatedBy);

        // Then - 验证信用等级映射准确性
        Integer score = strategicResult.getCreditScore();
        CreditLevel expectedLevel = CreditLevel.fromScore(score);
        assertEquals(expectedLevel, strategicResult.getCreditLevel(),
            "信用等级应与分数正确映射");

        // 验证付款条件
        assertEquals(expectedLevel.getPaymentTermDays(), strategicResult.getPaymentTermDays(),
            "付款条件应与信用等级匹配");

        // 验证客户信息更新
        Customer updatedCustomer = customerRepository.findById(strategicCustomer.getId()).orElseThrow();
        assertEquals(expectedLevel, updatedCustomer.getCreditLevel(),
            "客户信用等级应被正确更新");
        assertEquals(expectedLevel.getPaymentTermDays(), updatedCustomer.getPaymentTermDays(),
            "客户付款条件应被正确更新");
    }

    @Test
    void testCreditHistoryRecording_Accuracy() {
        // Given
        String calculatedBy = "HISTORY_TEST";

        // When - 首次计算
        CreditCalculationResult firstResult = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);

        // 再次计算（模拟数据更新）
        CreditCalculationResult secondResult = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);

        // Then - 验证历史记录
        List<CreditHistory> history = creditHistoryRepository
            .findByCustomerIdOrderByChangeDateDesc(regularCustomer.getId());

        assertEquals(2, history.size(), "应该有2条历史记录");

        // 验证第一条记录（初始化）
        CreditHistory initialRecord = history.get(1); // 按时间倒序，最早的在后面
        assertEquals(CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION, initialRecord.getChangeType());
        assertNull(initialRecord.getOldCreditScore());
        assertEquals(firstResult.getCreditScore(), initialRecord.getNewCreditScore());

        // 验证第二条记录（更新）
        CreditHistory updateRecord = history.get(0); // 最新的记录
        assertEquals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION, updateRecord.getChangeType());
        assertEquals(firstResult.getCreditScore(), updateRecord.getOldCreditScore());
        assertEquals(secondResult.getCreditScore(), updateRecord.getNewCreditScore());
    }

    @Test
    void testManualAdjustment_Accuracy() {
        // Given
        String calculatedBy = "MANUAL_TEST";
        Integer newScore = 95;
        String reason = "客户提供额外担保";

        // 先进行自动计算
        creditScoreCalculationService.calculateCreditScore(regularCustomer.getId(), calculatedBy);

        // When - 手动调整
        CreditCalculationResult manualResult = creditScoreCalculationService
            .manualAdjustCreditScore(regularCustomer.getId(), newScore, reason, calculatedBy);

        // Then
        assertEquals(newScore, manualResult.getCreditScore(), "手动调整的分数应准确");
        assertEquals(CreditLevel.A, manualResult.getCreditLevel(), "手动调整后等级应正确");

        // 验证历史记录
        List<CreditHistory> history = creditHistoryRepository
            .findByCustomerIdOrderByChangeDateDesc(regularCustomer.getId());

        CreditHistory manualRecord = history.get(0); // 最新记录
        assertEquals(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT, manualRecord.getChangeType());
        assertEquals(reason, manualRecord.getChangeReason());
        assertEquals(newScore, manualRecord.getNewCreditScore());

        // 验证当前信用分记录
        Optional<CreditScore> currentScore = creditScoreRepository
            .findCurrentByCustomerId(regularCustomer.getId());
        assertTrue(currentScore.isPresent());
        assertEquals(newScore, currentScore.get().getScore());
        assertTrue(currentScore.get().getRemarks().contains(reason));
    }

    @Test
    void testCreditScoreConsistency_MultipleCalculations() {
        // Given
        String calculatedBy = "CONSISTENCY_TEST";

        // When - 多次计算同一客户
        CreditCalculationResult result1 = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);
        CreditCalculationResult result2 = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);
        CreditCalculationResult result3 = creditScoreCalculationService
            .calculateCreditScore(regularCustomer.getId(), calculatedBy);

        // Then - 验证一致性（在没有数据变化的情况下，分数应该一致）
        assertEquals(result1.getCreditScore(), result2.getCreditScore(),
            "相同条件下计算结果应一致");
        assertEquals(result2.getCreditScore(), result3.getCreditScore(),
            "相同条件下计算结果应一致");
        assertEquals(result1.getCreditLevel(), result3.getCreditLevel(),
            "相同条件下信用等级应一致");
    }

    @Test
    void testCreditScoreRange_Validation() {
        // Given
        String calculatedBy = "RANGE_TEST";

        // When - 计算所有类型客户的信用分
        CreditCalculationResult[] results = {
            creditScoreCalculationService.calculateCreditScore(strategicCustomer.getId(), calculatedBy),
            creditScoreCalculationService.calculateCreditScore(regularCustomer.getId(), calculatedBy),
            creditScoreCalculationService.calculateCreditScore(newCustomer.getId(), calculatedBy),
            creditScoreCalculationService.calculateCreditScore(riskCustomer.getId(), calculatedBy)
        };

        // Then - 验证分数范围
        for (CreditCalculationResult result : results) {
            Integer score = result.getCreditScore();
            assertTrue(score >= 0 && score <= 100,
                "信用分应在0-100范围内，实际分数: " + score);

            CreditLevel level = result.getCreditLevel();
            assertNotNull(level, "信用等级不应为空");

            Integer paymentDays = result.getPaymentTermDays();
            assertTrue(paymentDays >= 0 && paymentDays <= 120,
                "付款条件天数应在合理范围内，实际天数: " + paymentDays);
        }
    }

    @Test
    void testCalculationDetails_Completeness() {
        // Given
        String calculatedBy = "DETAILS_TEST";

        // When
        CreditCalculationResult result = creditScoreCalculationService
            .calculateCreditScore(strategicCustomer.getId(), calculatedBy);

        // Then - 验证计算详情完整性
        CreditScoreCalculation details = result.getCalculationDetails();
        assertNotNull(details, "计算详情不应为空");
        assertNotNull(details.getInternalTransactionScore(), "内部交易得分不应为空");
        assertNotNull(details.getExternalReputationScore(), "外部舆情得分不应为空");
        assertNotNull(details.getTotalScore(), "总分不应为空");
        assertNotNull(details.getCalculatedAt(), "计算时间不应为空");
        assertNotNull(details.getCalculationDetails(), "计算详情描述不应为空");

        // 验证计算详情描述包含必要信息
        String detailsText = details.getCalculationDetails();
        assertTrue(detailsText.contains("内部交易得分"), "应包含内部交易得分信息");
        assertTrue(detailsText.contains("外部舆情得分"), "应包含外部舆情得分信息");
        assertTrue(detailsText.contains("权重"), "应包含权重信息");
    }

    /**
     * 验证权重计算准确性
     */
    private void verifyWeightCalculation(CreditCalculationResult result) {
        CreditScoreCalculation details = result.getCalculationDetails();
        
        Integer internalScore = details.getInternalTransactionScore();
        Integer externalScore = details.getExternalReputationScore();
        Integer financialScore = details.getFinancialDataScore();
        Integer totalScore = details.getTotalScore();

        // 手动计算期望总分
        double expectedTotal = 0.0;
        if (internalScore != null) {
            expectedTotal += internalScore * 0.55;
        }
        if (externalScore != null) {
            expectedTotal += externalScore * 0.25;
        }
        if (financialScore != null) {
            expectedTotal += financialScore * 0.20;
        }

        int expectedTotalRounded = (int) Math.round(expectedTotal);
        
        assertEquals(expectedTotalRounded, totalScore.intValue(),
            String.format("权重计算不准确。内部:%d, 外部:%d, 财务:%d, 期望:%d, 实际:%d",
                internalScore, externalScore, financialScore, expectedTotalRounded, totalScore));
    }

    /**
     * 创建测试客户
     */
    private Customer createCustomer(String code, String name, CustomerType type,
                                  BigDecimal annualAmount, LocalDate cooperationStart) {
        Customer customer = new Customer();
        customer.setCustomerCode(code);
        customer.setCustomerName(name);
        customer.setCustomerType(type);
        customer.setAnnualPurchaseAmount(annualAmount);
        customer.setCooperationStartDate(cooperationStart);
        customer.setCreditLevel(CreditLevel.C); // 初始等级
        customer.setPaymentTermDays(60); // 初始付款条件
        
        return customerRepository.save(customer);
    }
}