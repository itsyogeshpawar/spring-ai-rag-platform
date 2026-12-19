package com.neyotech.platform.controller;

import org.springframework.ai.chat.client.ChatClient;

public class MultiModelController {
    private final ChatClient openAiClient;
    private final ChatClient ollamaClient;

    public MultiModelController(ChatClient openAiClient, ChatClient ollamaClient) {
        this.openAiClient = ChatClient.builder(openAiClient).build();
        this.ollamaClient = ChatClient.builder(ollamaClient).build();

    }
    
}
