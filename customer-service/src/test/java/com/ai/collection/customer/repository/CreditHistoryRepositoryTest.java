package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用历史记录Repository测试
 */
@DataJpaTest
@Import(com.ai.collection.customer.CustomerTestConfiguration.class)
@ActiveProfiles("test")
class CreditHistoryRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private CreditHistoryRepository creditHistoryRepository;
    
    private Customer testCustomer;
    private CreditHistory history1;
    private CreditHistory history2;
    private CreditHistory history3;
    
    @BeforeEach
    void setUp() {
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        entityManager.persistAndFlush(testCustomer);
        
        // 创建第一条历史记录（系统初始化）
        CreditScoreCalculation calc1 = new CreditScoreCalculation(50, 45, 50, "初始化计算");
        history1 = new CreditHistory(
            testCustomer,
            null, 48,
            null, CreditLevel.D,
            CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION,
            "新客户初始化",
            "system"
        );
        history1.setCalculationDetails(calc1);
        history1.setChangeDate(LocalDateTime.now().minusDays(30));
        entityManager.persistAndFlush(history1);
        
        // 创建第二条历史记录（自动计算）
        CreditScoreCalculation calc2 = new CreditScoreCalculation(70, 65, 70, "自动计算更新");
        history2 = new CreditHistory(
            testCustomer,
            48, 68,
            CreditLevel.D, CreditLevel.C,
            CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION,
            "交易数据更新",
            "system"
        );
        history2.setCalculationDetails(calc2);
        history2.setChangeDate(LocalDateTime.now().minusDays(15));
        entityManager.persistAndFlush(history2);
        
        // 创建第三条历史记录（人工调整）
        CreditScoreCalculation calc3 = new CreditScoreCalculation(80, 75, 80, "人工调整");
        history3 = new CreditHistory(
            testCustomer,
            68, 78,
            CreditLevel.C, CreditLevel.B,
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT,
            "客户提供新的财务证明",
            "admin"
        );
        history3.setCalculationDetails(calc3);
        history3.setChangeDate(LocalDateTime.now().minusDays(5));
        entityManager.persistAndFlush(history3);
    }
    
    @Test
    void testFindByCustomerId() {
        List<CreditHistory> histories = creditHistoryRepository.findByCustomerId(testCustomer.getId());
        
        assertEquals(3, histories.size());
        assertTrue(histories.stream().allMatch(h -> h.getCustomer().getId().equals(testCustomer.getId())));
    }
    
    @Test
    void testFindByCustomerIdOrderByChangeDateDesc() {
        Page<CreditHistory> page = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(
            testCustomer.getId(), PageRequest.of(0, 10));
        
        assertEquals(3, page.getTotalElements());
        List<CreditHistory> histories = page.getContent();
        
        // 验证按时间倒序排列
        assertEquals(history3.getId(), histories.get(0).getId()); // 最新的
        assertEquals(history2.getId(), histories.get(1).getId()); // 中间的
        assertEquals(history1.getId(), histories.get(2).getId()); // 最旧的
    }
    
    @Test
    void testFindByChangeType() {
        List<CreditHistory> autoCalculations = creditHistoryRepository.findByChangeType(
            CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION);
        
        assertFalse(autoCalculations.isEmpty());
        assertTrue(autoCalculations.stream().allMatch(h -> 
            h.getChangeType() == CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION));
        
        List<CreditHistory> manualAdjustments = creditHistoryRepository.findByChangeType(
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT);
        
        assertFalse(manualAdjustments.isEmpty());
        assertTrue(manualAdjustments.stream().allMatch(h -> 
            h.getChangeType() == CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT));
    }
    
    @Test
    void testFindByChangedBy() {
        List<CreditHistory> systemChanges = creditHistoryRepository.findByChangedBy("system");
        
        assertEquals(2, systemChanges.size()); // history1 和 history2
        assertTrue(systemChanges.stream().allMatch(h -> "system".equals(h.getChangedBy())));
        
        List<CreditHistory> adminChanges = creditHistoryRepository.findByChangedBy("admin");
        
        assertEquals(1, adminChanges.size()); // history3
        assertEquals(history3.getId(), adminChanges.get(0).getId());
    }
    
    @Test
    void testFindByChangeDateBetween() {
        LocalDateTime start = LocalDateTime.now().minusDays(20);
        LocalDateTime end = LocalDateTime.now().minusDays(10);
        
        List<CreditHistory> histories = creditHistoryRepository.findByChangeDateBetween(start, end);
        
        assertEquals(1, histories.size()); // 只有 history2 在这个时间范围内
        assertEquals(history2.getId(), histories.get(0).getId());
    }
    
    @Test
    void testFindCreditLevelChanges() {
        List<CreditHistory> levelChanges = creditHistoryRepository.findCreditLevelChanges();
        
        assertEquals(2, levelChanges.size()); // history2 和 history3 有等级变更
        assertTrue(levelChanges.stream().allMatch(CreditHistory::isLevelChanged));
    }
    
    @Test
    void testFindCreditScoreImprovements() {
        List<CreditHistory> improvements = creditHistoryRepository.findCreditScoreImprovements();
        
        assertEquals(2, improvements.size()); // history2 和 history3 都是提升
        assertTrue(improvements.stream().allMatch(h -> h.getScoreChange() > 0));
    }
    
    @Test
    void testFindCreditScoreDeclines() {
        // 创建一个信用分下降的记录
        Customer decliningCustomer = new Customer("CUST002", "下降客户", CustomerType.RISK_WARNING_CUSTOMER);
        entityManager.persistAndFlush(decliningCustomer);
        
        CreditScoreCalculation declineCalc = new CreditScoreCalculation(40, 35, 40, "风险预警");
        CreditHistory declineHistory = new CreditHistory(
            decliningCustomer,
            75, 38,
            CreditLevel.B, CreditLevel.D,
            CreditHistory.CreditChangeType.RISK_WARNING,
            "检测到逾期风险",
            "risk_system"
        );
        declineHistory.setCalculationDetails(declineCalc);
        entityManager.persistAndFlush(declineHistory);
        
        List<CreditHistory> declines = creditHistoryRepository.findCreditScoreDeclines();
        
        assertFalse(declines.isEmpty());
        assertTrue(declines.stream().anyMatch(h -> h.getId().equals(declineHistory.getId())));
        assertTrue(declines.stream().allMatch(h -> h.getScoreChange() < 0));
    }
    
    @Test
    void testFindLatestByCustomerId() {
        List<CreditHistory> latest = creditHistoryRepository.findLatestByCustomerId(
            testCustomer.getId(), PageRequest.of(0, 1));
        
        assertEquals(1, latest.size());
        assertEquals(history3.getId(), latest.get(0).getId()); // 最新的记录
    }
    
    @Test
    void testCountByCustomerId() {
        Long count = creditHistoryRepository.countByCustomerId(testCustomer.getId());
        
        assertEquals(3L, count);
    }
    
    @Test
    void testCountByChangeType() {
        List<Object[]> results = creditHistoryRepository.countByChangeType();
        
        assertFalse(results.isEmpty());
        
        // 验证统计结果
        boolean foundSystemInit = false;
        boolean foundAutoCalc = false;
        boolean foundManualAdj = false;
        
        for (Object[] result : results) {
            CreditHistory.CreditChangeType type = (CreditHistory.CreditChangeType) result[0];
            Long count = (Long) result[1];
            
            if (type == CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION) {
                foundSystemInit = true;
                assertTrue(count >= 1);
            } else if (type == CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION) {
                foundAutoCalc = true;
                assertTrue(count >= 1);
            } else if (type == CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT) {
                foundManualAdj = true;
                assertTrue(count >= 1);
            }
        }
        
        assertTrue(foundSystemInit);
        assertTrue(foundAutoCalc);
        assertTrue(foundManualAdj);
    }
    
    @Test
    void testFindCreditLevelUpgrades() {
        List<CreditHistory> upgrades = creditHistoryRepository.findCreditLevelUpgrades();
        
        assertEquals(2, upgrades.size()); // history2 (D->C) 和 history3 (C->B)
        assertTrue(upgrades.stream().allMatch(h -> {
            if (h.getOldCreditLevel() == null || h.getNewCreditLevel() == null) return false;
            return h.getOldCreditLevel().ordinal() > h.getNewCreditLevel().ordinal(); // 数值越小等级越高
        }));
    }
    
    @Test
    void testFindCreditLevelDowngrades() {
        // 创建一个等级降级的记录
        Customer downgradingCustomer = new Customer("CUST003", "降级客户", CustomerType.RISK_WARNING_CUSTOMER);
        entityManager.persistAndFlush(downgradingCustomer);
        
        CreditScoreCalculation downgradeCalc = new CreditScoreCalculation(35, 30, 35, "降级计算");
        CreditHistory downgradeHistory = new CreditHistory(
            downgradingCustomer,
            75, 33,
            CreditLevel.B, CreditLevel.E,
            CreditHistory.CreditChangeType.RISK_WARNING,
            "严重逾期",
            "risk_system"
        );
        downgradeHistory.setCalculationDetails(downgradeCalc);
        entityManager.persistAndFlush(downgradeHistory);
        
        List<CreditHistory> downgrades = creditHistoryRepository.findCreditLevelDowngrades();
        
        assertFalse(downgrades.isEmpty());
        assertTrue(downgrades.stream().anyMatch(h -> h.getId().equals(downgradeHistory.getId())));
        assertTrue(downgrades.stream().allMatch(h -> {
            if (h.getOldCreditLevel() == null || h.getNewCreditLevel() == null) return false;
            return h.getOldCreditLevel().ordinal() < h.getNewCreditLevel().ordinal(); // 数值越大等级越低
        }));
    }
    
    @Test
    void testFindByCustomerIdAndDateRange() {
        LocalDateTime start = LocalDateTime.now().minusDays(20);
        LocalDateTime end = LocalDateTime.now().minusDays(1);
        
        List<CreditHistory> histories = creditHistoryRepository.findByCustomerIdAndDateRange(
            testCustomer.getId(), start, end);
        
        assertEquals(2, histories.size()); // history2 和 history3
        assertTrue(histories.stream().allMatch(h -> 
            h.getChangeDate().isAfter(start) && h.getChangeDate().isBefore(end)));
        
        // 验证按时间倒序排列
        assertEquals(history3.getId(), histories.get(0).getId());
        assertEquals(history2.getId(), histories.get(1).getId());
    }
    
    @Test
    void testFindSignificantScoreChanges() {
        List<CreditHistory> significantChanges = creditHistoryRepository.findSignificantScoreChanges(15);
        
        assertEquals(1, significantChanges.size()); // 只有 history2 的变化超过15分 (68-48=20)
        assertEquals(history2.getId(), significantChanges.get(0).getId());
        assertTrue(Math.abs(significantChanges.get(0).getScoreChange()) >= 15);
    }
    
    @Test
    void testSaveAndFindCreditHistory() {
        Customer newCustomer = new Customer("CUST004", "新测试客户", CustomerType.NEW_CUSTOMER);
        entityManager.persistAndFlush(newCustomer);
        
        CreditScoreCalculation newCalc = new CreditScoreCalculation(60, 55, 60, "新客户计算");
        CreditHistory newHistory = new CreditHistory(
            newCustomer,
            null, 58,
            null, CreditLevel.D,
            CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION,
            "新客户初始化",
            "system"
        );
        newHistory.setCalculationDetails(newCalc);
        
        CreditHistory saved = creditHistoryRepository.save(newHistory);
        
        assertNotNull(saved.getId());
        assertEquals(58, saved.getNewCreditScore());
        assertEquals(CreditLevel.D, saved.getNewCreditLevel());
        assertEquals(CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION, saved.getChangeType());
        assertNotNull(saved.getChangeDate());
        
        List<CreditHistory> customerHistories = creditHistoryRepository.findByCustomerId(newCustomer.getId());
        assertEquals(1, customerHistories.size());
        assertEquals(saved.getId(), customerHistories.get(0).getId());
    }
}