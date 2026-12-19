package com.neyotech.platform.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
public class MultiModelController {
    private final ChatClient openAiChatClient;
    private final ChatClient ollamaChatClient;

    public MultiModelController(OpenAiChatModel openAiChatClient, OllamaChatModel ollamaChatClient) {
        this.openAiChatClient = ChatClient.builder(openAiChatClient).build();
        this.ollamaChatClient = ChatClient.builder(ollamaChatClient).build();

    }
    @PostMapping("/api/chat/multi-model")

	public ChatResponse chat(@RequestBody ChatRequest request) {

		if (request.query() == null || request.query().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
		}

		String response = ollamaChatClient.prompt()
				.user(request.query())
				.call()
				.content();
		return new ChatResponse(response);
	}

	public record ChatRequest(String query) {
	}

	public record ChatResponse(String response) {
	}
}
