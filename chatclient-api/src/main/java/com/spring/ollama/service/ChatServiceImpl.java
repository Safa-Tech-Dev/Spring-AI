package com.spring.ollama.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.ChatPromptTemplate;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import org.springframework.ai.vectorstore.VectorStore;
import java.util.List;
import java.util.Map;

@Service
public class ChatServiceImpl implements ChatService{

    private ChatClient chatClient;

    @Value("classpath:/prompts/user-message.st")
    private Resource userMessage;
    @Value("classpath:/prompts/system-message.st")
    private Resource systemMessage;

    private VectorStore vectorStore;

//    public ChatServiceImpl(){
//
//    }
////    public ChatServiceImpl(ChatClient.Builder builder) {
//        this.chatClient = builder.build();
//    }
    public ChatServiceImpl(ChatClient chatClient, VectorStore vectorStore){

        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

//    @Override
//    public String chat(String query) {

//        String prompt = "Tell me about Virat Kohli";

//        Prompt prompt1 = new Prompt(query);

//        String content = chatClient
//                .prompt(prompt1)
//                .call()
//                .content();

//        ChatResponseMetadata metadata = chatClient
//                .prompt(prompt1)
//                .call()
//                .chatResponse()
//                .getMetadata();
//        List<Tut> tutorial = chatClient
//                .prompt(prompt1)
//                .call()
//                .entity(new ParameterizedTypeReference<List<Tut>>() {
//                });

//        String queryStr = "As an expert in coding and programing, Always write program in JAVA. Now reply for this question: {query}";
//        String tutorial = chatClient
//                .prompt()
//                .user(u -> u.text(queryStr).param("query", query))
//                .call()
//                .content();
//        System.out.println(text);
        // Call the LLM for the response
//        String content = chatClient
//                .prompt()
//                .user(prompt)
//                .system("As an expert in Cricket")
//                .call()
//                .content();
//        return tutorial;
//        return null;
//    }

    public String chatTemplate(String query){
//
//        // create prompt Template
//        PromptTemplate promptTemplate = PromptTemplate.builder().template("What is {techName}? Tell me also about {exampleName}").build();
//
//        // render the template
//        String renderedMessage = promptTemplate.render(Map.of(
//                "techName", "Sprin",
//                "exampleName", "Spring exception"
//        ));
//
//        Prompt prompt = new Prompt(renderedMessage);
//
//        return this.chatClient.prompt(prompt).call().content();

//        SystemPromptTemplate systemPromptTemplate = SystemPromptTemplate.builder()
//                .template("You are helpful coding assistant, you are expert in coding")
//                .build();
//
//        Message systemMessage = systemPromptTemplate.createMessage();
////         create prompt Template
//        PromptTemplate userPromptTemplate = PromptTemplate.builder().template("What is {techName}? Tell me also about {exampleName}").build();
//
//        // render the template
//        Message userMessage = userPromptTemplate.createMessage(Map.of(
//                "techName", "Spring",
//                "exampleName", "Spring exception"
//        ));
//
//        Prompt prompt = new Prompt(systemMessage, userMessage);

        return this.chatClient.prompt()
                .system(system -> system.text(this.systemMessage))
                .user( user -> user
                        .text(this.userMessage)
                        .param("concept", query))
                .call().content();
    }

    @Override
    public Flux<String> streamChat(String query) {
        return chatClient
                .prompt()
                .system(system -> system.text(this.systemMessage))
                .user(user -> user.text(this.userMessage).param("concept", query))
                .stream()
                .content();
    }

    @Override
    public void saveData(List<String> list) {

        List<Document> documentList = list.stream().map(Document::new).toList();
        this.vectorStore.add(documentList);

    }
}
