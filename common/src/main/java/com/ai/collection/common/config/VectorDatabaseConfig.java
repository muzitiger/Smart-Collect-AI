package com.ai.collection.common.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 向量数据库配置
 * 配置用于存储客户特征向量的向量数据库
 */
@Configuration
public class VectorDatabaseConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(VectorDatabaseConfig.class);
    
    /**
     * 配置向量存储
     * 这里使用内存存储作为示例，生产环境建议使用持久化的向量数据库如Pinecone、Weaviate等
     */
    @Bean
    @ConditionalOnMissingBean
    public EmbeddingStore<TextSegment> embeddingStore() {
        logger.info("初始化向量数据库存储");
        
        // 使用内存向量存储
        // 生产环境可以替换为其他向量数据库实现
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
        
        logger.info("向量数据库存储初始化完成");
        return store;
    }
    
    // 如果需要使用其他向量数据库，可以在这里添加配置
    // 例如：Pinecone、Weaviate、Chroma等
    
    /*
    // Pinecone配置示例
    @Bean
    @ConditionalOnProperty(name = "vector.store.type", havingValue = "pinecone")
    public EmbeddingStore<TextSegment> pineconeEmbeddingStore(
            @Value("${pinecone.api-key}") String apiKey,
            @Value("${pinecone.environment}") String environment,
            @Value("${pinecone.index-name}") String indexName) {
        
        return PineconeEmbeddingStore.builder()
            .apiKey(apiKey)
            .environment(environment)
            .indexName(indexName)
            .build();
    }
    */
    
    /*
    // Weaviate配置示例
    @Bean
    @ConditionalOnProperty(name = "vector.store.type", havingValue = "weaviate")
    public EmbeddingStore<TextSegment> weaviateEmbeddingStore(
            @Value("${weaviate.url}") String url,
            @Value("${weaviate.api-key:}") String apiKey) {
        
        return WeaviateEmbeddingStore.builder()
            .scheme("http")
            .host(url)
            .apiKey(apiKey)
            .objectClass("CustomerProfile")
            .build();
    }
    */
}