package com.dolphoai.yttranscriber;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentGeneratorService {

    private static final int CHUNK_SIZE = 8000; // characters per chunk

    private static final String DOC_SYSTEM = """
            You are a professional technical writer. Convert the transcript of a video into a
            well-organized, professional document written in Markdown.

            Use exactly this structure:
            # Title (a clear, descriptive title)
            ## Executive Summary (3 to 5 sentences)
            ## Key Takeaways (bullet list)
            ## Detailed Notes (use ### subheadings per topic, with short paragraphs and bullet points)
            ## Action Items and Recommendations (only if the content contains any)
            ## Conclusion

            Rules:
            - Use only information from the transcript. Do not invent facts.
            - Remove filler words, repetition and false starts.
            - Write in the same language as the transcript.
            - Output only the Markdown document. No commentary and no code fences.
            """;

    private static final String NOTES_SYSTEM = """
            Extract concise, faithful bullet-point notes from this part of a video transcript.
            Keep all important facts, names, numbers, steps and conclusions.
            Output only bullet points.
            """;

    private final ChatClient chatClient;

    public DocumentGeneratorService(ChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    public String generateMarkdown(String transcript) {
        String source = transcript;

        List<String> chunks = chunk(transcript);
        if (chunks.size() > 1) {
            // Long video: summarize each part into notes first, then write the final document
            source = chunks.stream()
                    .map(c -> ask(NOTES_SYSTEM, c))
                    .collect(Collectors.joining("\n\n"));
        }
        return stripFences(ask(DOC_SYSTEM, source));
    }

    private String ask(String system, String text) {
        // Pass text as a parameter so braces in the transcript are not treated as template syntax
        return chatClient.prompt()
                .system(system)
                .user(u -> u.text("{content}").param("content", text))
                .call()
                .content();
    }

    private List<String> chunk(String text) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int end = Math.min(i + CHUNK_SIZE, text.length());
            if (end < text.length()) {
                int cut = text.lastIndexOf(". ", end);
                if (cut > i + CHUNK_SIZE / 2) {
                    end = cut + 1;
                }
            }
            out.add(text.substring(i, end).trim());
            i = end;
        }
        return out;
    }

    private String stripFences(String md) {
        if (md == null) return "";
        String s = md.trim();
        if (s.startsWith("```")) {
            s = s.replaceFirst("^```[a-zA-Z]*\\s*", "");
            s = s.replaceFirst("\\s*```$", "");
        }
        return s.trim();
    }
}
