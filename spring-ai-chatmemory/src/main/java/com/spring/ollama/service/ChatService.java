package com.spring.ollama.service;

import reactor.core.publisher.Flux;

import java.util.List;

public interface ChatService {

    String chatTemplate(String query, String userId);
    Flux<String> streamChat(String query);
    void saveData(List<String> list);
    String getResponse(String userQuery);
    String chat(String q);
}
