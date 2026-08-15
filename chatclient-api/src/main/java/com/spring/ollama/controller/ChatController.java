package com.spring.ollama.controller;

import com.spring.ollama.entity.Tut;
import com.spring.ollama.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping
public class ChatController {

//    private ChatClient chatClient;
//    private ChatClient chatClient;
//    private ChatClient ollamaChatClient;
    private ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    //
//    public ChatController(ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder.build();
//    }


//    @Autowired // No need to autowired if single controller
//    public ChatController(ChatClient.Builder builder){
//
//        this.chatClient = builder.build();
//    }

//    public ChatController(OllamaChatModel ollamaChatModel){
//
//        this.ollamaChatClient = ChatClient.builder(ollamaChatModel).build();
//    }
//    public ChatController(ChatClient ollamaChatClient){
//
//        this.ollamaChatClient = ollamaChatClient;
//    }


    @GetMapping("/chat")
    public ResponseEntity<String> chat(@RequestParam( value = "q", required = true) String query){


        return ResponseEntity.ok(chatService.chatTemplate(query));
    }

    @GetMapping("/stream-chat")
    public ResponseEntity<Flux<String>> streamChat(@RequestParam("q") String query){

        return ResponseEntity.ok(this.chatService.streamChat(query));
    }
}
