package com.neyotech.platform.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.neyotech.platform.model.CustomizeEntity;

@RestController
public class MultiModelController {
    private final ChatClient ollamaChatClient;
    private final ChatClient openAiChatClient;

    public MultiModelController(
            @Qualifier("ollamaChatClient") ChatClient ollamaChatClient,
            @Qualifier("openAiChatClient") ChatClient openAiChatClient) {
        this.ollamaChatClient = ollamaChatClient;
        this.openAiChatClient = openAiChatClient;
    }

    @PostMapping("/api/chat/ollama")
    public ChatResponse chatWithOllama(@RequestBody ChatRequest request) {
        if (request.query() == null || request.query().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
        }

        String response = ollamaChatClient.prompt()
                .user(request.query())
                .call()
                .content();
        return new ChatResponse(response);
    }

    @PostMapping("/api/chat/openai")
    public ChatResponse chatWithOpenAi(@RequestBody ChatRequest request) {
        if (request.query() == null || request.query().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
        }

        String response = openAiChatClient.prompt()
                .user(request.query())
                .call()
                .content();
        return new ChatResponse(response);
    }

    @PostMapping("/api/openAi/customize/prompt")
    public CustomizeEntity customizeOpenAiPrompt(@RequestBody CustomizePromptRequest request) {
        if (request.request() == null || request.request().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request must not be blank");
        }

        var response = openAiChatClient.prompt()
                .user(request.request())
                .call()
                .entity(CustomizeEntity.class);
                return response;
    }

    @GetMapping("/get/openai/metadata")
    public ResponseEntity<ChatResponseMetadata> chat(
            @RequestParam(value = "q", required = true) String q) {
        System.out.println("Received query: " + q);
        var resultResponse = this.openAiChatClient
                .prompt(q)
                .call()
                .chatResponse()
                .getMetadata();
        return ResponseEntity.ok(resultResponse);
    }

    @GetMapping("/get/ollama/metadata")
    public ResponseEntity<ChatResponseMetadata> chatWithLama(
            @RequestParam(value = "prompt", required = true) String prompt) {
        System.out.println("Received query: " + prompt);
        var resultResponse = this.ollamaChatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getMetadata();
        return ResponseEntity.ok(resultResponse);
    }

    public record ChatRequest(String query) {
    }

    public record CustomizePromptRequest(String request) {
    }

    public record ChatResponse(String response) {
    }
}
