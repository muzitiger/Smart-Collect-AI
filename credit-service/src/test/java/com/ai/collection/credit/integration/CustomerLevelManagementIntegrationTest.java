package com.ai.collection.credit.integration;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.credit.dto.CreditRepairRequest;
import com.ai.collection.credit.dto.CreditRepairResult;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CustomerRepository;
import com.ai.collection.credit.service.CustomerLevelManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 客户等级管理集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerLevelManagementIntegrationTest {

    @Autowired
    private CustomerLevelManagementService customerLevelManagementService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CreditScoreRepository creditScoreRepository;

    @Autowired
    private CreditHistoryRepository creditHistoryRepository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        creditHistoryRepository.deleteAll();
        creditScoreRepository.deleteAll();
        customerRepository.deleteAll();

        // 创建测试客户
        testCustomer = new Customer("CUST_TEST_001", "集成测试客户", CustomerType.NEW_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.E);
        testCustomer.setCreditScore(30);
        testCustomer.setIsActive(true);
        testCustomer = customerRepository.save(testCustomer);
    }

    @Test
    void testCompleteCustomerLevelManagementFlow() {
        // 1. 分配初始等级
        CreditLevel initialLevel = customerLevelManagementService.assignInitialCreditLevel(testCustomer);
        assertEquals(CreditLevel.E, initialLevel);

        // 验证数据库记录
        Customer savedCustomer = customerRepository.findById(testCustomer.getId()).orElseThrow();
        assertEquals(CreditLevel.E, savedCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(30), savedCustomer.getCreditScore());

        // 验证信用历史记录
        List<CreditHistory> histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(testCustomer.getId());
        assertEquals(1, histories.size());
        CreditHistory history = histories.get(0);
        assertEquals(CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION, history.getChangeType());

        // 验证信用分记录
        List<CreditScore> scores = creditScoreRepository.findAllByCustomerIdOrderByCalculatedAtDesc(testCustomer.getId());
        assertEquals(1, scores.size());
        CreditScore score = scores.get(0);
        assertEquals(Integer.valueOf(30), score.getScore());
        assertEquals(CreditLevel.E, score.getCreditLevel());
        assertTrue(score.isCurrentScore());

        // 2. 更新信用分并升级等级
        boolean updated = customerLevelManagementService.updateCustomerLevelByScore(
            testCustomer.getId(), 80, "INTEGRATION_TEST");
        assertTrue(updated);

        // 验证等级升级
        savedCustomer = customerRepository.findById(testCustomer.getId()).orElseThrow();
        assertEquals(CreditLevel.B, savedCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(80), savedCustomer.getCreditScore());
        assertEquals(Integer.valueOf(90), savedCustomer.getPaymentTermDays());

        // 验证新的历史记录
        histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(testCustomer.getId());
        assertEquals(2, histories.size());
        CreditHistory latestHistory = histories.get(0);
        assertEquals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION, latestHistory.getChangeType());
        assertEquals(CreditLevel.E, latestHistory.getOldCreditLevel());
        assertEquals(CreditLevel.B, latestHistory.getNewCreditLevel());

        // 3. 执行信用修复
        CreditRepairRequest repairRequest = new CreditRepairRequest(
            testCustomer.getId(),
            CreditRepairRequest.RepairType.BUSINESS_GROWTH,
            "业务规模显著增长",
            "INTEGRATION_TEST"
        );

        // 设置业务增长条件
        savedCustomer.setAnnualPurchaseAmount(BigDecimal.valueOf(2000000));
        customerRepository.save(savedCustomer);

        CreditRepairResult repairResult = customerLevelManagementService.repairCreditScore(repairRequest);
        assertTrue(repairResult.isSuccess());
        assertEquals(Integer.valueOf(80), repairResult.getOldScore());
        assertEquals(Integer.valueOf(95), repairResult.getNewScore());
        assertEquals(Integer.valueOf(15), repairResult.getScoreImprovement());
        assertEquals(CreditLevel.A, repairResult.getNewLevel());

        // 验证修复后的状态
        savedCustomer = customerRepository.findById(testCustomer.getId()).orElseThrow();
        assertEquals(CreditLevel.A, savedCustomer.getCreditLevel());
        assertEquals(Integer.valueOf(95), savedCustomer.getCreditScore());
        assertEquals(Integer.valueOf(120), savedCustomer.getPaymentTermDays());

        // 验证修复历史记录
        histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(testCustomer.getId());
        assertEquals(3, histories.size());
        CreditHistory repairHistory = histories.get(0);
        assertEquals(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT, repairHistory.getChangeType());
        assertEquals("业务规模显著增长", repairHistory.getChangeReason());
    }

    @Test
    void testBatchUpdateCustomerLevels() {
        // 创建多个测试客户
        Customer customer1 = new Customer("BATCH_001", "批量测试客户1", CustomerType.REGULAR_CUSTOMER);
        customer1.setCreditLevel(CreditLevel.E);
        customer1.setCreditScore(70); // 应该升级到C级
        customer1.setIsActive(true);
        customer1 = customerRepository.save(customer1);

        Customer customer2 = new Customer("BATCH_002", "批量测试客户2", CustomerType.STRATEGIC_PARTNER);
        customer2.setCreditLevel(CreditLevel.A);
        customer2.setCreditScore(40); // 应该降级到D级
        customer2.setIsActive(true);
        customer2 = customerRepository.save(customer2);

        Customer customer3 = new Customer("BATCH_003", "批量测试客户3", CustomerType.NEW_CUSTOMER);
        customer3.setCreditLevel(CreditLevel.D);
        customer3.setCreditScore(45); // 等级不变
        customer3.setIsActive(true);
        customer3 = customerRepository.save(customer3);

        // 执行批量更新
        customerLevelManagementService.batchUpdateCustomerLevels();

        // 验证更新结果
        Customer updatedCustomer1 = customerRepository.findById(customer1.getId()).orElseThrow();
        assertEquals(CreditLevel.C, updatedCustomer1.getCreditLevel());
        assertEquals(Integer.valueOf(70), updatedCustomer1.getCreditScore());

        Customer updatedCustomer2 = customerRepository.findById(customer2.getId()).orElseThrow();
        assertEquals(CreditLevel.D, updatedCustomer2.getCreditLevel());
        assertEquals(Integer.valueOf(40), updatedCustomer2.getCreditScore());

        Customer updatedCustomer3 = customerRepository.findById(customer3.getId()).orElseThrow();
        assertEquals(CreditLevel.D, updatedCustomer3.getCreditLevel()); // 无变化
        assertEquals(Integer.valueOf(45), updatedCustomer3.getCreditScore());

        // 验证历史记录
        List<CreditHistory> customer1Histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(customer1.getId());
        assertEquals(1, customer1Histories.size());
        assertEquals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION, customer1Histories.get(0).getChangeType());

        List<CreditHistory> customer2Histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(customer2.getId());
        assertEquals(1, customer2Histories.size());
        assertEquals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION, customer2Histories.get(0).getChangeType());

        // customer3 应该没有历史记录，因为等级没有变化
        List<CreditHistory> customer3Histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(customer3.getId());
        assertEquals(0, customer3Histories.size());
    }

    @Test
    void testCreditRepairFrequencyLimit() {
        // 设置客户为活跃状态
        testCustomer.setIsActive(true);
        testCustomer.setAnnualPurchaseAmount(BigDecimal.valueOf(2000000));
        customerRepository.save(testCustomer);

        // 第一次修复 - 应该成功
        CreditRepairRequest request1 = new CreditRepairRequest(
            testCustomer.getId(),
            CreditRepairRequest.RepairType.BUSINESS_GROWTH,
            "第一次业务增长修复",
            "TEST_USER"
        );

        CreditRepairResult result1 = customerLevelManagementService.repairCreditScore(request1);
        assertTrue(result1.isSuccess());

        // 第二次修复 - 应该成功
        CreditRepairRequest request2 = new CreditRepairRequest(
            testCustomer.getId(),
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT,
            "第二次付款改善修复",
            "TEST_USER"
        );

        CreditRepairResult result2 = customerLevelManagementService.repairCreditScore(request2);
        assertTrue(result2.isSuccess());

        // 第三次修复 - 应该失败（超过年度限制）
        CreditRepairRequest request3 = new CreditRepairRequest(
            testCustomer.getId(),
            CreditRepairRequest.RepairType.PAYMENT_IMPROVEMENT,
            "第三次修复尝试",
            "TEST_USER"
        );

        CreditRepairResult result3 = customerLevelManagementService.repairCreditScore(request3);
        assertFalse(result3.isSuccess());
        assertEquals("不满足信用修复条件", result3.getMessage());

        // 验证历史记录数量
        List<CreditHistory> histories = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(testCustomer.getId());
        long manualAdjustmentCount = histories.stream()
            .filter(h -> h.getChangeType() == CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT)
            .count();
        assertEquals(2, manualAdjustmentCount);
    }

    @Test
    void testDifferentCustomerTypeInitialLevels() {
        // 测试不同客户类型的初始等级分配
        
        // 战略客户
        Customer strategicCustomer = new Customer("STRATEGIC_001", "战略客户", CustomerType.STRATEGIC_PARTNER);
        strategicCustomer = customerRepository.save(strategicCustomer);
        CreditLevel strategicLevel = customerLevelManagementService.assignInitialCreditLevel(strategicCustomer);
        assertEquals(CreditLevel.B, strategicLevel);

        // 长期合作客户
        Customer longTermCustomer = new Customer("LONGTERM_001", "长期合作客户", CustomerType.LONG_TERM_PARTNER);
        longTermCustomer = customerRepository.save(longTermCustomer);
        CreditLevel longTermLevel = customerLevelManagementService.assignInitialCreditLevel(longTermCustomer);
        assertEquals(CreditLevel.C, longTermLevel);

        // 普通客户
        Customer regularCustomer = new Customer("REGULAR_001", "普通客户", CustomerType.REGULAR_CUSTOMER);
        regularCustomer = customerRepository.save(regularCustomer);
        CreditLevel regularLevel = customerLevelManagementService.assignInitialCreditLevel(regularCustomer);
        assertEquals(CreditLevel.D, regularLevel);

        // 风险预警客户
        Customer riskCustomer = new Customer("RISK_001", "风险客户", CustomerType.RISK_WARNING_CUSTOMER);
        riskCustomer = customerRepository.save(riskCustomer);
        CreditLevel riskLevel = customerLevelManagementService.assignInitialCreditLevel(riskCustomer);
        assertEquals(CreditLevel.E, riskLevel);

        // 验证数据库中的记录
        Customer savedStrategic = customerRepository.findById(strategicCustomer.getId()).orElseThrow();
        assertEquals(CreditLevel.B, savedStrategic.getCreditLevel());
        assertEquals(Integer.valueOf(75), savedStrategic.getCreditScore());
        assertEquals(Integer.valueOf(90), savedStrategic.getPaymentTermDays());

        Customer savedLongTerm = customerRepository.findById(longTermCustomer.getId()).orElseThrow();
        assertEquals(CreditLevel.C, savedLongTerm.getCreditLevel());
        assertEquals(Integer.valueOf(60), savedLongTerm.getCreditScore());
        assertEquals(Integer.valueOf(60), savedLongTerm.getPaymentTermDays());
    }

    @Test
    void testCreditScoreAndLevelConsistency() {
        // 测试信用分和等级的一致性

        // 测试各个等级边界值
        int[] testScores = {100, 95, 90, 85, 75, 70, 60, 55, 45, 40, 30, 25};
        CreditLevel[] expectedLevels = {
            CreditLevel.A, CreditLevel.A, CreditLevel.A, CreditLevel.B,
            CreditLevel.B, CreditLevel.C, CreditLevel.C, CreditLevel.D,
            CreditLevel.D, CreditLevel.E, CreditLevel.E, CreditLevel.E
        };

        for (int i = 0; i < testScores.length; i++) {
            Customer testCustomer = new Customer("SCORE_TEST_" + i, "分数测试客户" + i, CustomerType.NEW_CUSTOMER);
            testCustomer.setCreditScore(30);
            testCustomer.setCreditLevel(CreditLevel.E);
            testCustomer.setIsActive(true);
            testCustomer = customerRepository.save(testCustomer);

            // 更新信用分
            boolean updated = customerLevelManagementService.updateCustomerLevelByScore(
                testCustomer.getId(), testScores[i], "CONSISTENCY_TEST");

            // 验证等级是否正确
            Customer updatedCustomer = customerRepository.findById(testCustomer.getId()).orElseThrow();
            assertEquals(expectedLevels[i], updatedCustomer.getCreditLevel(),
                String.format("分数 %d 应该对应等级 %s，但实际是 %s", 
                    testScores[i], expectedLevels[i], updatedCustomer.getCreditLevel()));
            assertEquals(Integer.valueOf(testScores[i]), updatedCustomer.getCreditScore());
            assertEquals(expectedLevels[i].getPaymentTermDays(), updatedCustomer.getPaymentTermDays());
        }
    }
}