package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 客户向量服务测试
 */
@ExtendWith(MockitoExtension.class)
class CustomerVectorServiceTest {
    
    @Mock
    private EmbeddingModel embeddingModel;
    
    @Mock
    private EmbeddingStore<TextSegment> embeddingStore;
    
    @InjectMocks
    private CustomerVectorService customerVectorService;
    
    private Customer testCustomer;
    
    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("CUST001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.B);
        testCustomer.setCreditScore(75);
        testCustomer.setPaymentTermDays(60);
        testCustomer.setAnnualPurchaseAmount(BigDecimal.valueOf(500000));
        testCustomer.setCooperationStartDate(LocalDate.now().minusYears(2));
    }
    
    @Test
    void testBuildCustomerProfile_BasicInfo() {
        // 执行测试
        String profile = customerVectorService.buildCustomerProfile(testCustomer);
        
        // 验证结果
        assertNotNull(profile);
        assertTrue(profile.contains("客户类型: REGULAR_CUSTOMER"));
        assertTrue(profile.contains("信用等级: B"));
        assertTrue(profile.contains("信用分: 75"));
        assertTrue(profile.contains("付款周期: 60天"));
        assertTrue(profile.contains("年采购金额: 50万元"));
        assertTrue(profile.contains("合作天数:"));
    }
    
    @Test
    void testBuildCustomerProfile_WithWhitelist() {
        // 添加白名单状态
        WhitelistStatus whitelistStatus = new WhitelistStatus();
        whitelistStatus.setActive(true);
        testCustomer.setWhitelistStatus(whitelistStatus);
        
        // 执行测试
        String profile = customerVectorService.buildCustomerProfile(testCustomer);
        
        // 验证结果
        assertTrue(profile.contains("白名单客户"));
    }
    
    @Test
    void testBuildCustomerProfile_WithQualityDeposit() {
        // 添加质保金
        QualityDeposit qualityDeposit = new QualityDeposit();
        qualityDeposit.setAmount(BigDecimal.valueOf(100000));
        testCustomer.setQualityDeposits(List.of(qualityDeposit));
        
        // 执行测试
        String profile = customerVectorService.buildCustomerProfile(testCustomer);
        
        // 验证结果
        assertTrue(profile.contains("质保金客户"));
    }
    
    @Test
    void testBuildCustomerProfile_WithCreditHistory() {
        // 添加信用历史
        CreditHistory history1 = new CreditHistory();
        history1.setOldCreditScore(70);
        history1.setNewCreditScore(75);
        
        CreditHistory history2 = new CreditHistory();
        history2.setOldCreditScore(65);
        history2.setNewCreditScore(70);
        
        testCustomer.setCreditHistory(List.of(history1, history2));
        
        // 执行测试
        String profile = customerVectorService.buildCustomerProfile(testCustomer);
        
        // 验证结果
        assertTrue(profile.contains("信用分上升趋势") || profile.contains("信用分稳定"));
    }
    
    @Test
    void testIndexCustomerProfile_Success() {
        // 准备Mock
        Embedding mockEmbedding = mock(Embedding.class);
        when(embeddingModel.embed(anyString())).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(anyString()).content()).thenReturn(mockEmbedding);
        
        // 执行测试
        assertDoesNotThrow(() -> customerVectorService.indexCustomerProfile(testCustomer));
        
        // 验证Mock调用
        verify(embeddingModel).embed(anyString());
        verify(embeddingStore).add(eq(mockEmbedding), any(TextSegment.class));
    }
    
    @Test
    void testIndexCustomerProfile_Exception() {
        // 配置Mock抛出异常
        when(embeddingModel.embed(anyString())).thenThrow(new RuntimeException("向量化失败"));
        
        // 执行测试并验证异常
        assertThrows(RuntimeException.class, () -> 
            customerVectorService.indexCustomerProfile(testCustomer));
    }
    
    @Test
    void testBatchIndexCustomers() {
        // 准备测试数据
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setCustomerName("客户1");
        customer1.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        customer1.setCreditLevel(CreditLevel.B);
        
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setCustomerName("客户2");
        customer2.setCustomerType(CustomerType.NEW_CUSTOMER);
        customer2.setCreditLevel(CreditLevel.C);
        
        List<Customer> customers = List.of(customer1, customer2);
        
        // 准备Mock
        Embedding mockEmbedding = mock(Embedding.class);
        when(embeddingModel.embed(anyString())).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(anyString()).content()).thenReturn(mockEmbedding);
        
        // 执行测试
        assertDoesNotThrow(() -> customerVectorService.batchIndexCustomers(customers));
        
        // 验证Mock调用次数
        verify(embeddingModel, times(2)).embed(anyString());
        verify(embeddingStore, times(2)).add(eq(mockEmbedding), any(TextSegment.class));
    }
    
    @Test
    void testFormatAmount() {
        // 测试金额格式化
        Customer customer1 = new Customer();
        customer1.setAnnualPurchaseAmount(BigDecimal.valueOf(5000));
        String profile1 = customerVectorService.buildCustomerProfile(customer1);
        assertTrue(profile1.contains("5000元"));
        
        Customer customer2 = new Customer();
        customer2.setAnnualPurchaseAmount(BigDecimal.valueOf(50000));
        String profile2 = customerVectorService.buildCustomerProfile(customer2);
        assertTrue(profile2.contains("5万元"));
        
        Customer customer3 = new Customer();
        customer3.setAnnualPurchaseAmount(BigDecimal.valueOf(5000000));
        String profile3 = customerVectorService.buildCustomerProfile(customer3);
        assertTrue(profile3.contains("500万元"));
    }
    
    @Test
    void testUpdateCustomerVector() {
        // 准备Mock
        Embedding mockEmbedding = mock(Embedding.class);
        when(embeddingModel.embed(anyString())).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(anyString()).content()).thenReturn(mockEmbedding);
        
        // 执行测试
        assertDoesNotThrow(() -> customerVectorService.updateCustomerVector(testCustomer));
        
        // 验证调用了重新索引
        verify(embeddingModel).embed(anyString());
        verify(embeddingStore).add(eq(mockEmbedding), any(TextSegment.class));
    }
    
    @Test
    void testRemoveCustomerVector() {
        // 执行测试 - 应该不抛出异常
        assertDoesNotThrow(() -> customerVectorService.removeCustomerVector(1L));
    }
    
    @Test
    void testFindSimilarCustomers() {
        // 准备Mock
        Embedding mockEmbedding = mock(Embedding.class);
        when(embeddingModel.embed(anyString())).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(anyString()).content()).thenReturn(mockEmbedding);
        
        // 创建Mock的相似客户匹配结果
        TextSegment mockSegment = TextSegment.from("similar profile");
        mockSegment.metadata().put("customerId", "2");
        mockSegment.metadata().put("customerName", "相似客户");
        
        dev.langchain4j.store.embedding.EmbeddingMatch<TextSegment> mockMatch = 
            new dev.langchain4j.store.embedding.EmbeddingMatch<>(0.8, "match1", mockEmbedding, mockSegment);
        
        when(embeddingStore.findRelevant(any(Embedding.class), eq(10), eq(0.7)))
            .thenReturn(List.of(mockMatch));
        
        // 执行测试
        List<Customer> similarCustomers = customerVectorService.findSimilarCustomers(testCustomer, 10);
        
        // 验证结果
        assertNotNull(similarCustomers);
        assertEquals(1, similarCustomers.size());
        assertEquals(2L, similarCustomers.get(0).getId());
        assertEquals("相似客户", similarCustomers.get(0).getCustomerName());
    }
}