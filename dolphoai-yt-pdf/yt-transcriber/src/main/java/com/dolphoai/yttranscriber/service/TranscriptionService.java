package com.dolphoai.yttranscriber.service;

import com.dolphoai.yttranscriber.util.TempFiles;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

/**
 * Converts a YouTube video into a text transcript (download audio, then speech-to-text).
 */
@Service
public class TranscriptionService {

    private final AudioDownloadService audioDownloadService;
    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public TranscriptionService(AudioDownloadService audioDownloadService,
                                OpenAiAudioTranscriptionModel transcriptionModel) {
        this.audioDownloadService = audioDownloadService;
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribeYoutube(String url) {
        Path audio = audioDownloadService.download(url);
        try {
            var prompt = new AudioTranscriptionPrompt(new FileSystemResource(audio));
            return transcriptionModel.call(prompt).getResult().getOutput();
        } finally {
            TempFiles.deleteQuietly(audio.getParent());
        }
    }
}
