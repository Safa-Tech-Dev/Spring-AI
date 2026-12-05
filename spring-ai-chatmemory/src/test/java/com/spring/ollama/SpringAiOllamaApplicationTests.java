package com.spring.ollama;

import com.spring.ollama.helper.Helper;
import com.spring.ollama.service.ChatService;
import com.spring.ollama.service.DataLoader;
import com.spring.ollama.service.DataTransformer;
import com.spring.ollama.tools.WeatherTool;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.logging.Handler;

@SpringBootTest
class SpringAiOllamaApplicationTests {

    @Autowired
    private DataLoader dataLoader;

    @Autowired
    private DataTransformer dataTransformer;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private WeatherTool weatherTool;

//    @Autowired
//    private ChatService chatService;
//	@Test
//	void contextLoads() {
//	}

    @Test
    void testDataLoader(){

        List<Document> documents = dataLoader.loadDocumentFromJson();
        System.out.println(documents.size());
        documents.forEach(item -> {

            System.out.println(item);
        });
    }
    @Test
    void testPdfDataLoader(){

        List<Document> documents = dataLoader.loadDocumentFromPdf();
        System.out.println(documents.size());
        documents.forEach(item -> {

            System.out.println(item);
            System.out.println("--------------------------------");
        });

        System.out.println("Read documents Completed...");
        System.out.println("Now Transforming the data...");
        List<Document> transformedData = dataTransformer.transform(documents);
        System.out.println(transformedData.size());

        System.out.println("Transformed completed.");
        System.out.println("Now going to save to vector db.");

        vectorStore.add(transformedData);
        System.out.println("Data saved to vector db...");
    }

    @Test
    void getWeatherTest(){

        String bangaloreIndiaWeatherResponse = weatherTool.getWeather("Bangalore India");
        System.out.println(bangaloreIndiaWeatherResponse);
    }


//    @Test
//    void saveDataToVectorDatabase(){
//
//        System.out.println("saving data to Vector DB");
//        chatService.saveData(Helper.getData());
//        System.out.println("saved data successfully to Vector DB");
//    }

}
