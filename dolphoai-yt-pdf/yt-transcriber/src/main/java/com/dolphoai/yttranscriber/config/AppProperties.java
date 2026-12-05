package com.dolphoai.yttranscriber.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Typed application settings, bound from the "dolphoai.*" keys in application.properties.
 */
@ConfigurationProperties(prefix = "dolphoai")
public record AppProperties(@DefaultValue Ytdlp ytdlp, @DefaultValue Document document) {

    /** Settings for the yt-dlp audio downloader. */
    public record Ytdlp(@DefaultValue("yt-dlp") String command,
                        @DefaultValue("30") int timeoutMinutes) {
    }

    /** Settings for document generation. */
    public record Document(@DefaultValue("8000") int chunkSize) {
    }
}
