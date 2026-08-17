package com.example.demo.springai.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@NoArgsConstructor
@Document("chatMessage")
public class ChatMessage {

    private String messageId;
    private String chatId;
    private String userId;
    private String messageText;
    private MessageType chatMessageType;
    private Date createTime;
}
