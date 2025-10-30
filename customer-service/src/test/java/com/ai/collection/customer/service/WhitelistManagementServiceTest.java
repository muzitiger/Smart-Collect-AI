package com.ai.collection.customer.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.WhitelistType;
import com.ai.collection.customer.dto.WhitelistRequest;
import com.ai.collection.customer.dto.WhitelistResponse;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.WhitelistStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 白名单管理服务测试
 */
@ExtendWith(MockitoExtension.class)
class WhitelistManagementServiceTest {

    @Mock
    private WhitelistStatusRepository whitelistStatusRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private WhitelistManagementService whitelistManagementService;

    private Customer strategicCustomer;
    private Customer regularCustomer;
    private Customer newCustomer;
    private WhitelistRequest validRequest;

    @BeforeEach
    void setUp() {
        // 创建战略客户
        strategicCustomer = new Customer("CUST001", "战略客户A", CustomerType.STRATEGIC_PARTNER);
        strategicCustomer.setId(1L);
        strategicCustomer.setCreditLevel(CreditLevel.A);
        strategicCustomer.setAnnualPurchaseAmount(new BigDecimal("5000000"));
        strategicCustomer.setCooperationStartDate(LocalDate.now().minusYears(3));
        strategicCustomer.setIsActive(true);

        // 创建普通客户
        regularCustomer = new Customer("CUST002", "普通客户B", CustomerType.REGULAR_CUSTOMER);
        regularCustomer.setId(2L);
        regularCustomer.setCreditLevel(CreditLevel.B);
        regularCustomer.setAnnualPurchaseAmount(new BigDecimal("1500000"));
        regularCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));
        regularCustomer.setIsActive(true);

        // 创建新客户
        newCustomer = new Customer("CUST003", "新客户C", CustomerType.NEW_CUSTOMER);
        newCustomer.setId(3L);
        newCustomer.setCreditLevel(CreditLevel.E);
        newCustomer.setCooperationStartDate(LocalDate.now().minusMonths(3));
        newCustomer.setIsActive(true);

        // 创建有效的白名单申请
        validRequest = new WhitelistRequest();
        validRequest.setCustomerId(1L);
        validRequest.setStartDate(LocalDate.now().plusDays(1));
        validRequest.setEndDate(LocalDate.now().plusMonths(6));
        validRequest.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT, WhitelistType.PAYMENT_TERM_EXEMPT));
        validRequest.setReason("战略合作伙伴，申请催收豁免和账期豁免");
        validRequest.setApprovedBy("财务经理");
    }

    @Test
    void testApplyWhitelist_StrategicCustomer_Success() {
        // Given
        when(customerRepository.findById(1L)).thenReturn(Optional.of(strategicCustomer));
        when(whitelistStatusRepository.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(whitelistStatusRepository.save(any(WhitelistStatus.class))).thenAnswer(invocation -> {
            WhitelistStatus whitelist = invocation.getArgument(0);
            whitelist.setId(1L);
            return whitelist;
        });
        when(customerRepository.save(any(Customer.class))).thenReturn(strategicCustomer);

        // When
        WhitelistResponse response = whitelistManagementService.applyWhitelist(validRequest);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        assertEquals("战略客户A", response.getCustomerName());
        assertEquals("CUST001", response.getCustomerCode());
        assertTrue(response.getIsActive());
        assertEquals(validRequest.getExemptionTypes(), response.getExemptionTypes());

        verify(whitelistStatusRepository).save(any(WhitelistStatus.class));
        verify(customerRepository).save(strategicCustomer);
    }

    @Test
    void testApplyWhitelist_RegularCustomer_Success() {
        // Given
        validRequest.setCustomerId(2L);
        validRequest.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT)); // 普通客户不能申请信用分豁免
        
        when(customerRepository.findById(2L)).thenReturn(Optional.of(regularCustomer));
        when(whitelistStatusRepository.findByCustomerId(2L)).thenReturn(Optional.empty());
        when(whitelistStatusRepository.save(any(WhitelistStatus.class))).thenAnswer(invocation -> {
            WhitelistStatus whitelist = invocation.getArgument(0);
            whitelist.setId(2L);
            return whitelist;
        });
        when(customerRepository.save(any(Customer.class))).thenReturn(regularCustomer);

        // When
        WhitelistResponse response = whitelistManagementService.applyWhitelist(validRequest);

        // Then
        assertNotNull(response);
        assertEquals(2L, response.getCustomerId());
        assertTrue(response.getIsActive());
    }

    @Test
    void testApplyWhitelist_NewCustomer_ThrowsException() {
        // Given
        validRequest.setCustomerId(3L);
        when(customerRepository.findById(3L)).thenReturn(Optional.of(newCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("新客户和风险预警客户不能申请白名单", exception.getMessage());
        verify(whitelistStatusRepository, never()).save(any());
    }

    @Test
    void testApplyWhitelist_CustomerNotFound_ThrowsException() {
        // Given
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());
        validRequest.setCustomerId(999L);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("客户不存在: 999", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_ExistingActiveWhitelist_ThrowsException() {
        // Given
        WhitelistStatus existingWhitelist = new WhitelistStatus();
        existingWhitelist.setIsActive(true);
        
        when(customerRepository.findById(1L)).thenReturn(Optional.of(strategicCustomer));
        when(whitelistStatusRepository.findByCustomerId(1L)).thenReturn(Optional.of(existingWhitelist));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("客户已有活跃的白名单状态", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_InvalidDateRange_ThrowsException() {
        // Given
        validRequest.setEndDate(LocalDate.now().minusDays(1)); // 结束日期早于开始日期
        when(customerRepository.findById(1L)).thenReturn(Optional.of(strategicCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("结束日期不能早于开始日期", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_ExceedsMaxDuration_ThrowsException() {
        // Given
        validRequest.setEndDate(LocalDate.now().plusYears(2)); // 超过1年期限
        when(customerRepository.findById(1L)).thenReturn(Optional.of(strategicCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("白名单期限不能超过1年", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_RegularCustomerCreditScoreExempt_ThrowsException() {
        // Given
        validRequest.setCustomerId(2L);
        validRequest.setExemptionTypes(Set.of(WhitelistType.CREDIT_SCORE_EXEMPT)); // 普通客户申请信用分豁免
        when(customerRepository.findById(2L)).thenReturn(Optional.of(regularCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("普通客户不能申请信用分豁免", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_RegularCustomerLowCreditLevel_ThrowsException() {
        // Given
        regularCustomer.setCreditLevel(CreditLevel.C); // C级信用等级
        validRequest.setCustomerId(2L);
        validRequest.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(regularCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("普通客户信用等级需要B级以上才能申请白名单", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_RegularCustomerInsufficientPurchaseAmount_ThrowsException() {
        // Given
        regularCustomer.setAnnualPurchaseAmount(new BigDecimal("500000")); // 低于100万
        validRequest.setCustomerId(2L);
        validRequest.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(regularCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("普通客户年采购金额需≥100万才能申请白名单", exception.getMessage());
    }

    @Test
    void testApplyWhitelist_RegularCustomerShortCooperationTime_ThrowsException() {
        // Given
        regularCustomer.setCooperationStartDate(LocalDate.now().minusMonths(6)); // 合作时间不足1年
        validRequest.setCustomerId(2L);
        validRequest.setExemptionTypes(Set.of(WhitelistType.COLLECTION_EXEMPT));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(regularCustomer));

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.applyWhitelist(validRequest));
        
        assertEquals("普通客户合作时间需要≥1年才能申请白名单", exception.getMessage());
    }

    @Test
    void testUpdateWhitelist_Success() {
        // Given
        WhitelistStatus existingWhitelist = new WhitelistStatus();
        existingWhitelist.setId(1L);
        existingWhitelist.setIsActive(true);
        existingWhitelist.setCustomer(strategicCustomer);
        
        when(whitelistStatusRepository.findById(1L)).thenReturn(Optional.of(existingWhitelist));
        when(whitelistStatusRepository.save(any(WhitelistStatus.class))).thenReturn(existingWhitelist);

        // When
        WhitelistResponse response = whitelistManagementService.updateWhitelist(1L, validRequest);

        // Then
        assertNotNull(response);
        verify(whitelistStatusRepository).save(existingWhitelist);
    }

    @Test
    void testUpdateWhitelist_WhitelistNotFound_ThrowsException() {
        // Given
        when(whitelistStatusRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> whitelistManagementService.updateWhitelist(999L, validRequest));
        
        assertEquals("白名单不存在: 999", exception.getMessage());
    }

    @Test
    void testUpdateWhitelist_InactiveWhitelist_ThrowsException() {
        // Given
        WhitelistStatus inactiveWhitelist = new WhitelistStatus();
        inactiveWhitelist.setId(1L);
        inactiveWhitelist.setIsActive(false);
        
        when(whitelistStatusRepository.findById(1L)).thenReturn(Optional.of(inactiveWhitelist));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, 
                () -> whitelistManagementService.updateWhitelist(1L, validRequest));
        
        assertEquals("非活跃白名单不能更新", exception.getMessage());
    }

    @Test
    void testDeactivateWhitelist_Success() {
        // Given
        WhitelistStatus whitelist = new WhitelistStatus();
        whitelist.setId(1L);
        whitelist.setIsActive(true);
        
        when(whitelistStatusRepository.findById(1L)).thenReturn(Optional.of(whitelist));
        when(whitelistStatusRepository.save(any(WhitelistStatus.class))).thenReturn(whitelist);

        // When
        whitelistManagementService.deactivateWhitelist(1L, "测试停用");

        // Then
        verify(whitelistStatusRepository).save(whitelist);
        assertFalse(whitelist.getIsActive());
        assertEquals(LocalDate.now(), whitelist.getEndDate());
    }

    @Test
    void testHasExemption_WithExemption_ReturnsTrue() {
        // Given
        WhitelistStatus whitelist = new WhitelistStatus();
        whitelist.setIsActive(true);
        whitelist.setStartDate(LocalDate.now().minusDays(1));
        whitelist.setEndDate(LocalDate.now().plusDays(30));
        whitelist.addExemption(WhitelistType.COLLECTION_EXEMPT);
        
        when(whitelistStatusRepository.findByCustomerId(1L)).thenReturn(Optional.of(whitelist));

        // When
        boolean hasExemption = whitelistManagementService.hasExemption(1L, WhitelistType.COLLECTION_EXEMPT);

        // Then
        assertTrue(hasExemption);
    }

    @Test
    void testHasExemption_WithoutExemption_ReturnsFalse() {
        // Given
        WhitelistStatus whitelist = new WhitelistStatus();
        whitelist.setIsActive(true);
        whitelist.setStartDate(LocalDate.now().minusDays(1));
        whitelist.setEndDate(LocalDate.now().plusDays(30));
        
        when(whitelistStatusRepository.findByCustomerId(1L)).thenReturn(Optional.of(whitelist));

        // When
        boolean hasExemption = whitelistManagementService.hasExemption(1L, WhitelistType.COLLECTION_EXEMPT);

        // Then
        assertFalse(hasExemption);
    }

    @Test
    void testHasExemption_NoWhitelist_ReturnsFalse() {
        // Given
        when(whitelistStatusRepository.findByCustomerId(1L)).thenReturn(Optional.empty());

        // When
        boolean hasExemption = whitelistManagementService.hasExemption(1L, WhitelistType.COLLECTION_EXEMPT);

        // Then
        assertFalse(hasExemption);
    }
}