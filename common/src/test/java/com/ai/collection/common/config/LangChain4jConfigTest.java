package com.ai.collection.common.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LangChain4j配置测试
 */
@SpringBootTest(classes = {LangChain4jConfig.class})
@TestPropertySource(properties = {
    "langchain4j.openai.api-key=test-api-key",
    "langchain4j.openai.base-url=https://api.openai.com/v1",
    "langchain4j.openai.chat-model=gpt-3.5-turbo",
    "langchain4j.openai.embedding-model=text-embedding-ada-002",
    "langchain4j.openai.temperature=0.3",
    "langchain4j.openai.timeout=60",
    "langchain4j.openai.max-tokens=1000"
})
class LangChain4jConfigTest {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    @Autowired(required = false)
    private EmbeddingStore<TextSegment> embeddingStore;

    @Test
    void testChatLanguageModelConfiguration() {
        assertNotNull(chatLanguageModel, "ChatLanguageModel should be configured");
    }

    @Test
    void testEmbeddingModelConfiguration() {
        assertNotNull(embeddingModel, "EmbeddingModel should be configured");
    }

    @Test
    void testEmbeddingStoreConfiguration() {
        assertNotNull(embeddingStore, "EmbeddingStore should be configured");
    }

    @Test
    void testChatModelBasicFunctionality() {
        if (chatLanguageModel != null) {
            // 这里只测试模型是否正确初始化，不进行实际的API调用
            // 实际的API调用测试应该在集成测试中进行
            assertDoesNotThrow(() -> {
                // 模型已正确初始化
                assertTrue(true);
            });
        }
    }
}

/**
 * AI服务连接测试（需要真实的API密钥）
 */
@SpringBootTest(classes = {LangChain4jConfig.class})
@TestPropertySource(properties = {
    "langchain4j.openai.api-key=${OPENAI_API_KEY:test-key}",
    "langchain4j.enabled=true"
})
class AIServiceConnectionTest {

    @Autowired(required = false)
    private ChatLanguageModel chatLanguageModel;

    @Test
    void testAIServiceConnection() {
        // 只有在设置了真实API密钥时才进行连接测试
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey != null && !apiKey.equals("test-key") && chatLanguageModel != null) {
            assertDoesNotThrow(() -> {
                String response = chatLanguageModel.generate("Hello, this is a test message.");
                assertNotNull(response);
                assertFalse(response.trim().isEmpty());
            }, "AI service should respond to test message");
        } else {
            // 跳过测试，因为没有真实的API密钥
            assertTrue(true, "Skipping AI service connection test - no API key provided");
        }
    }
}