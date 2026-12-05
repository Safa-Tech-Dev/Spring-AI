package com.dolphoai.yttranscriber.service;

import com.dolphoai.yttranscriber.config.AppProperties;
import com.dolphoai.yttranscriber.exception.AudioDownloadException;
import com.dolphoai.yttranscriber.exception.InvalidYoutubeUrlException;
import com.dolphoai.yttranscriber.util.TempFiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Downloads the audio track of a YouTube video by running yt-dlp.
 */
@Service
public class AudioDownloadService {

    private static final Logger log = LoggerFactory.getLogger(AudioDownloadService.class);

    private static final Pattern YOUTUBE_URL =
            Pattern.compile("^https://(www\\.|m\\.)?(youtube\\.com|youtu\\.be)/.+$");

    private final AppProperties props;

    public AudioDownloadService(AppProperties props) {
        this.props = props;
    }

    /** Downloads the audio into a fresh temp folder and returns the audio file path. */
    public Path download(String url) {
        if (url == null || !YOUTUBE_URL.matcher(url.trim()).matches()) {
            throw new InvalidYoutubeUrlException(
                    "Please enter a valid YouTube link (https://youtube.com/... or https://youtu.be/...)");
        }

        Path dir = createTempDir();
        try {
            return runYtDlp(url.trim(), dir);
        } catch (RuntimeException e) {
            TempFiles.deleteQuietly(dir);
            throw e;
        }
    }

    private Path runYtDlp(String url, Path dir) {
        Path logFile = dir.resolve("yt-dlp.log");
        List<String> command = List.of(
                props.ytdlp().command(),
                "-f", "bestaudio[ext=m4a]/bestaudio",
                "--no-playlist",
                "-o", dir.resolve("audio.%(ext)s").toString(),
                "--", url);

        log.info("Downloading audio for {}", url);
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(logFile.toFile())
                    .start();

            boolean finished = process.waitFor(props.ytdlp().timeoutMinutes(), TimeUnit.MINUTES);
            if (!finished) {
                process.destroyForcibly();
                throw new AudioDownloadException("Audio download timed out");
            }
            if (process.exitValue() != 0) {
                throw new AudioDownloadException("yt-dlp failed: " + tail(logFile));
            }

            try (Stream<Path> files = Files.list(dir)) {
                return files
                        .filter(f -> f.getFileName().toString().startsWith("audio."))
                        .findFirst()
                        .orElseThrow(() -> new AudioDownloadException("No audio file was produced"));
            }
        } catch (IOException e) {
            throw new AudioDownloadException("Could not run yt-dlp. Is it installed and on your PATH?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AudioDownloadException("Audio download was interrupted", e);
        }
    }

    private Path createTempDir() {
        try {
            return Files.createTempDirectory("dolphoai-audio-");
        } catch (IOException e) {
            throw new AudioDownloadException("Could not create a temporary folder", e);
        }
    }

    private String tail(Path file) {
        try {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            return text.length() > 600 ? text.substring(text.length() - 600) : text;
        } catch (IOException e) {
            return "(no log available)";
        }
    }
}
