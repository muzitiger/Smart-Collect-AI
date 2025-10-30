package com.ai.collection.customer.entity;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用分实体类单元测试
 */
class CreditScoreTest {
    
    private Customer customer;
    private CreditScore creditScore;
    private CreditScoreCalculation calculation;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        
        calculation = new CreditScoreCalculation(
            80,  // 内部交易分数
            70,  // 外部舆情分数
            75,  // 财务数据分数
            "测试计算详情"
        );
        
        creditScore = new CreditScore(customer, 77, calculation, "system");
    }
    
    @Test
    void testCreditScoreCreation() {
        assertNotNull(creditScore);
        assertEquals(customer, creditScore.getCustomer());
        assertEquals(77, creditScore.getScore());
        assertEquals(CreditLevel.B, creditScore.getCreditLevel());
        assertEquals(calculation, creditScore.getCalculationDetails());
        assertEquals("system", creditScore.getCalculatedBy());
        assertTrue(creditScore.isCurrentScore());
        assertNotNull(creditScore.getCalculatedAt());
    }
    
    @Test
    void testCreditLevelMapping() {
        // 测试A级 (90分以上)
        CreditScore scoreA = new CreditScore(customer, 95, calculation, "system");
        assertEquals(CreditLevel.A, scoreA.getCreditLevel());
        assertEquals(120, scoreA.getPaymentTermDays());
        
        // 测试B级 (75-89分)
        CreditScore scoreB = new CreditScore(customer, 80, calculation, "system");
        assertEquals(CreditLevel.B, scoreB.getCreditLevel());
        assertEquals(90, scoreB.getPaymentTermDays());
        
        // 测试C级 (60-74分)
        CreditScore scoreC = new CreditScore(customer, 65, calculation, "system");
        assertEquals(CreditLevel.C, scoreC.getCreditLevel());
        assertEquals(60, scoreC.getPaymentTermDays());
        
        // 测试D级 (45-59分)
        CreditScore scoreD = new CreditScore(customer, 50, calculation, "system");
        assertEquals(CreditLevel.D, scoreD.getCreditLevel());
        assertEquals(30, scoreD.getPaymentTermDays());
        
        // 测试E级 (45分以下)
        CreditScore scoreE = new CreditScore(customer, 30, calculation, "system");
        assertEquals(CreditLevel.E, scoreE.getCreditLevel());
        assertEquals(0, scoreE.getPaymentTermDays());
    }
    
    @Test
    void testUpdateScore() {
        CreditScoreCalculation newCalculation = new CreditScoreCalculation(
            90,  // 内部交易分数提升
            80,  // 外部舆情分数提升
            85,  // 财务数据分数提升
            "更新后的计算详情"
        );
        
        creditScore.updateScore(88, newCalculation, "admin");
        
        assertEquals(88, creditScore.getScore());
        assertEquals(CreditLevel.B, creditScore.getCreditLevel());
        assertEquals(newCalculation, creditScore.getCalculationDetails());
        assertEquals("admin", creditScore.getCalculatedBy());
        assertNotNull(creditScore.getUpdatedAt());
    }
    
    @Test
    void testMarkAsNotCurrent() {
        assertTrue(creditScore.isCurrentScore());
        
        creditScore.markAsNotCurrent();
        
        assertFalse(creditScore.isCurrentScore());
    }
    
    @Test
    void testCreditLevelDescription() {
        assertEquals("B级: 75分, 月结90天", creditScore.getCreditLevelDescription());
        
        creditScore.setScore(95);
        assertEquals("A级: 90分, 月结120天", creditScore.getCreditLevelDescription());
    }
    
    @Test
    void testScoreValidation() {
        // 测试边界值
        CreditScore boundaryScore = new CreditScore(customer, 75, calculation, "system");
        assertEquals(CreditLevel.B, boundaryScore.getCreditLevel());
        
        boundaryScore.setScore(74);
        assertEquals(CreditLevel.C, boundaryScore.getCreditLevel());
        
        boundaryScore.setScore(90);
        assertEquals(CreditLevel.A, boundaryScore.getCreditLevel());
    }
    
    @Test
    void testCalculationDetailsIntegration() {
        assertNotNull(creditScore.getCalculationDetails());
        assertEquals(77, creditScore.getCalculationDetails().getTotalScore());
        
        // 验证计算详情中的各项分数
        assertEquals(80, creditScore.getCalculationDetails().getInternalTransactionScore());
        assertEquals(70, creditScore.getCalculationDetails().getExternalReputationScore());
        assertEquals(75, creditScore.getCalculationDetails().getFinancialDataScore());
    }
    
    @Test
    void testCustomerRelationship() {
        customer.addCreditScore(creditScore);
        
        assertTrue(customer.getCreditScores().contains(creditScore));
        assertEquals(customer, creditScore.getCustomer());
        assertEquals(creditScore, customer.getCurrentCreditScore());
    }
    
    @Test
    void testMultipleCreditScores() {
        // 添加第一个信用分
        customer.addCreditScore(creditScore);
        
        // 创建第二个信用分（更新的）
        CreditScoreCalculation newCalculation = new CreditScoreCalculation(85, 75, 80, "新计算");
        CreditScore newCreditScore = new CreditScore(customer, 82, newCalculation, "system");
        
        // 标记旧的为非当前状态
        creditScore.markAsNotCurrent();
        customer.addCreditScore(newCreditScore);
        
        assertEquals(2, customer.getCreditScores().size());
        assertEquals(newCreditScore, customer.getCurrentCreditScore());
        assertFalse(creditScore.isCurrentScore());
        assertTrue(newCreditScore.isCurrentScore());
    }
}