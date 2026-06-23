package com.my.EduAgent.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {
    private final ChatClient chatClient;

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String subject, String tone, String message, String sessionId) {
        return chatClient.prompt()
                .system(sp -> sp
                        .param("subject", subject)
                        .param("tone", tone))
                .user(message)
                .advisors(advisor -> advisor
                        .param(ChatMemory.CONVERSATION_ID, sessionId))
                .call()
                .content();
    }

    public Flux<String> stream(String subject, String tone, String message, String sessionId) {
        return chatClient.prompt()
                .system(sp -> sp
                        .param("subject", subject)
                        .param("tone", tone))
                .user(message)
                .advisors(advisor -> advisor
                        .param(ChatMemory.CONVERSATION_ID, sessionId))
                .stream()
                .content();
    }
}
