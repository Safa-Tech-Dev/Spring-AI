package com.safa.monitoring.service;

import com.safa.monitoring.dto.AiResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public AiResponse askAi(String query){

        String responseFromAi = chatClient.prompt(query).call().content();
        return new AiResponse(responseFromAi, true);
    }
}
