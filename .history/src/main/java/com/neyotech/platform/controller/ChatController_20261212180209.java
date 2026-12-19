package com.neyotech.platform.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.neyotech.platform.model.CustomizeEntity;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

	private final ChatClient chatClient;

	public ChatController(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder.build();
	}

	/*
	 * public ChatController(ChatModel chatModel) {
	 * this.chatClient = ChatClient.builder(chatModel).build();
	 * }
	 */

	@PostMapping("/prompt")

	public ChatResponse chat(@RequestBody ChatRequest request) {

		if (request.query() == null || request.query().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
		}

		String response = chatClient.prompt()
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

		var response = chatClient.prompt()
				.user(request.query())
				.call()
				.entity(CustomizeEntity.class);

		return response;
	}

	public record ChatRequest(String query) {
	}

	public record ChatResponse(String response) {
	}
}
