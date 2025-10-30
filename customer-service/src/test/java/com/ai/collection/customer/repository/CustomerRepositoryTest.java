package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.WhitelistType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 客户Repository测试
 */
@DataJpaTest
@Import(com.ai.collection.customer.CustomerTestConfiguration.class)
@ActiveProfiles("test")
class CustomerRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private WhitelistStatusRepository whitelistStatusRepository;
    
    @Autowired
    private QualityDepositRepository qualityDepositRepository;
    
    private Customer testCustomer;
    
    @BeforeEach
    void setUp() {
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditScore(75);
        testCustomer.updateCreditLevel(CreditLevel.B);
        testCustomer.setAnnualPurchaseAmount(new BigDecimal("500000.00"));
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(1));
        testCustomer.setContactPerson("张三");
        testCustomer.setContactPhone("13800138000");
        testCustomer.setContactEmail("zhangsan@example.com");
        
        entityManager.persistAndFlush(testCustomer);
    }
    
    @Test
    void testFindByCustomerCode() {
        Optional<Customer> found = customerRepository.findByCustomerCode("CUST001");
        
        assertTrue(found.isPresent());
        assertEquals("测试客户", found.get().getCustomerName());
        assertEquals(CustomerType.REGULAR_CUSTOMER, found.get().getCustomerType());
    }
    
    @Test
    void testFindByCustomerNameContaining() {
        List<Customer> customers = customerRepository.findByCustomerNameContaining("测试");
        
        assertFalse(customers.isEmpty());
        assertEquals(1, customers.size());
        assertEquals("测试客户", customers.get(0).getCustomerName());
    }
    
    @Test
    void testFindByCreditLevel() {
        List<Customer> customers = customerRepository.findByCreditLevel(CreditLevel.B);
        
        assertFalse(customers.isEmpty());
        assertTrue(customers.stream().allMatch(c -> c.getCreditLevel() == CreditLevel.B));
    }
    
    @Test
    void testFindByCustomerType() {
        List<Customer> customers = customerRepository.findByCustomerType(CustomerType.REGULAR_CUSTOMER);
        
        assertFalse(customers.isEmpty());
        assertTrue(customers.stream().allMatch(c -> c.getCustomerType() == CustomerType.REGULAR_CUSTOMER));
    }
    
    @Test
    void testFindByCreditScoreLessThan() {
        // 创建一个低信用分客户
        Customer lowCreditCustomer = new Customer("CUST002", "低信用客户", CustomerType.NEW_CUSTOMER);
        lowCreditCustomer.setCreditScore(30);
        entityManager.persistAndFlush(lowCreditCustomer);
        
        List<Customer> customers = customerRepository.findByCreditScoreLessThan(50);
        
        assertFalse(customers.isEmpty());
        assertTrue(customers.stream().allMatch(c -> c.getCreditScore() < 50));
    }
    
    @Test
    void testFindByAnnualPurchaseAmountGreaterThan() {
        List<Customer> customers = customerRepository.findByAnnualPurchaseAmountGreaterThan(new BigDecimal("100000.00"));
        
        assertFalse(customers.isEmpty());
        assertTrue(customers.stream().allMatch(c -> 
            c.getAnnualPurchaseAmount().compareTo(new BigDecimal("100000.00")) > 0));
    }
    
    @Test
    void testFindWhitelistedCustomers() {
        // 创建白名单状态
        WhitelistStatus whitelistStatus = new WhitelistStatus(
            testCustomer,
            LocalDate.now(),
            LocalDate.now().plusMonths(6),
            Set.of(WhitelistType.COLLECTION_EXEMPT),
            "测试白名单",
            "admin"
        );
        
        testCustomer.setWhitelistStatus(whitelistStatus);
        entityManager.persistAndFlush(testCustomer);
        entityManager.persistAndFlush(whitelistStatus);
        
        List<Customer> whitelistedCustomers = customerRepository.findWhitelistedCustomers();
        
        assertFalse(whitelistedCustomers.isEmpty());
        assertTrue(whitelistedCustomers.stream().allMatch(Customer::isWhitelisted));
    }
    
    @Test
    void testFindCustomersWithActiveQualityDeposits() {
        // 创建质保金记录
        QualityDeposit deposit = new QualityDeposit(
            testCustomer,
            new BigDecimal("100000.00"),
            LocalDate.now().plusYears(1),
            "CONTRACT001",
            "测试项目"
        );
        
        testCustomer.getQualityDeposits().add(deposit);
        entityManager.persistAndFlush(testCustomer);
        entityManager.persistAndFlush(deposit);
        
        List<Customer> customersWithDeposits = customerRepository.findCustomersWithActiveQualityDeposits();
        
        assertFalse(customersWithDeposits.isEmpty());
        assertTrue(customersWithDeposits.stream().allMatch(Customer::hasActiveQualityDeposit));
    }
    
    @Test
    void testFindByContactInfo() {
        List<Customer> customers = customerRepository.findByContactPersonContainingOrContactPhoneContainingOrContactEmailContaining(
            "张三", "", "");
        
        assertFalse(customers.isEmpty());
        assertEquals(1, customers.size());
        assertEquals("张三", customers.get(0).getContactPerson());
    }
    
    @Test
    void testCountCustomersByCreditLevel() {
        // 创建不同信用等级的客户
        Customer customerA = new Customer("CUST003", "A级客户", CustomerType.STRATEGIC_PARTNER);
        customerA.setCreditScore(95);
        customerA.updateCreditLevel(CreditLevel.A);
        entityManager.persistAndFlush(customerA);
        
        Customer customerC = new Customer("CUST004", "C级客户", CustomerType.NEW_CUSTOMER);
        customerC.setCreditScore(65);
        customerC.updateCreditLevel(CreditLevel.C);
        entityManager.persistAndFlush(customerC);
        
        List<Object[]> results = customerRepository.countCustomersByCreditLevel();
        
        assertFalse(results.isEmpty());
        // 验证统计结果包含不同的信用等级
        assertTrue(results.stream().anyMatch(result -> result[0] == CreditLevel.A));
        assertTrue(results.stream().anyMatch(result -> result[0] == CreditLevel.B));
        assertTrue(results.stream().anyMatch(result -> result[0] == CreditLevel.C));
    }
    
    @Test
    void testCountCustomersByType() {
        // 创建不同类型的客户
        Customer strategicCustomer = new Customer("CUST005", "战略客户", CustomerType.STRATEGIC_PARTNER);
        entityManager.persistAndFlush(strategicCustomer);
        
        Customer newCustomer = new Customer("CUST006", "新客户", CustomerType.NEW_CUSTOMER);
        entityManager.persistAndFlush(newCustomer);
        
        List<Object[]> results = customerRepository.countCustomersByType();
        
        assertFalse(results.isEmpty());
        // 验证统计结果包含不同的客户类型
        assertTrue(results.stream().anyMatch(result -> result[0] == CustomerType.REGULAR_CUSTOMER));
        assertTrue(results.stream().anyMatch(result -> result[0] == CustomerType.STRATEGIC_PARTNER));
        assertTrue(results.stream().anyMatch(result -> result[0] == CustomerType.NEW_CUSTOMER));
    }
    
    @Test
    void testSaveAndFindCustomer() {
        Customer newCustomer = new Customer("CUST007", "新测试客户", CustomerType.LONG_TERM_PARTNER);
        newCustomer.setCreditScore(85);
        newCustomer.setContactPerson("李四");
        
        Customer saved = customerRepository.save(newCustomer);
        
        assertNotNull(saved.getId());
        assertEquals("CUST007", saved.getCustomerCode());
        assertEquals("新测试客户", saved.getCustomerName());
        assertEquals(85, saved.getCreditScore());
        
        Optional<Customer> found = customerRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("李四", found.get().getContactPerson());
    }
}