package com.my.EduAgent.advisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

public class SimpleLoggingAdvisor implements CallAdvisor {
    private static final Logger log = LoggerFactory.getLogger(SimpleLoggingAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        // 전처리 (LLM 호출 전)
        log.info("[Before] 사용자 입력: {}",
                request.prompt().getUserMessage().getText());

        // LLM 호출
        ChatClientResponse response = chain.nextCall(request);

        // 후처리 (LLM 응답 후)
        log.info("[After] AI 응답: {}",
                response.chatResponse().getResult().getOutput().getText());

        return response;
    }

    @Override
    public String getName() {
        return "SimpleLoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
