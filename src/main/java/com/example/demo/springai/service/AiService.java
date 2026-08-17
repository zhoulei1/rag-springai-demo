package com.example.demo.springai.service;


import com.example.demo.springai.entity.ChatMessage;
import com.example.demo.springai.pojo.QueryVo;
import com.example.demo.springai.service.ai.FluxChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@Slf4j
public class AiService{
    @Autowired
    private ChatMessageService chatMessageService;

    @Autowired
    private FluxChatService fluxChatService;

    public Flux<String> chatStream(QueryVo queryVo) throws Exception {
        // 1. 保存用户消息
        ChatMessage userMsg = new ChatMessage();
        userMsg.setChatId(queryVo.getChatId());
        userMsg.setUserId(queryVo.getUserId());
        userMsg.setMessageText(queryVo.getMessage());
        userMsg.setChatMessageType(MessageType.USER);
        log.info("chatStream save userMessage:{}", userMsg);
        chatMessageService.save(userMsg);


        // 2. 流式调用 + 收集全文后保存 AI 消息
        StringBuilder fullResponse = new StringBuilder();
        return fluxChatService.chatStream(queryVo.getAiType(),queryVo.getChatId(),queryVo.getMessage())
                .doOnNext(fullResponse::append)
                .doFinally(signalType -> {
                    String aiText = fullResponse.toString();
                    log.info("streamChat 完成, signal={}, aiText长度={}", signalType, aiText.length());
                    if (!aiText.isEmpty()) {
                        ChatMessage aiMsg = new ChatMessage();
                        aiMsg.setChatId(queryVo.getChatId());
                        aiMsg.setUserId(queryVo.getUserId());
                        aiMsg.setMessageText(aiText);
                        aiMsg.setChatMessageType(MessageType.ASSISTANT);
                        log.info("chatStream save aiMessage:{}", aiMsg);
                        chatMessageService.save(aiMsg);
                    }
                });
    }
}
