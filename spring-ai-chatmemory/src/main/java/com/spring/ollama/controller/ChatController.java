package com.spring.ollama.controller;

import com.spring.ollama.service.ChatService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ChatController {

    private ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

//    @GetMapping("/chat")
//    public ResponseEntity<String> chat(@RequestParam( value = "q") String query, @RequestHeader("userId") String userId){
//
//        return ResponseEntity.ok(chatService.chatTemplate(query, userId));
//
//    }
//    @GetMapping("/chat")
//    public ResponseEntity<String> chat(@RequestParam( value = "q") String userQuery){
//
//        return ResponseEntity.ok(chatService.getResponse(userQuery));
//
//    }
    @GetMapping("/chat")
    public ResponseEntity<String> chat(@RequestParam( value = "q") String userQuery){

        return ResponseEntity.ok(chatService.chat(userQuery));

    }
}
