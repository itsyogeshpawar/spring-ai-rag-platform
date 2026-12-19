package com.neyotech.platform.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.neyotech.platform.model.CustomizeEntity;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

	private final ChatClient chatClientOllama;
	private final ChatClient chatClientOpenAi;

	public ChatController(@Qualifier("ollamaChatClient") ChatClient chatClientOllama,
			@Qualifier("openAiChatClient") ChatClient chatClientOpenAi) {
		this.chatClientOllama = chatClientOllama;
		this.chatClientOpenAi = chatClientOpenAi;
	}

	@PostMapping("/prompt")

	public ChatResponse chat(@RequestBody ChatRequest request) {

		if (request.query() == null || request.query().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
		}

		String response = chatClientOllama.prompt()
				.user(request.query())
				.call()
				.content();
		return new ChatResponse(response);
	}

	@PostMapping("/customize/prompt")
	public CustomizeEntity customizeChat(@RequestBody ChatRequest request) {

		if (request.query() == null || request.query().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
		}

		var response = chatClientOllama.prompt()
				.user(request.query())
				.call()
				.entity(CustomizeEntity.class);

		return response;
	}

	@PostMapping("/openai/customize/prompt")
	public ResponseEntity<ChatResponse> chatWithOpenAiModel(@RequestBody ChatRequest request) {
		if (request.query() == null || request.query().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
		}
		Prompt prompt1 = new Prompt(request.query(), OpenAiChatOptions.builder()
				.model("gpt-4o-mini")
				.temperature(0.3)
				.maxTokens(300)
				.build());

		String response = chatClientOpenAi.prompt()
				.user(request.query())
				.call()
				.content();
		return ResponseEntity.ok(new ChatResponse(response));
	}

	public record ChatRequest(String query) {
	}

	public record ChatResponse(String response) {
	}
}
