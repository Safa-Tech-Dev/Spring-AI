package com.spring.ollama.service;

import com.spring.ollama.tools.SimpleDateTimeTool;
import com.spring.ollama.tools.WeatherTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.join.ConcatenationDocumentJoiner;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class ChatServiceImpl implements ChatService{

    private Logger logger = LoggerFactory.getLogger(ChatServiceImpl.class);
    private ChatClient chatClient;
    private WeatherTool weatherTool;

    @Value("classpath:/prompts/user-message.st")
    private Resource userMessage;
    @Value("classpath:/prompts/system-message.st")
    private Resource systemMessage;
    private VectorStore vectorStore;

//    public ChatServiceImpl() {
//    }
//
//    public ChatServiceImpl(ChatClient chatClient, VectorStore vectorStore){
//
//        this.vectorStore = vectorStore;
//        this.chatClient = chatClient;
//    }

    public ChatServiceImpl(ChatClient chatClient, WeatherTool weatherTool) {
        this.chatClient = chatClient;
        this.weatherTool = weatherTool;
    }

    @Override
    public String chatTemplate(String query, String userId){

        // Load data from Vector Db
        // No need to do give advisor manually
//        SearchRequest searchRequest = SearchRequest.builder()
//                .topK(5)
//                .similarityThreshold(0.3)
//                .query(query)
//                .build();
//
//        List<Document> documents = this.vectorStore.similaritySearch(searchRequest);
//        List<String> documentList = documents.stream().map(Document::getText).toList();
//        String contextData = String.join(", ", documentList);
//        logger.info("Retrieved Documents Count: {}", documents.size());
//        for (Document document : documents) {
//            logger.info("Retrieved Document: {}", document.getText());
//        }
//        logger.info("Context Data: {} ", contextData);


        RetrievalAugmentationAdvisor advisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever
                        .builder()
                        .vectorStore(vectorStore)
                        .topK(3)
                        .similarityThreshold(0.7)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder().allowEmptyContext(false).build())
                .build();

        return this.chatClient
                .prompt()
//                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, userId))
//                .system(system -> system
//                        .text(this.systemMessage)
//                        .param("documents", contextData))
//                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build()) // we can also do with below
//                .advisors(QuestionAnswerAdvisor.builder(vectorStore) // we can use RetrievalAugmentationAdvisor
//                        .searchRequest(SearchRequest.builder().topK(3).similarityThreshold(0.3).build())
//                        .build())
                .advisors(advisor)
                .user( user -> user
                        .text(this.userMessage)
                        .param("query", query))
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

    @Override
    public String getResponse(String userQuery) {


        RetrievalAugmentationAdvisor advisor = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(RewriteQueryTransformer.builder().chatClientBuilder(chatClient.mutate().clone()).build()
                                    ,TranslationQueryTransformer.builder().chatClientBuilder(chatClient.mutate().clone()).targetLanguage("english").build())
                .queryExpander(MultiQueryExpander.builder().chatClientBuilder(chatClient.mutate().clone()).numberOfQueries(3).build())
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).topK(3).similarityThreshold(0.7).build())
                .documentJoiner(new ConcatenationDocumentJoiner())
                .queryAugmenter(ContextualQueryAugmenter.builder().build())
                .build();

        return chatClient
                .prompt()
                .advisors(advisor)
                .user(userQuery)
                .call()
                .content();
    }

    // chat Model:: get response from LLM Model
    // chat client:: client for calling LLM model
    // tool description :: chatbot for Tool calling
    @Override
    public String chat(String q) {

        return chatClient
                .prompt()
                .tools(new SimpleDateTimeTool(), weatherTool)
                .user("Use the getCurrentDateTime tool to answer this: " + q)
                .call()
                .content();
    }
}
