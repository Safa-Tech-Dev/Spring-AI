package com.dolphoai.yttranscriber.service;

import com.dolphoai.yttranscriber.config.AppProperties;
import com.dolphoai.yttranscriber.exception.InvalidYoutubeUrlException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AudioDownloadServiceTest {

    private final AudioDownloadService service = new AudioDownloadService(
            new AppProperties(new AppProperties.Ytdlp("yt-dlp", 1), new AppProperties.Document(8000)));

    @Test
    void rejectsNonYoutubeUrl() {
        assertThrows(InvalidYoutubeUrlException.class, () -> service.download("https://example.com/video"));
    }

    @Test
    void rejectsNullUrl() {
        assertThrows(InvalidYoutubeUrlException.class, () -> service.download(null));
    }
}
