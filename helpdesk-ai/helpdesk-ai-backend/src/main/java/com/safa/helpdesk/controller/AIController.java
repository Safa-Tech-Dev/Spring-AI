package com.safa.helpdesk.controller;

import com.safa.helpdesk.services.AIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/helpdesk")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping(value = "/chat")
    public ResponseEntity<String> getResponse(@RequestBody String query, @RequestHeader String conversationId){

        return ResponseEntity.ok(aiService.getResponseFromAssistant(query, conversationId));
    }
    @PostMapping(value = "/stream")
    public Flux<String> streamResponse(@RequestBody String query, @RequestHeader String conversationId){

        return aiService.streamResponseFromAssistant(query,conversationId);
    }
}
