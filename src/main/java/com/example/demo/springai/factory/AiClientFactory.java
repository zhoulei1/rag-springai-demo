package com.example.demo.springai.factory;

import com.example.demo.springai.component.ChatModelComponent;
import com.example.demo.springai.enums.AiTypeEnum;
import com.example.demo.springai.service.ai.FluxChatService;
import com.example.demo.springai.tools.PhonePriceTool;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;

@Configuration
@Slf4j
public class AiClientFactory {

    @Autowired
    private ChatModelComponent chatModelComponent;
    @Autowired
    private QuestionAnswerAdvisor questionAnswerAdvisor;
    @Autowired
    private SimpleLoggerAdvisor simpleLoggerAdvisor;
    @Autowired
    private MessageChatMemoryAdvisor messageChatMemoryAdvisor;
    @Autowired
    private PhonePriceTool phonePriceTool;

    @Value("classpath:phone-prompt-template.txt")
    private Resource systemPromptResource;

    private String systemPrompt;

    @PostConstruct
    public void init() throws Exception {
        this.systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        log.info("系统提示词加载完成, 长度={}", systemPrompt.length());
    }

    public ChatClient createChatClient(AiTypeEnum aiTypeEnum) {
        ChatModel chatModel = chatModelComponent.getChatModel(aiTypeEnum);

        return  ChatClient.builder(chatModel)
                .defaultSystem(systemPrompt)
                .defaultAdvisors(
                        messageChatMemoryAdvisor, // chat-memory advisor
                        questionAnswerAdvisor ,// RAG advisor
                        simpleLoggerAdvisor // log advisor
                )
                .defaultTools(phonePriceTool)
                .build();
    }
}
