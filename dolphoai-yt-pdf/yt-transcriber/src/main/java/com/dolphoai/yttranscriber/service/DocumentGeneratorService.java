package com.dolphoai.yttranscriber.service;

import com.dolphoai.yttranscriber.config.AppProperties;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Uses the chat model to turn a transcript into a professional Markdown document.
 * Prompts live in src/main/resources/prompts/.
 */
@Service
public class DocumentGeneratorService {

    private final ChatClient chatClient;
    private final int chunkSize;
    private final String documentPrompt;
    private final String notesPrompt;

    public DocumentGeneratorService(ChatModel chatModel,
                                    AppProperties props,
                                    @Value("classpath:prompts/document-system.txt") Resource documentPromptFile,
                                    @Value("classpath:prompts/notes-system.txt") Resource notesPromptFile) {
        this.chatClient = ChatClient.create(chatModel);
        this.chunkSize = props.document().chunkSize();
        this.documentPrompt = read(documentPromptFile);
        this.notesPrompt = read(notesPromptFile);
    }

    public String generateMarkdown(String transcript) {
        String source = transcript;

        List<String> chunks = chunk(transcript);
        if (chunks.size() > 1) {
            // Long video: turn each part into notes first, then write the final document from the notes
            source = chunks.stream()
                    .map(part -> ask(notesPrompt, part))
                    .collect(Collectors.joining("\n\n"));
        }
        return clean(ask(documentPrompt, source));
    }

    private String ask(String system, String text) {
        // The text is passed as a parameter so braces in the transcript are not treated as template syntax.
        // "/no_think" turns off Qwen3 reasoning mode (other models simply ignore it).
        return chatClient.prompt()
                .system(system)
                .user(u -> u.text("{content}\n\n/no_think").param("content", text))
                .call()
                .content();
    }

    private List<String> chunk(String text) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int end = Math.min(i + chunkSize, text.length());
            if (end < text.length()) {
                int cut = text.lastIndexOf(". ", end);
                if (cut > i + chunkSize / 2) {
                    end = cut + 1;
                }
            }
            out.add(text.substring(i, end).trim());
            i = end;
        }
        return out;
    }

    /** Removes reasoning blocks and Markdown code fences the model may add around its answer. */
    private String clean(String markdown) {
        if (markdown == null) {
            return "";
        }
        String s = markdown.replaceAll("(?s)<think>.*?</think>", "").trim();
        if (s.startsWith("```")) {
            s = s.replaceFirst("^```[a-zA-Z]*\\s*", "");
            s = s.replaceFirst("\\s*```$", "");
        }
        return s.trim();
    }

    private static String read(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read prompt file: " + resource, e);
        }
    }
}
