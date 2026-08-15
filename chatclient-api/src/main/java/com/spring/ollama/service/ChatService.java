package com.spring.ollama.service;

import reactor.core.publisher.Flux;

public interface ChatService {

//    String chat(String query);
    String chatTemplate(String query);

    Flux<String> streamChat(String query);
}
