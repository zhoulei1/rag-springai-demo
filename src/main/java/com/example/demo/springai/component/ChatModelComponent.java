package com.example.demo.springai.component;

import com.example.demo.springai.enums.AiTypeEnum;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class ChatModelComponent {
    @Autowired
    @Qualifier("qwenChatModel")
    private ChatModel qwenChatModel;

    @Autowired
    @Qualifier("deepseekChatModel")
    private ChatModel deepseekChatModel;

    public ChatModel getChatModel(AiTypeEnum aiType) {
        return switch (aiType) {
            case QIANWEN -> qwenChatModel;
            case DEEPSEEK -> deepseekChatModel;
        };
    }

}
