package com.ai.collection.customer.integration;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.WhitelistType;
import com.ai.collection.customer.dto.WhitelistRequest;
import com.ai.collection.customer.dto.WhitelistResponse;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.WhitelistStatusRepository;
import com.ai.collection.customer.service.WhitelistManagementService;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 白名单管理集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WhitelistManagementIntegrationTest {

    @Autowired
    private WhitelistManagementService whitelistManagementService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private WhitelistStatusRepository whitelistStatusRepository;

    private Customer strategicCustomer;
    private Customer regularCustomer;

    @BeforeEach
    void setUp() {
        // 清理数据
        whitelistStatusRepository.deleteAll();
        customerRepository.deleteAll();

        // 创建测试客户
        strategicCustomer = new Customer("TEST001", "测试战略客户", CustomerType.STRATEGIC_PARTNER);
        strategicCustomer.setCreditLevel(CreditLevel.A);
        strategicCustomer.setAnnualPurchaseAmount(new BigDecimal("5000000"));
        strategicCustomer.setCooperationStartDate(LocalDate.now().minusYears(3));
        strategicCustomer.setIsActive(true);
        strategicCustomer = customerRepository.save(strategicCustomer);

        regularCustomer = new Customer("TEST002", "测试普通客户", CustomerType.REGULAR_CUSTOMER);
        regularCustomer.setCreditLevel(CreditLevel.B);
        regularCustomer.setAnnualPurchaseAmount(new BigDecimal("1500000"));
        regularCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));
        regularCustomer.setIsActive(true);
        regularCustomer = customerRepository.save(regularCustomer);
    }

    @Test
    void testCompleteWhitelistWorkflow() {
        // 1. 申请白名单
        WhitelistRequest request = new WhitelistRequest();
        request.setCustomerId(strategicCustomer.getId());
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusMonths(6));
        request.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT, WhitelistType.PAYMENT_TERM_EXEMPT));
        request.setReason("战略合作伙伴白名单申请");
        request.setApprovedBy("财务经理");

        WhitelistResponse response = whitelistManagementService.applyWhitelist(request);

        // 验证申请结果
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(strategicCustomer.getId(), response.getCustomerId());
        assertEquals("测试战略客户", response.getCustomerName());
        assertEquals("TEST001", response.getCustomerCode());
        assertTrue(response.getIsActive());
        assertEquals(request.getExemptionTypes(), response.getExemptionTypes());

        // 2. 验证数据库中的记录
        Optional<WhitelistStatus> savedWhitelist = whitelistStatusRepository.findById(response.getId());
        assertTrue(savedWhitelist.isPresent());
        assertEquals(strategicCustomer.getId(), savedWhitelist.get().getCustomer().getId());

        // 3. 检查客户豁免状态
        assertTrue(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.COLLECTION_EXEMPT));
        assertTrue(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.PAYMENT_TERM_EXEMPT));
        assertFalse(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.CREDIT_SCORE_EXEMPT));

        // 4. 更新白名单
        request.setEndDate(LocalDate.now().plusMonths(3));
        request.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        
        WhitelistResponse updatedResponse = whitelistManagementService.updateWhitelist(response.getId(), request);
        assertEquals(request.getExemptionTypes(), updatedResponse.getExemptionTypes());

        // 5. 停用白名单
        whitelistManagementService.deactivateWhitelist(response.getId(), "测试停用");
        
        // 验证停用结果
        Optional<WhitelistResponse> deactivatedWhitelist = whitelistManagementService.getCustomerWhitelist(strategicCustomer.getId());
        assertTrue(deactivatedWhitelist.isPresent());
        assertFalse(deactivatedWhitelist.get().getIsActive());
        
        // 验证豁免失效
        assertFalse(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.COLLECTION_EXEMPT));
    }

    @Test
    void testRegularCustomerWhitelistRestrictions() {
        WhitelistRequest request = new WhitelistRequest();
        request.setCustomerId(regularCustomer.getId());
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusMonths(6));
        request.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        request.setReason("普通客户白名单申请");
        request.setApprovedBy("财务经理");

        // 普通客户可以申请催收豁免
        WhitelistResponse response = whitelistManagementService.applyWhitelist(request);
        assertNotNull(response);
        assertTrue(response.getIsActive());

        // 停用当前白名单
        whitelistManagementService.deactivateWhitelist(response.getId(), "测试");

        // 普通客户不能申请信用分豁免
        request.setExemptionTypes(Set.of(WhitelistType.CREDIT_SCORE_EXEMPT));
        
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(request));
        assertEquals("普通客户不能申请信用分豁免", exception.getMessage());
    }

    @Test
    void testWhitelistExpiryProcessing() {
        // 创建即将到期的白名单
        WhitelistStatus expiringWhitelist = new WhitelistStatus(
                strategicCustomer,
                LocalDate.now().minusDays(30),
                LocalDate.now().plusDays(3), // 3天后到期
                Set.of(WhitelistType.COLLECTION_EXEMPT),
                "即将到期的白名单",
                "测试人员"
        );
        expiringWhitelist = whitelistStatusRepository.save(expiringWhitelist);

        // 创建已过期的白名单
        WhitelistStatus expiredWhitelist = new WhitelistStatus(
                regularCustomer,
                LocalDate.now().minusDays(60),
                LocalDate.now().minusDays(1), // 昨天已过期
                Set.of(WhitelistType.PAYMENT_TERM_EXEMPT),
                "已过期的白名单",
                "测试人员"
        );
        expiredWhitelist = whitelistStatusRepository.save(expiredWhitelist);

        // 测试获取即将到期的白名单
        List<WhitelistResponse> expiringWhitelists = whitelistManagementService.getExpiringWhitelists();
        assertEquals(1, expiringWhitelists.size());
        assertEquals(expiringWhitelist.getId(), expiringWhitelists.get(0).getId());
        assertTrue(expiringWhitelists.get(0).getIsExpiringSoon());

        // 测试自动处理过期白名单
        whitelistManagementService.processExpiredWhitelists();

        // 验证过期白名单被自动停用
        Optional<WhitelistStatus> processedExpiredWhitelist = whitelistStatusRepository.findById(expiredWhitelist.getId());
        assertTrue(processedExpiredWhitelist.isPresent());
        assertFalse(processedExpiredWhitelist.get().getIsActive());

        // 验证即将到期的白名单仍然活跃
        Optional<WhitelistStatus> stillActiveWhitelist = whitelistStatusRepository.findById(expiringWhitelist.getId());
        assertTrue(stillActiveWhitelist.isPresent());
        assertTrue(stillActiveWhitelist.get().getIsActive());
    }

    @Test
    void testWhitelistQueryMethods() {
        // 创建多个白名单
        WhitelistStatus whitelist1 = new WhitelistStatus(
                strategicCustomer,
                LocalDate.now(),
                LocalDate.now().plusMonths(6),
                Set.of(WhitelistType.COLLECTION_EXEMPT),
                "白名单1",
                "审批人1"
        );
        whitelist1 = whitelistStatusRepository.save(whitelist1);

        Customer anotherCustomer = new Customer("TEST003", "另一个客户", CustomerType.STRATEGIC_PARTNER);
        anotherCustomer.setCreditLevel(CreditLevel.A);
        anotherCustomer.setIsActive(true);
        anotherCustomer = customerRepository.save(anotherCustomer);

        WhitelistStatus whitelist2 = new WhitelistStatus(
                anotherCustomer,
                LocalDate.now(),
                LocalDate.now().plusMonths(3),
                Set.of(WhitelistType.PAYMENT_TERM_EXEMPT),
                "白名单2",
                "审批人2"
        );
        whitelist2 = whitelistStatusRepository.save(whitelist2);

        // 测试获取所有活跃白名单
        List<WhitelistResponse> activeWhitelists = whitelistManagementService.getActiveWhitelists();
        assertEquals(2, activeWhitelists.size());

        // 测试获取特定客户的白名单
        Optional<WhitelistResponse> customerWhitelist = whitelistManagementService.getCustomerWhitelist(strategicCustomer.getId());
        assertTrue(customerWhitelist.isPresent());
        assertEquals(whitelist1.getId(), customerWhitelist.get().getId());

        // 测试豁免检查
        assertTrue(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.COLLECTION_EXEMPT));
        assertFalse(whitelistManagementService.hasExemption(strategicCustomer.getId(), WhitelistType.PAYMENT_TERM_EXEMPT));
        
        assertTrue(whitelistManagementService.hasExemption(anotherCustomer.getId(), WhitelistType.PAYMENT_TERM_EXEMPT));
        assertFalse(whitelistManagementService.hasExemption(anotherCustomer.getId(), WhitelistType.COLLECTION_EXEMPT));
    }

    @Test
    void testWhitelistValidationRules() {
        WhitelistRequest request = new WhitelistRequest();
        request.setCustomerId(strategicCustomer.getId());
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusYears(2)); // 超过1年限制
        request.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        request.setReason("测试超长期限");
        request.setApprovedBy("测试人员");

        // 测试期限超过1年的限制
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(request));
        assertEquals("白名单期限不能超过1年", exception.getMessage());

        // 测试结束日期早于开始日期
        request.setStartDate(LocalDate.now().plusDays(10));
        request.setEndDate(LocalDate.now().plusDays(5));
        
        exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(request));
        assertEquals("结束日期不能早于开始日期", exception.getMessage());

        // 测试开始日期早于当前日期
        request.setStartDate(LocalDate.now().minusDays(1));
        request.setEndDate(LocalDate.now().plusDays(30));
        
        exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(request));
        assertEquals("开始日期不能早于当前日期", exception.getMessage());
    }
}