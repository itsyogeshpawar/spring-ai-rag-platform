package com.neyotech.platform.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatModelConfiguration {

        @Bean(name = "openAiChatClient")
        public ChatClient openAiChatModel(OpenAiChatModel openAiChatModel) {
                return ChatClient.builder(openAiChatModel).build();
        }

        @Bean(name = "ollamaChatClient")
        public ChatClient ollamaChatModel(OllamaChatModel ollamaChatModel) {
                return ChatClient.builder(ollamaChatModel).build();
        }

       /*  @Bean
        OllamaChatModel ollamaChatModel(
                        @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl,
                        @Value("${spring.ai.ollama.chat.model:llama3.2}") String model) {
                return OllamaChatModel.builder()
                                .ollamaApi(OllamaApi.builder().baseUrl(baseUrl).build())
                                .options(OllamaChatOptions.builder().model(model).build())
                                .build();
        } */

        /*
         * @Bean
         * OpenAiChatModel openAiChatModel(
         * 
         * @Value("${spring.ai.openai.api-key}") String apiKey,
         * 
         * @Value("${spring.ai.openai.chat.model:gpt-4o-mini}") String model) {
         * return OpenAiChatModel.builder()
         * .options(OpenAiChatOptions.builder()
         * .apiKey(apiKey)
         * .model(model)
         * .build())
         * .build();
         * }
         */
}
