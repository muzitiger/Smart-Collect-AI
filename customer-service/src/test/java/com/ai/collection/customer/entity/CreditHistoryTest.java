package com.ai.collection.customer.entity;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 信用历史记录实体类单元测试
 */
class CreditHistoryTest {
    
    private Customer customer;
    private CreditHistory creditHistory;
    private CreditScoreCalculation calculation;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        
        calculation = new CreditScoreCalculation(
            80,  // 内部交易分数
            70,  // 外部舆情分数
            75,  // 财务数据分数
            "信用分计算详情"
        );
        
        creditHistory = new CreditHistory(
            customer,
            65,  // 旧信用分
            77,  // 新信用分 (与计算结果一致)
            CreditLevel.C,  // 旧等级
            CreditLevel.B,  // 新等级
            CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION,
            "自动计算更新",
            "system"
        );
        
        creditHistory.setCalculationDetails(calculation);
    }
    
    @Test
    void testCreditHistoryCreation() {
        assertNotNull(creditHistory);
        assertEquals(customer, creditHistory.getCustomer());
        assertEquals(65, creditHistory.getOldCreditScore());
        assertEquals(77, creditHistory.getNewCreditScore());
        assertEquals(CreditLevel.C, creditHistory.getOldCreditLevel());
        assertEquals(CreditLevel.B, creditHistory.getNewCreditLevel());
        assertEquals(CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION, creditHistory.getChangeType());
        assertEquals("自动计算更新", creditHistory.getChangeReason());
        assertEquals("system", creditHistory.getChangedBy());
        assertEquals(calculation, creditHistory.getCalculationDetails());
        assertNotNull(creditHistory.getChangeDate());
    }
    
    @Test
    void testGetScoreChange() {
        Integer scoreChange = creditHistory.getScoreChange();
        
        assertNotNull(scoreChange);
        assertEquals(12, scoreChange); // 77 - 65 = 12
    }
    
    @Test
    void testGetScoreChangeWithNullValues() {
        CreditHistory historyWithNulls = new CreditHistory();
        historyWithNulls.setOldCreditScore(null);
        historyWithNulls.setNewCreditScore(78);
        
        assertNull(historyWithNulls.getScoreChange());
        
        historyWithNulls.setOldCreditScore(65);
        historyWithNulls.setNewCreditScore(null);
        
        assertNull(historyWithNulls.getScoreChange());
    }
    
    @Test
    void testIsLevelChanged() {
        assertTrue(creditHistory.isLevelChanged());
        
        // 创建等级未变更的记录
        CreditHistory noLevelChange = new CreditHistory(
            customer,
            76,  // 旧信用分
            78,  // 新信用分
            CreditLevel.B,  // 旧等级
            CreditLevel.B,  // 新等级（相同）
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT,
            "手动微调",
            "admin"
        );
        
        assertFalse(noLevelChange.isLevelChanged());
    }
    
    @Test
    void testCreditChangeTypeEnum() {
        // 测试所有变更类型
        assertEquals("自动计算", CreditHistory.CreditChangeType.AUTOMATIC_CALCULATION.getDescription());
        assertEquals("人工调整", CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT.getDescription());
        assertEquals("系统初始化", CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION.getDescription());
        assertEquals("白名单豁免", CreditHistory.CreditChangeType.WHITELIST_EXEMPTION.getDescription());
        assertEquals("风险预警", CreditHistory.CreditChangeType.RISK_WARNING.getDescription());
        assertEquals("付款行为", CreditHistory.CreditChangeType.PAYMENT_BEHAVIOR.getDescription());
        assertEquals("外部数据更新", CreditHistory.CreditChangeType.EXTERNAL_DATA_UPDATE.getDescription());
    }
    
    @Test
    void testManualAdjustmentHistory() {
        CreditHistory manualHistory = new CreditHistory(
            customer,
            78,  // 旧信用分
            85,  // 新信用分
            CreditLevel.B,  // 旧等级
            CreditLevel.B,  // 新等级
            CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT,
            "客户提供了新的财务证明",
            "admin"
        );
        
        assertEquals(7, manualHistory.getScoreChange());
        assertFalse(manualHistory.isLevelChanged());
        assertEquals(CreditHistory.CreditChangeType.MANUAL_ADJUSTMENT, manualHistory.getChangeType());
    }
    
    @Test
    void testSystemInitializationHistory() {
        CreditHistory initHistory = new CreditHistory(
            customer,
            null,  // 旧信用分（初始化时为空）
            30,    // 新信用分
            null,  // 旧等级（初始化时为空）
            CreditLevel.E,  // 新等级
            CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION,
            "新客户初始化",
            "system"
        );
        
        assertNull(initHistory.getScoreChange());
        assertTrue(initHistory.isLevelChanged()); // null != E
        assertEquals(CreditHistory.CreditChangeType.SYSTEM_INITIALIZATION, initHistory.getChangeType());
    }
    
    @Test
    void testWhitelistExemptionHistory() {
        CreditHistory whitelistHistory = new CreditHistory(
            customer,
            45,  // 旧信用分
            45,  // 新信用分（不变）
            CreditLevel.D,  // 旧等级
            CreditLevel.C,  // 新等级（白名单提升）
            CreditHistory.CreditChangeType.WHITELIST_EXEMPTION,
            "客户加入白名单，等级提升",
            "admin"
        );
        
        assertEquals(0, whitelistHistory.getScoreChange());
        assertTrue(whitelistHistory.isLevelChanged());
        assertEquals(CreditHistory.CreditChangeType.WHITELIST_EXEMPTION, whitelistHistory.getChangeType());
    }
    
    @Test
    void testRiskWarningHistory() {
        CreditHistory riskHistory = new CreditHistory(
            customer,
            75,  // 旧信用分
            40,  // 新信用分（大幅下降）
            CreditLevel.B,  // 旧等级
            CreditLevel.D,  // 新等级
            CreditHistory.CreditChangeType.RISK_WARNING,
            "检测到客户逾期风险",
            "risk_system"
        );
        
        assertEquals(-35, riskHistory.getScoreChange());
        assertTrue(riskHistory.isLevelChanged());
        assertEquals(CreditHistory.CreditChangeType.RISK_WARNING, riskHistory.getChangeType());
    }
    
    @Test
    void testPaymentBehaviorHistory() {
        CreditHistory paymentHistory = new CreditHistory(
            customer,
            60,  // 旧信用分
            72,  // 新信用分
            CreditLevel.C,  // 旧等级
            CreditLevel.B,  // 新等级
            CreditHistory.CreditChangeType.PAYMENT_BEHAVIOR,
            "客户按时付款记录良好",
            "payment_system"
        );
        
        assertEquals(12, paymentHistory.getScoreChange());
        assertTrue(paymentHistory.isLevelChanged());
        assertEquals(CreditHistory.CreditChangeType.PAYMENT_BEHAVIOR, paymentHistory.getChangeType());
    }
    
    @Test
    void testExternalDataUpdateHistory() {
        CreditHistory externalHistory = new CreditHistory(
            customer,
            70,  // 旧信用分
            68,  // 新信用分
            CreditLevel.C,  // 旧等级
            CreditLevel.C,  // 新等级
            CreditHistory.CreditChangeType.EXTERNAL_DATA_UPDATE,
            "企查查数据更新",
            "external_sync"
        );
        
        assertEquals(-2, externalHistory.getScoreChange());
        assertFalse(externalHistory.isLevelChanged());
        assertEquals(CreditHistory.CreditChangeType.EXTERNAL_DATA_UPDATE, externalHistory.getChangeType());
    }
    
    @Test
    void testCalculationDetailsIntegration() {
        assertNotNull(creditHistory.getCalculationDetails());
        assertEquals(77, creditHistory.getCalculationDetails().getTotalScore());
        
        // 验证计算详情与新信用分的一致性
        assertEquals(creditHistory.getNewCreditScore(), creditHistory.getCalculationDetails().getTotalScore());
    }
    
    @Test
    void testCustomerRelationship() {
        customer.getCreditHistory().add(creditHistory);
        
        assertTrue(customer.getCreditHistory().contains(creditHistory));
        assertEquals(customer, creditHistory.getCustomer());
    }
    
    @Test
    void testRemarksAndAdditionalInfo() {
        creditHistory.setRemarks("客户主动提供了更多财务信息，信用状况有所改善");
        
        assertEquals("客户主动提供了更多财务信息，信用状况有所改善", creditHistory.getRemarks());
        assertNotNull(creditHistory.getChangeDate());
        assertEquals("system", creditHistory.getChangedBy());
    }
}