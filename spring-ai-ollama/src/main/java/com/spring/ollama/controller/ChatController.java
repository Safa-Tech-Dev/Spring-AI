package com.spring.ollama.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ChatController {

//    private ChatClient chatClient;
    private ChatClient ollamaChatClient;

//    @Autowired // No need to autowired if single controller
//    public ChatController(ChatClient.Builder builder){
//
//        this.chatClient = builder.build();
//    }

//    public ChatController(OllamaChatModel ollamaChatModel){
//
//        this.ollamaChatClient = ChatClient.builder(ollamaChatModel).build();
//    }
    public ChatController(ChatClient ollamaChatClient){

        this.ollamaChatClient = ollamaChatClient;
    }


    @GetMapping("/chat")
    public ResponseEntity<String> chat(@RequestParam( value = "q") String query){

        String responseContent = this.ollamaChatClient.prompt(query).call().content();
        return ResponseEntity.ok(responseContent);
    }
}
