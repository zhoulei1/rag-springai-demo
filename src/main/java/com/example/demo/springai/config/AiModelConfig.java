package com.example.demo.springai.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiModelConfig {

    @Value("${deepseek.api-key}")
    private String deepSeekApiKey;
    @Value("${deepseek.model-name:deepseek-chat}")
    private String deepSeekModelName;
    @Value("${deepseek.base-url:https://api.deepseek.com}")
    private String deepSeekBaseUrl;

    @Value("${qianwen.api-key}")
    private String qianwenApiKey;
    @Value("${qianwen.model-name:qwen3.7-flash-2026-07-15}")
    private String qianwenModelName;
    @Value("${qianwen.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String qianwenBaseUrl;

    @Bean
    public ChatModel deepseekChatModel() {
        return OpenAiChatModel.builder()
                .openAiApi(OpenAiApi.builder()
                        .baseUrl(deepSeekBaseUrl)
                        .apiKey(deepSeekApiKey)
                        .completionsPath("/chat/completions")
                        .build())
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(deepSeekModelName)
                        .build())
                .build();
    }

    @Bean
    public ChatModel qwenChatModel() {
        return OpenAiChatModel.builder()
                .openAiApi(OpenAiApi.builder()
                        .baseUrl(qianwenBaseUrl)
                        .apiKey(qianwenApiKey)
                        .completionsPath("/chat/completions")
                        .build())
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(qianwenModelName)
                        .build())
                .build();
    }
}
