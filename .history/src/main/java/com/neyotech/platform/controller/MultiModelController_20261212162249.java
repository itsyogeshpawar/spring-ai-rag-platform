package com.neyotech.platform.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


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
    @GetMapping("/chat")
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
    

    public record ChatRequest(String query) {
    }

    public record ChatResponse(String response) {
    }
}
