package com.dolphoai.yttranscriber;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

@Service
public class TranscriptionService {

    private final YoutubeAudioDownloader downloader;
    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public TranscriptionService(YoutubeAudioDownloader downloader,
                                OpenAiAudioTranscriptionModel transcriptionModel) {
        this.downloader = downloader;
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribeYoutube(String url) throws IOException, InterruptedException {
        Path audio = downloader.download(url);
        try {
            var prompt = new AudioTranscriptionPrompt(new FileSystemResource(audio));
            return transcriptionModel.call(prompt).getResult().getOutput();
        } finally {
            cleanup(audio.getParent());
        }
    }

    private void cleanup(Path dir) {
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException ignored) {
        }
    }
}
