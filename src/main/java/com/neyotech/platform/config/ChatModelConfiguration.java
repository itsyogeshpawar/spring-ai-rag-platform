package com.neyotech.platform.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatModelConfiguration {

    @Bean
    ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") OllamaChatModel model) {
        return ChatClient.builder(model).build();
    }

    @Bean
    ChatClient openAiChatClient(@Qualifier("openAiChatModel") OpenAiChatModel model) {
        return ChatClient.builder(model).build();
    }
}
