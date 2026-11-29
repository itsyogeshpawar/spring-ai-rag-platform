package com.neyotech.platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.server.ResponseStatusException;

class ChatControllerTest {

	@Test
	void sendsQueryToChatClientAndReturnsResponse() {
		ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
		ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);
		when(chatClientBuilder.build()).thenReturn(chatClient);
		when(chatClient.prompt().user("Hello").call().content()).thenReturn("Hi there");

		ChatController controller = new ChatController(chatClientBuilder);

		assertEquals("Hi there", controller.chat(new ChatController.ChatRequest("Hello")).response());
	}

	@Test
	void rejectsBlankQueries() {
		ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);
		ChatController controller = new ChatController(chatClientBuilder);

		assertThrows(ResponseStatusException.class,
				() -> controller.chat(new ChatController.ChatRequest("  ")));
	}
}
