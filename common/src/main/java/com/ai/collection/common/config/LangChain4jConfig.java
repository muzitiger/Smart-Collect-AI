package com.ai.collection.common.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * LangChain4j配置类
 * 配置AI模型和相关服务
 */
@Configuration
@ConditionalOnProperty(name = "langchain4j.enabled", havingValue = "true", matchIfMissing = true)
public class LangChain4jConfig {

    @Value("${langchain4j.openai.api-key:}")
    private String openAiApiKey;

    @Value("${langchain4j.openai.base-url:https://api.openai.com/v1}")
    private String openAiBaseUrl;

    @Value("${langchain4j.openai.chat-model:gpt-3.5-turbo}")
    private String chatModelName;

    @Value("${langchain4j.openai.embedding-model:text-embedding-ada-002}")
    private String embeddingModelName;

    @Value("${langchain4j.openai.temperature:0.3}")
    private Double temperature;

    @Value("${langchain4j.openai.timeout:60}")
    private Integer timeoutSeconds;

    @Value("${langchain4j.openai.max-tokens:1000}")
    private Integer maxTokens;

    /**
     * 配置OpenAI聊天模型
     */
    @Bean
    @Primary
    public ChatLanguageModel chatLanguageModel() {
        if (openAiApiKey == null || openAiApiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("OpenAI API key is required. Please set langchain4j.openai.api-key property.");
        }

        return OpenAiChatModel.builder()
                .apiKey(openAiApiKey)
                .baseUrl(openAiBaseUrl)
                .modelName(chatModelName)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .maxTokens(maxTokens)
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    /**
     * 配置OpenAI嵌入模型
     */
    @Bean
    @Primary
    public EmbeddingModel embeddingModel() {
        if (openAiApiKey == null || openAiApiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("OpenAI API key is required. Please set langchain4j.openai.api-key property.");
        }

        return OpenAiEmbeddingModel.builder()
                .apiKey(openAiApiKey)
                .baseUrl(openAiBaseUrl)
                .modelName(embeddingModelName)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    /**
     * 配置内存向量存储
     * 生产环境建议使用持久化的向量数据库如Pinecone、Weaviate等
     */
    @Bean
    @Primary
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }
}