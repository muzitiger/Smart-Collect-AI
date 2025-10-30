package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.credit.dto.RiskPredictionResult;
import com.ai.collection.credit.dto.RiskLevel;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AI风险预测服务测试
 */
@ExtendWith(MockitoExtension.class)
class AIRiskPredictionServiceTest {
    
    @Mock
    private EmbeddingModel embeddingModel;
    
    @Mock
    private EmbeddingStore<TextSegment> embeddingStore;
    
    @Mock
    private CustomerVectorService customerVectorService;
    
    @Mock
    private RiskModelTrainingService riskModelTrainingService;
    
    @InjectMocks
    private AIRiskPredictionService aiRiskPredictionService;
    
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
    void testPredictCustomerRisk_Success() {
        // 准备测试数据
        String customerProfile = "客户类型: REGULAR_CUSTOMER, 信用等级: B, 信用分: 75";
        Embedding mockEmbedding = mock(Embedding.class);
        
        TextSegment mockSegment = TextSegment.from("similar customer profile");
        mockSegment.metadata().put("customerId", "2");
        EmbeddingMatch<TextSegment> mockMatch = new EmbeddingMatch<>(0.8, "match1", mockEmbedding, mockSegment);
        
        // 配置Mock
        when(customerVectorService.buildCustomerProfile(testCustomer)).thenReturn(customerProfile);
        when(embeddingModel.embed(customerProfile)).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(customerProfile).content()).thenReturn(mockEmbedding);
        when(embeddingStore.findRelevant(any(Embedding.class), eq(10), eq(0.7)))
            .thenReturn(List.of(mockMatch));
        
        // 执行测试
        RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(testCustomer);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(testCustomer.getId(), result.getCustomerId());
        assertEquals(testCustomer.getCustomerName(), result.getCustomerName());
        assertNotNull(result.getRiskScore());
        assertNotNull(result.getRiskLevel());
        assertNotNull(result.getConfidence());
        assertTrue(result.getSimilarCustomerCount() >= 0);
        assertNotNull(result.getPredictionTime());
        
        // 验证Mock调用
        verify(customerVectorService).buildCustomerProfile(testCustomer);
        verify(embeddingModel).embed(customerProfile);
        verify(embeddingStore).findRelevant(any(Embedding.class), eq(10), eq(0.7));
    }
    
    @Test
    void testPredictCustomerRisk_NoSimilarCustomers() {
        // 准备测试数据
        String customerProfile = "客户类型: NEW_CUSTOMER";
        Embedding mockEmbedding = mock(Embedding.class);
        
        // 配置Mock - 没有相似客户
        when(customerVectorService.buildCustomerProfile(testCustomer)).thenReturn(customerProfile);
        when(embeddingModel.embed(customerProfile)).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(customerProfile).content()).thenReturn(mockEmbedding);
        when(embeddingStore.findRelevant(any(Embedding.class), eq(10), eq(0.7)))
            .thenReturn(List.of());
        
        // 执行测试
        RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(testCustomer);
        
        // 验证结果 - 应该返回默认预测
        assertNotNull(result);
        assertEquals(testCustomer.getId(), result.getCustomerId());
        assertEquals(0.5, result.getRiskScore());
        assertEquals(RiskLevel.MEDIUM, result.getRiskLevel());
        assertEquals(0.0, result.getConfidence());
        assertEquals(0, result.getSimilarCustomerCount());
        assertTrue(result.getRiskFactors().contains("数据不足"));
    }
    
    @Test
    void testPredictCustomerRisk_HighRiskCustomer() {
        // 创建高风险客户
        Customer highRiskCustomer = new Customer();
        highRiskCustomer.setId(2L);
        highRiskCustomer.setCustomerName("高风险客户");
        highRiskCustomer.setCreditScore(25); // 低信用分
        highRiskCustomer.setAnnualPurchaseAmount(BigDecimal.valueOf(50000)); // 低采购金额
        
        String customerProfile = "高风险客户特征";
        Embedding mockEmbedding = mock(Embedding.class);
        
        // 配置Mock
        when(customerVectorService.buildCustomerProfile(highRiskCustomer)).thenReturn(customerProfile);
        when(embeddingModel.embed(customerProfile)).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(customerProfile).content()).thenReturn(mockEmbedding);
        when(embeddingStore.findRelevant(any(Embedding.class), eq(10), eq(0.7)))
            .thenReturn(List.of());
        
        // 执行测试
        RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(highRiskCustomer);
        
        // 验证结果
        assertNotNull(result);
        assertTrue(result.getRiskFactors().contains("信用分过低"));
        assertTrue(result.getRiskFactors().contains("年采购金额较小"));
    }
    
    @Test
    void testBatchPredictRisk() {
        // 准备测试数据
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setCustomerName("客户1");
        
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setCustomerName("客户2");
        
        List<Customer> customers = List.of(customer1, customer2);
        
        // 配置Mock
        when(customerVectorService.buildCustomerProfile(any(Customer.class))).thenReturn("profile");
        when(embeddingModel.embed(anyString())).thenReturn(mock(dev.langchain4j.model.output.Response.class));
        when(embeddingModel.embed(anyString()).content()).thenReturn(mock(Embedding.class));
        when(embeddingStore.findRelevant(any(Embedding.class), eq(10), eq(0.7)))
            .thenReturn(List.of());
        
        // 执行测试
        List<RiskPredictionResult> results = aiRiskPredictionService.batchPredictRisk(customers);
        
        // 验证结果
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals(1L, results.get(0).getCustomerId());
        assertEquals(2L, results.get(1).getCustomerId());
    }
    
    @Test
    void testPredictCustomerRisk_ExceptionHandling() {
        // 配置Mock抛出异常
        when(customerVectorService.buildCustomerProfile(testCustomer))
            .thenThrow(new RuntimeException("向量化失败"));
        
        // 执行测试
        RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(testCustomer);
        
        // 验证结果 - 应该返回默认预测而不是抛出异常
        assertNotNull(result);
        assertEquals(testCustomer.getId(), result.getCustomerId());
        assertEquals(0.5, result.getRiskScore());
        assertEquals(RiskLevel.MEDIUM, result.getRiskLevel());
    }
    
    @Test
    void testRiskLevelDetermination() {
        // 测试不同风险分数对应的风险等级
        assertEquals(RiskLevel.LOW, RiskLevel.fromScore(0.1));
        assertEquals(RiskLevel.MEDIUM_LOW, RiskLevel.fromScore(0.3));
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromScore(0.5));
        assertEquals(RiskLevel.MEDIUM_HIGH, RiskLevel.fromScore(0.7));
        assertEquals(RiskLevel.HIGH, RiskLevel.fromScore(0.9));
    }
}