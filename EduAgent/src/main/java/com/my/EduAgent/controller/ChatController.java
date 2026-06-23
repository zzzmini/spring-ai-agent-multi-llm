package com.my.EduAgent.controller;

import com.my.EduAgent.service.ChatService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.awt.*;

@RestController
public class ChatController {
    private final ChatModel chatModel;
    private final ChatService chatService;

    public ChatController(ChatModel chatModel, ChatService chatService) {
        this.chatModel = chatModel;
        this.chatService = chatService;
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam String subject,
            @RequestParam String tone,
            @RequestParam String message,
            @RequestParam String sessionId) {
        return chatService.chat(subject, tone, message, sessionId);
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(
            @RequestParam String subject,
            @RequestParam String tone,
            @RequestParam String message,
            @RequestParam String sessionId) {
        return chatService.stream(subject, tone, message, sessionId);
    }


}
