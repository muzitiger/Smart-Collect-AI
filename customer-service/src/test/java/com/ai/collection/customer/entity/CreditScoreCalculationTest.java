package com.ai.collection.customer.entity;

import com.ai.collection.common.entity.CreditScoreCalculation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用分计算测试
 */
class CreditScoreCalculationTest {
    
    private CreditScoreCalculation calculation;
    
    @BeforeEach
    void setUp() {
        calculation = new CreditScoreCalculation();
    }
    
    @Test
    void testCreditScoreCalculationWithAllComponents() {
        // 测试包含所有组件的信用分计算
        CreditScoreCalculation fullCalculation = new CreditScoreCalculation(
            80,  // 内部交易数据得分
            70,  // 外部舆情数据得分
            90,  // 财务数据得分
            "完整计算"
        );
        
        // 验证计算结果: 80*0.55 + 70*0.25 + 90*0.20 = 44 + 17.5 + 18 = 79.5 ≈ 80
        assertEquals(80, fullCalculation.getTotalScore());
        assertNotNull(fullCalculation.getCalculatedAt());
        assertEquals("完整计算", fullCalculation.getCalculationDetails());
    }
    
    @Test
    void testCreditScoreCalculationWithOnlyInternalData() {
        // 测试仅包含内部交易数据的计算
        CreditScoreCalculation internalOnly = new CreditScoreCalculation(
            90,  // 内部交易数据得分
            null,  // 无外部舆情数据
            null,  // 无财务数据
            "仅内部数据"
        );
        
        // 验证计算结果: 90*0.55 = 49.5 ≈ 50
        assertEquals(50, internalOnly.getTotalScore());
    }
    
    @Test
    void testCreditScoreCalculationWithPartialData() {
        // 测试包含部分数据的计算
        CreditScoreCalculation partialCalculation = new CreditScoreCalculation(
            85,  // 内部交易数据得分
            75,  // 外部舆情数据得分
            null,  // 无财务数据
            "部分数据计算"
        );
        
        // 验证计算结果: 85*0.55 + 75*0.25 = 46.75 + 18.75 = 65.5 ≈ 66
        assertEquals(66, partialCalculation.getTotalScore());
    }
    
    @Test
    void testCreditScoreCalculationWithNullInternalData() {
        // 测试内部交易数据为空的情况
        CreditScoreCalculation nullInternal = new CreditScoreCalculation(
            null,  // 内部交易数据为空
            80,    // 外部舆情数据得分
            90,    // 财务数据得分
            "内部数据缺失"
        );
        
        // 内部交易数据为空时，总分应该为null
        assertNull(nullInternal.getTotalScore());
    }
    
    @Test
    void testSettersAndRecalculation() {
        // 测试通过setter方法设置值并重新计算
        calculation.setInternalTransactionScore(80);
        assertEquals(44, calculation.getTotalScore()); // 80*0.55 = 44
        
        calculation.setExternalReputationScore(60);
        assertEquals(59, calculation.getTotalScore()); // 80*0.55 + 60*0.25 = 44 + 15 = 59
        
        calculation.setFinancialDataScore(70);
        assertEquals(73, calculation.getTotalScore()); // 80*0.55 + 60*0.25 + 70*0.20 = 44 + 15 + 14 = 73
    }
    
    @Test
    void testBoundaryValues() {
        // 测试边界值
        CreditScoreCalculation boundaryTest = new CreditScoreCalculation(
            0,    // 最低分
            100,  // 最高分
            50,   // 中等分
            "边界值测试"
        );
        
        // 验证计算结果: 0*0.55 + 100*0.25 + 50*0.20 = 0 + 25 + 10 = 35
        assertEquals(35, boundaryTest.getTotalScore());
    }
    
    @Test
    void testCalculationTimestamp() {
        // 测试计算时间戳
        LocalDateTime beforeCreation = LocalDateTime.now();
        
        CreditScoreCalculation timestampTest = new CreditScoreCalculation(
            75, 80, 85, "时间戳测试"
        );
        
        LocalDateTime afterCreation = LocalDateTime.now();
        
        assertNotNull(timestampTest.getCalculatedAt());
        assertTrue(timestampTest.getCalculatedAt().isAfter(beforeCreation) || 
                  timestampTest.getCalculatedAt().isEqual(beforeCreation));
        assertTrue(timestampTest.getCalculatedAt().isBefore(afterCreation) || 
                  timestampTest.getCalculatedAt().isEqual(afterCreation));
    }
}