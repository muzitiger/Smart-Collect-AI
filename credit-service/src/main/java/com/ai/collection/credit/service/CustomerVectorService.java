package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 客户向量化服务
 * 负责将客户特征转换为向量并存储到向量数据库
 */
@Service
public class CustomerVectorService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerVectorService.class);
    
    @Autowired
    private EmbeddingModel embeddingModel;
    
    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;
    
    /**
     * 为客户创建特征向量并存储
     */
    public void indexCustomerProfile(Customer customer) {
        try {
            logger.info("开始为客户创建向量索引: customerId={}", customer.getId());
            
            // 1. 构建客户特征描述
            String profile = buildCustomerProfile(customer);
            
            // 2. 生成向量嵌入
            Embedding embedding = embeddingModel.embed(profile).content();
            
            // 3. 创建文本段并添加元数据
            TextSegment segment = TextSegment.from(profile);
            addMetadata(segment, customer);
            
            // 4. 存储到向量数据库
            embeddingStore.add(embedding, segment);
            
            logger.info("客户向量索引创建成功: customerId={}", customer.getId());
            
        } catch (Exception e) {
            logger.error("客户向量索引创建失败: customerId={}", customer.getId(), e);
            throw new RuntimeException("向量索引创建失败", e);
        }
    }
    
    /**
     * 批量索引客户
     */
    public void batchIndexCustomers(List<Customer> customers) {
        logger.info("开始批量索引客户: count={}", customers.size());
        
        customers.forEach(this::indexCustomerProfile);
        
        logger.info("批量索引完成: count={}", customers.size());
    }
    
    /**
     * 构建客户特征描述
     */
    public String buildCustomerProfile(Customer customer) {
        StringBuilder profile = new StringBuilder();
        
        // 基本信息
        profile.append("客户类型: ").append(customer.getCustomerType()).append(", ");
        profile.append("信用等级: ").append(customer.getCreditLevel()).append(", ");
        
        if (customer.getCreditScore() != null) {
            profile.append("信用分: ").append(customer.getCreditScore()).append(", ");
        }
        
        if (customer.getPaymentTermDays() != null) {
            profile.append("付款周期: ").append(customer.getPaymentTermDays()).append("天, ");
        }
        
        // 财务信息
        if (customer.getAnnualPurchaseAmount() != null) {
            profile.append("年采购金额: ").append(formatAmount(customer.getAnnualPurchaseAmount())).append(", ");
        }
        
        // 合作时长
        if (customer.getCooperationStartDate() != null) {
            long cooperationDays = ChronoUnit.DAYS.between(customer.getCooperationStartDate(), LocalDate.now());
            profile.append("合作天数: ").append(cooperationDays).append(", ");
        }
        
        // 特殊状态
        if (customer.getWhitelistStatus() != null && customer.getWhitelistStatus().isActive()) {
            profile.append("白名单客户, ");
        }
        
        if (customer.getQualityDeposits() != null && !customer.getQualityDeposits().isEmpty()) {
            profile.append("质保金客户, ");
        }
        
        // 信用历史特征
        if (customer.getCreditHistory() != null && !customer.getCreditHistory().isEmpty()) {
            profile.append(buildCreditHistoryFeatures(customer.getCreditHistory()));
        }
        
        return profile.toString();
    }
    
    /**
     * 构建信用历史特征
     */
    private String buildCreditHistoryFeatures(List<CreditHistory> creditHistory) {
        StringBuilder features = new StringBuilder();
        
        // 信用分变化趋势
        if (creditHistory.size() >= 2) {
            CreditHistory latest = creditHistory.get(0);
            CreditHistory previous = creditHistory.get(1);
            
            int scoreDiff = latest.getNewCreditScore() - previous.getNewCreditScore();
            if (scoreDiff > 0) {
                features.append("信用分上升趋势, ");
            } else if (scoreDiff < 0) {
                features.append("信用分下降趋势, ");
            } else {
                features.append("信用分稳定, ");
            }
        }
        
        // 信用分调整频率
        long adjustmentCount = creditHistory.stream()
            .filter(h -> Math.abs(h.getNewCreditScore() - h.getOldCreditScore()) > 5)
            .count();
        
        if (adjustmentCount > 3) {
            features.append("信用分波动较大, ");
        } else if (adjustmentCount > 1) {
            features.append("信用分适度调整, ");
        } else {
            features.append("信用分稳定, ");
        }
        
        return features.toString();
    }
    
    /**
     * 格式化金额
     */
    private String formatAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.valueOf(1000000)) >= 0) {
            return amount.divide(BigDecimal.valueOf(10000)).intValue() + "万元";
        } else if (amount.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            return amount.divide(BigDecimal.valueOf(10000)).intValue() + "万元";
        } else {
            return amount.intValue() + "元";
        }
    }
    
    /**
     * 添加元数据到文本段
     */
    private void addMetadata(TextSegment segment, Customer customer) {
        segment.metadata().put("customerId", customer.getId().toString());
        segment.metadata().put("customerCode", customer.getCustomerCode());
        segment.metadata().put("customerName", customer.getCustomerName());
        segment.metadata().put("customerType", customer.getCustomerType().name());
        segment.metadata().put("creditLevel", customer.getCreditLevel().name());
        
        if (customer.getCreditScore() != null) {
            segment.metadata().put("creditScore", customer.getCreditScore().toString());
        }
        
        if (customer.getAnnualPurchaseAmount() != null) {
            segment.metadata().put("annualPurchaseAmount", customer.getAnnualPurchaseAmount().toString());
        }
        
        segment.metadata().put("indexedAt", LocalDate.now().toString());
    }
    
    /**
     * 更新客户向量
     */
    public void updateCustomerVector(Customer customer) {
        // 先删除旧的向量（如果存在）
        removeCustomerVector(customer.getId());
        
        // 重新创建向量索引
        indexCustomerProfile(customer);
    }
    
    /**
     * 删除客户向量
     */
    public void removeCustomerVector(Long customerId) {
        try {
            // 注意：这里需要根据实际使用的向量数据库实现删除逻辑
            // 不同的向量数据库有不同的删除方式
            logger.info("删除客户向量: customerId={}", customerId);
            
        } catch (Exception e) {
            logger.error("删除客户向量失败: customerId={}", customerId, e);
        }
    }
    
    /**
     * 查找相似客户
     */
    public List<Customer> findSimilarCustomers(Customer customer, int limit) {
        String profile = buildCustomerProfile(customer);
        Embedding queryEmbedding = embeddingModel.embed(profile).content();
        
        return embeddingStore.findRelevant(queryEmbedding, limit, 0.7)
            .stream()
            .map(match -> {
                String customerId = match.embedded().metadata().get("customerId");
                // 这里需要根据customerId查询完整的Customer对象
                // 简化处理，返回基本信息
                Customer similarCustomer = new Customer();
                similarCustomer.setId(Long.parseLong(customerId));
                similarCustomer.setCustomerName(match.embedded().metadata().get("customerName"));
                return similarCustomer;
            })
            .collect(Collectors.toList());
    }
}