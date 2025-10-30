package com.ai.collection.customer.entity;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.WhitelistType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 客户实体类单元测试
 */
class CustomerEntityTest {
    
    private Customer customer;
    
    @BeforeEach
    void setUp() {
        customer = new Customer("CUST001", "测试客户", CustomerType.NEW_CUSTOMER);
    }
    
    @Test
    void testCustomerCreation() {
        assertNotNull(customer);
        assertEquals("CUST001", customer.getCustomerCode());
        assertEquals("测试客户", customer.getCustomerName());
        assertEquals(CustomerType.NEW_CUSTOMER, customer.getCustomerType());
        assertEquals(CreditLevel.E, customer.getCreditLevel());
        assertEquals(30, customer.getCreditScore());
        assertEquals(0, customer.getPaymentTermDays());
        assertTrue(customer.getIsActive());
    }
    
    @Test
    void testUpdateCreditScore() {
        // 测试信用分更新和等级自动调整
        customer.updateCreditScore(75);
        
        assertEquals(75, customer.getCreditScore());
        assertEquals(CreditLevel.B, customer.getCreditLevel());
        assertEquals(90, customer.getPaymentTermDays());
    }
    
    @Test
    void testCreditLevelMapping() {
        // 测试各个信用等级的映射
        customer.updateCreditScore(95);
        assertEquals(CreditLevel.A, customer.getCreditLevel());
        
        customer.updateCreditScore(80);
        assertEquals(CreditLevel.B, customer.getCreditLevel());
        
        customer.updateCreditScore(65);
        assertEquals(CreditLevel.C, customer.getCreditLevel());
        
        customer.updateCreditScore(50);
        assertEquals(CreditLevel.D, customer.getCreditLevel());
        
        customer.updateCreditScore(25);
        assertEquals(CreditLevel.E, customer.getCreditLevel());
    }
    
    @Test
    void testWhitelistStatus() {
        // 测试白名单状态
        assertFalse(customer.isWhitelisted());
        
        WhitelistStatus whitelistStatus = new WhitelistStatus(
            customer,
            LocalDate.now(),
            LocalDate.now().plusMonths(6),
            Set.of(WhitelistType.COLLECTION_EXEMPT),
            "战略合作伙伴",
            "admin"
        );
        
        customer.setWhitelistStatus(whitelistStatus);
        assertTrue(customer.isWhitelisted());
    }
    
    @Test
    void testQualityDeposit() {
        // 测试质保金状态
        assertFalse(customer.hasActiveQualityDeposit());
        
        QualityDeposit deposit = new QualityDeposit(
            customer,
            new BigDecimal("100000.00"),
            LocalDate.now().plusYears(1),
            "CONTRACT001",
            "测试项目"
        );
        
        customer.getQualityDeposits().add(deposit);
        assertTrue(customer.hasActiveQualityDeposit());
    }
    
    @Test
    void testCustomerValidation() {
        // 测试客户数据验证 - 在单元测试中，JPA验证不会自动触发
        Customer invalidCustomer = new Customer();
        
        // 验证默认值设置
        assertNull(invalidCustomer.getCustomerCode());
        assertNull(invalidCustomer.getCustomerName());
        assertNull(invalidCustomer.getCustomerType());
    }
    
    @Test
    void testBusinessLogic() {
        // 测试业务逻辑
        customer.setAnnualPurchaseAmount(new BigDecimal("1000000.00"));
        customer.setCooperationStartDate(LocalDate.now().minusYears(2));
        
        // 验证年采购金额
        assertTrue(customer.getAnnualPurchaseAmount().compareTo(BigDecimal.ZERO) > 0);
        
        // 验证合作时间
        assertTrue(customer.getCooperationStartDate().isBefore(LocalDate.now()));
    }
}