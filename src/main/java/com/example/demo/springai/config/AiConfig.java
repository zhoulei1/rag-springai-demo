package com.example.demo.springai.config;

import com.example.demo.springai.component.CustomChatMemoryStore;
import org.springframework.ai.chat.client.advisor.ChatModelCallAdvisor;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class AiConfig {

    @Value("${spring.ai.embedding.transformer.onnx.modelUri:classpath:/onnx/bge-small-zh/model.onnx}")
    private String modelResource;

    @Value("${spring.ai.embedding.transformer.tokenizer.uri:classpath:/onnx/bge-small-zh/tokenizer.json}")
    private String tokenizerResource;

    @Value("${spring.ai.embedding.transformer.onnx.modelOutputName:last_hidden_state}")
    private String modelOutputName;

    /**
     * <a href="https://springdoc.cn/spring-ai/api/advisors.html">Advisor配置</a>
     * 最好显示指定order，执行顺序一目了然
     *
     * */


    /**
     * <a href="https://springdoc.cn/spring-ai/api/chat-memory.html">聊天记忆MessageChatMemoryAdvisor</a>
     * 其他PromptChatMemoryAdvisor，VectorStoreChatMemoryAdvisor
     **/
    @Bean
    public ChatMemory chatMemory(CustomChatMemoryStore customChatMemoryStore) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(customChatMemoryStore)
                // sys 消息总是保留，包含 user 消息和 ai 消息（通常一条对话对应两条）
                .maxMessages(3)
                .build();
    }
    @Bean
    public MessageChatMemoryAdvisor messageChatMemoryAdvisor(ChatMemory chatMemory){
        return  MessageChatMemoryAdvisor.builder(chatMemory)
                .order(Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER)
                .build();
    }


    /**
     *<a href="https://springdoc.cn/spring-ai/api/retrieval-augmented-generation.html">检索增强（RAG）QuestionAnswerAdvisor</a>
     * RetrievalAugmentationAdvisor
     **/
    @Bean
    public EmbeddingModel embeddingModel() {
        TransformersEmbeddingModel model = new TransformersEmbeddingModel();
        model.setModelResource(modelResource);
        model.setTokenizerResource(tokenizerResource);
        model.setTokenizerOptions(Map.of("padding", "true"));
        model.setModelOutputName(modelOutputName);
        return model;
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public QuestionAnswerAdvisor questionAnswerAdvisor(VectorStore vectorStore) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .similarityThreshold(0.8)      // 最小相似度阈值
                        .topK(5)                       // 最大返回结果数
                        .build())
                .order(0)
                .build();
    }

    /**
     *<a href="https://docs.spring.io/spring-ai/reference/1.0/api/advisors.html">日志打印SimpleLoggerAdvisor</a>
     **/
    @Bean
    public SimpleLoggerAdvisor simpleLoggerAdvisor(){
       return SimpleLoggerAdvisor.builder()
               .order(10)
                .build();
    }

}
