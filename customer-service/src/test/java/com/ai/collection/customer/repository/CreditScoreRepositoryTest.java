package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用分Repository测试
 */
@DataJpaTest
@Import(com.ai.collection.customer.CustomerTestConfiguration.class)
@ActiveProfiles("test")
class CreditScoreRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private CreditScoreRepository creditScoreRepository;
    
    private Customer testCustomer;
    private CreditScore currentCreditScore;
    private CreditScore oldCreditScore;
    
    @BeforeEach
    void setUp() {
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        entityManager.persistAndFlush(testCustomer);
        
        // 创建旧的信用分记录
        CreditScoreCalculation oldCalculation = new CreditScoreCalculation(70, 65, 70, "旧计算");
        oldCreditScore = new CreditScore(testCustomer, 68, oldCalculation, "system");
        oldCreditScore.setIsCurrent(false);
        oldCreditScore.setCalculatedAt(LocalDateTime.now().minusDays(30));
        entityManager.persistAndFlush(oldCreditScore);
        
        // 创建当前的信用分记录
        CreditScoreCalculation currentCalculation = new CreditScoreCalculation(80, 75, 80, "当前计算");
        currentCreditScore = new CreditScore(testCustomer, 78, currentCalculation, "system");
        entityManager.persistAndFlush(currentCreditScore);
    }
    
    @Test
    void testFindCurrentByCustomerId() {
        Optional<CreditScore> found = creditScoreRepository.findCurrentByCustomerId(testCustomer.getId());
        
        assertTrue(found.isPresent());
        assertEquals(currentCreditScore.getId(), found.get().getId());
        assertEquals(78, found.get().getScore());
        assertTrue(found.get().isCurrentScore());
    }
    
    @Test
    void testFindAllByCustomerIdOrderByCalculatedAtDesc() {
        List<CreditScore> scores = creditScoreRepository.findAllByCustomerIdOrderByCalculatedAtDesc(testCustomer.getId());
        
        assertEquals(2, scores.size());
        // 验证按时间倒序排列
        assertEquals(currentCreditScore.getId(), scores.get(0).getId());
        assertEquals(oldCreditScore.getId(), scores.get(1).getId());
    }
    
    @Test
    void testFindByCreditLevelAndIsCurrentTrue() {
        List<CreditScore> scores = creditScoreRepository.findByCreditLevelAndIsCurrentTrue(CreditLevel.B);
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> cs.getCreditLevel() == CreditLevel.B));
        assertTrue(scores.stream().allMatch(CreditScore::isCurrentScore));
    }
    
    @Test
    void testFindByScoreBetweenAndIsCurrentTrue() {
        List<CreditScore> scores = creditScoreRepository.findByScoreBetweenAndIsCurrentTrue(75, 85);
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> cs.getScore() >= 75 && cs.getScore() <= 85));
        assertTrue(scores.stream().allMatch(CreditScore::isCurrentScore));
    }
    
    @Test
    void testFindByScoreLessThanAndIsCurrentTrue() {
        // 创建一个低分客户
        Customer lowScoreCustomer = new Customer("CUST002", "低分客户", CustomerType.NEW_CUSTOMER);
        entityManager.persistAndFlush(lowScoreCustomer);
        
        CreditScoreCalculation lowCalculation = new CreditScoreCalculation(40, 35, 40, "低分计算");
        CreditScore lowScore = new CreditScore(lowScoreCustomer, 38, lowCalculation, "system");
        entityManager.persistAndFlush(lowScore);
        
        List<CreditScore> scores = creditScoreRepository.findByScoreLessThanAndIsCurrentTrue(50);
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> cs.getScore() < 50));
        assertTrue(scores.stream().allMatch(CreditScore::isCurrentScore));
    }
    
    @Test
    void testFindByScoreGreaterThanAndIsCurrentTrue() {
        List<CreditScore> scores = creditScoreRepository.findByScoreGreaterThanAndIsCurrentTrue(70);
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> cs.getScore() > 70));
        assertTrue(scores.stream().allMatch(CreditScore::isCurrentScore));
    }
    
    @Test
    void testFindByCalculatedBy() {
        List<CreditScore> scores = creditScoreRepository.findByCalculatedBy("system");
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> "system".equals(cs.getCalculatedBy())));
    }
    
    @Test
    void testFindByCalculatedAtBetween() {
        LocalDateTime start = LocalDateTime.now().minusDays(35);
        LocalDateTime end = LocalDateTime.now().minusDays(25);
        
        List<CreditScore> scores = creditScoreRepository.findByCalculatedAtBetween(start, end);
        
        assertFalse(scores.isEmpty());
        assertTrue(scores.stream().allMatch(cs -> 
            cs.getCalculatedAt().isAfter(start) && cs.getCalculatedAt().isBefore(end)));
    }
    
    @Test
    void testCountCurrentScoresByCreditLevel() {
        // 创建不同等级的客户
        Customer customerA = new Customer("CUST003", "A级客户", CustomerType.STRATEGIC_PARTNER);
        entityManager.persistAndFlush(customerA);
        
        CreditScoreCalculation calculationA = new CreditScoreCalculation(95, 90, 95, "A级计算");
        CreditScore scoreA = new CreditScore(customerA, 93, calculationA, "system");
        entityManager.persistAndFlush(scoreA);
        
        List<Object[]> results = creditScoreRepository.countCurrentScoresByCreditLevel();
        
        assertFalse(results.isEmpty());
        // 验证统计结果包含不同的信用等级
        assertTrue(results.stream().anyMatch(result -> result[0] == CreditLevel.A));
        assertTrue(results.stream().anyMatch(result -> result[0] == CreditLevel.B));
    }
    
    @Test
    void testFindRecentCurrentScores() {
        List<CreditScore> recentScores = creditScoreRepository.findRecentCurrentScores(PageRequest.of(0, 10));
        
        assertFalse(recentScores.isEmpty());
        assertTrue(recentScores.stream().allMatch(CreditScore::isCurrentScore));
        // 验证按时间倒序排列
        for (int i = 1; i < recentScores.size(); i++) {
            assertTrue(recentScores.get(i-1).getCalculatedAt().isAfter(recentScores.get(i).getCalculatedAt()) ||
                      recentScores.get(i-1).getCalculatedAt().equals(recentScores.get(i).getCalculatedAt()));
        }
    }
    
    @Test
    void testFindScoresNeedingRecalculation() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
        
        List<CreditScore> needRecalculation = creditScoreRepository.findScoresNeedingRecalculation(cutoffDate);
        
        // 由于我们的测试数据是刚创建的，应该不需要重新计算
        assertTrue(needRecalculation.isEmpty() || 
                  needRecalculation.stream().allMatch(cs -> cs.getUpdatedAt().isBefore(cutoffDate)));
    }
    
    @Test
    void testMarkPreviousScoresAsNotCurrent() {
        // 验证初始状态
        assertEquals(1, creditScoreRepository.findCurrentByCustomerId(testCustomer.getId()).stream().count());
        
        // 创建新的信用分
        CreditScoreCalculation newCalculation = new CreditScoreCalculation(85, 80, 85, "新计算");
        CreditScore newScore = new CreditScore(testCustomer, 83, newCalculation, "admin");
        entityManager.persistAndFlush(newScore);
        
        // 标记之前的为非当前状态
        int updatedCount = creditScoreRepository.markPreviousScoresAsNotCurrent(testCustomer.getId());
        
        assertTrue(updatedCount > 0);
        
        // 验证只有新的信用分是当前状态
        Optional<CreditScore> current = creditScoreRepository.findCurrentByCustomerId(testCustomer.getId());
        assertTrue(current.isPresent());
        assertEquals(newScore.getId(), current.get().getId());
    }
    
    @Test
    void testFindLatestByCustomerId() {
        Optional<CreditScore> latest = creditScoreRepository.findLatestByCustomerId(testCustomer.getId());
        
        assertTrue(latest.isPresent());
        assertEquals(currentCreditScore.getId(), latest.get().getId());
    }
    
    @Test
    void testCountByCustomerId() {
        Long count = creditScoreRepository.countByCustomerId(testCustomer.getId());
        
        assertEquals(2L, count);
    }
    
    @Test
    void testFindScoreImprovements() {
        // 创建一个信用分提升的客户
        Customer improvingCustomer = new Customer("CUST004", "提升客户", CustomerType.REGULAR_CUSTOMER);
        entityManager.persistAndFlush(improvingCustomer);
        
        // 旧的低分
        CreditScoreCalculation oldCalc = new CreditScoreCalculation(60, 55, 60, "旧分数");
        CreditScore oldScore = new CreditScore(improvingCustomer, 58, oldCalc, "system");
        oldScore.setIsCurrent(false);
        oldScore.setCalculatedAt(LocalDateTime.now().minusDays(10));
        entityManager.persistAndFlush(oldScore);
        
        // 新的高分
        CreditScoreCalculation newCalc = new CreditScoreCalculation(80, 75, 80, "新分数");
        CreditScore newScore = new CreditScore(improvingCustomer, 78, newCalc, "system");
        entityManager.persistAndFlush(newScore);
        
        List<CreditScore> improvements = creditScoreRepository.findScoreImprovements();
        
        assertFalse(improvements.isEmpty());
        assertTrue(improvements.stream().anyMatch(cs -> cs.getId().equals(newScore.getId())));
    }
    
    @Test
    void testFindSignificantScoreChanges() {
        // 创建一个大幅变动的客户
        Customer changingCustomer = new Customer("CUST005", "变动客户", CustomerType.REGULAR_CUSTOMER);
        entityManager.persistAndFlush(changingCustomer);
        
        // 旧分数
        CreditScoreCalculation oldCalc = new CreditScoreCalculation(50, 45, 50, "旧分数");
        CreditScore oldScore = new CreditScore(changingCustomer, 48, oldCalc, "system");
        oldScore.setIsCurrent(false);
        oldScore.setCalculatedAt(LocalDateTime.now().minusDays(5));
        entityManager.persistAndFlush(oldScore);
        
        // 新分数（变动超过20分）
        CreditScoreCalculation newCalc = new CreditScoreCalculation(85, 80, 85, "新分数");
        CreditScore newScore = new CreditScore(changingCustomer, 83, newCalc, "system");
        entityManager.persistAndFlush(newScore);
        
        List<CreditScore> significantChanges = creditScoreRepository.findSignificantScoreChanges(20);
        
        assertFalse(significantChanges.isEmpty());
        assertTrue(significantChanges.stream().anyMatch(cs -> cs.getId().equals(newScore.getId())));
    }
    
    @Test
    void testSaveAndFindCreditScore() {
        Customer newCustomer = new Customer("CUST006", "新客户", CustomerType.NEW_CUSTOMER);
        entityManager.persistAndFlush(newCustomer);
        
        CreditScoreCalculation calculation = new CreditScoreCalculation(70, 65, 70, "测试计算");
        CreditScore newScore = new CreditScore(newCustomer, 68, calculation, "admin");
        
        CreditScore saved = creditScoreRepository.save(newScore);
        
        assertNotNull(saved.getId());
        assertEquals(68, saved.getScore());
        assertEquals(CreditLevel.C, saved.getCreditLevel());
        assertEquals("admin", saved.getCalculatedBy());
        assertTrue(saved.isCurrentScore());
        
        Optional<CreditScore> found = creditScoreRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals(newCustomer.getId(), found.get().getCustomer().getId());
    }
}