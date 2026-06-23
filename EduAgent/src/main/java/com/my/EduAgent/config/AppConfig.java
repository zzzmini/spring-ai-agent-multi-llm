package com.my.EduAgent.config;

import com.my.EduAgent.advisor.SimpleLoggingAdvisor;
import com.my.EduAgent.tool.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class AppConfig {
    @Value("classpath:/prompts/system.st")
    private Resource systemPrompt;

    @Value("classpath:/prompts/rag-system.st")
    private Resource ragSystemPrompt;

    private final WeatherTools weatherTools;

    public AppConfig(WeatherTools weatherTools) {
        this.weatherTools = weatherTools;
    }

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder chatClientBuilder,
            VectorStore vectorStore) {
        ChatMemory chatMemory = MessageWindowChatMemory
                .builder()
                .maxMessages(10)
                .build();

        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();

        QuestionAnswerAdvisor ragAdvisor = QuestionAnswerAdvisor
                .builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .topK(3)
                        .similarityThreshold(0.7)
                        .build()
                ).build();


        return chatClientBuilder
                .defaultSystem(ragSystemPrompt)
                .defaultAdvisors(
                        new SimpleLoggingAdvisor(),
                        memoryAdvisor,
                        ragAdvisor
                )
                .defaultTools(weatherTools)
                .build();
    }
}
