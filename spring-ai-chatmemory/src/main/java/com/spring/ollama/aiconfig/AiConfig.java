package com.spring.ollama.aiconfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
//import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
//import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.List;

@Configuration
public class AiConfig {


//    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository){
//
//        return MessageWindowChatMemory.builder()
//                .chatMemoryRepository(jdbcChatMemoryRepository)
//                .maxMessages(10) // will store 10 rows of max messages
//                .build();
//    }

//    public ChatMemory chatMemory(InMemoryChatMemoryRepository inMemoryChatMemoryRepository){
//
//        return MessageWindowChatMemory.builder()
//                        .maxMessages(10)
//                        .chatMemoryRepository(inMemoryChatMemoryRepository)
//                .build();
//    }
//    private Logger logger = LoggerFactory.getLogger(AiConfig.class);
//    @Bean(name = "ollamaChatClient")
//    public ChatClient ollamaChatModel(ChatClient.Builder builder, OllamaChatModel chatModel, ChatMemory chatMemory){
//
//        this.logger.info("chatMemoryImplementation Class "+chatMemory.getClass().getName());
//        MessageChatMemoryAdvisor messageChatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
//

//        return builder
//                .defaultAdvisors(messageChatMemoryAdvisor, new SimpleLoggerAdvisor(), new SafeGuardAdvisor(List.of("game")))
//                .defaultSystem("You are a helpful coding assistant, you an expert in coding")
//                .defaultOptions(OllamaChatOptions.builder()
//                        .model("deepseek-r1:1.5b")
//                        .temperature(0.0)
//                        .build())
//                .build();


//        return ChatClient.builder(chatModel).build();
//    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder){

        return builder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
    }

    @Bean
    public RestClient restClient(){

        return RestClient
                .builder()
                .baseUrl("http://api.weatherapi.com/v1")
                .build();
    }
}
