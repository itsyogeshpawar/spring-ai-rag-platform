package com.neyotech.platform.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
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

    public MultiModelController(@Qualifier("ollamaChatClient") OllamaChatModel ollamaChatModel, @Qualifier("openAiChatClient") OpenAiChatModel openAiChatModel) {
        this.ollamaChatClient = ChatClient.builder(ollamaChatModel).build();
        this.openAiChatClient = ChatClient.builder(openAiChatModel).build();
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
    public ResponseEntity<String> chat(
        @RequestParam(value = "q", required = true) String q) {
            System.out.println("Received query: " + q);
        var resultResponse = this.openAiChatClient
                .prompt(q)
                .call()
                .content();
        return ResponseEntity.ok(resultResponse);
    }
    

    public record ChatRequest(String query) {
    }

    public record ChatResponse(String response) {
    }
}
