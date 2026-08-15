package com.spring.ollama.aiconfig;

import com.spring.ollama.advisors.TokenPrintAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AiConfig {


//    @Bean(name = "ollamaChatClient")
//    public ChatClient ollamaChatModel(OllamaChatModel chatModel){
//
//        return ChatClient.builder(chatModel).build();
//    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder){

        return builder
                .defaultAdvisors(new TokenPrintAdvisor(), new SafeGuardAdvisor(List.of("games")))
                .defaultSystem("You are a helpful coding assistant. You are expert in coding.")
                .defaultOptions(OllamaChatOptions.builder()
                        .model("deepseek-r1:1.5b")
                        .temperature(0.3)
                        .build())
                .build();
    }
}
