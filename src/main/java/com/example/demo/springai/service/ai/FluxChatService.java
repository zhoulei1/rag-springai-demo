package com.example.demo.springai.service.ai;

import com.example.demo.springai.enums.AiTypeEnum;
import com.example.demo.springai.factory.AiClientFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 负责与LLM大模型交互。
 */
@Service
public class FluxChatService {
    @Autowired
    private AiClientFactory aiClientFactory;

    public Flux<String> chatStream(AiTypeEnum aiTypeEnum,String chatId, String message) {
        ChatClient chatClient = aiClientFactory.createChatClient(aiTypeEnum);
        return chatClient.prompt()
                .user(message)
                // 以 chatId 作为会话 id 隔离记忆
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }




}
