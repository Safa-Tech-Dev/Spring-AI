package com.dolphoai.yttranscriber;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Component
public class YoutubeAudioDownloader {

    private static final Pattern YT_URL =
            Pattern.compile("^https://(www\\.|m\\.)?(youtube\\.com|youtu\\.be)/.+$");

    /** Downloads best audio into a fresh temp dir and returns the file path. */
    public Path download(String url) throws IOException, InterruptedException {
        if (url == null || !YT_URL.matcher(url).matches()) {
            throw new IllegalArgumentException("Not a valid YouTube URL");
        }

        Path dir = Files.createTempDirectory("yt-audio-");
        List<String> cmd = List.of(
                "yt-dlp",
                "-f", "bestaudio[ext=m4a]/bestaudio",
                "--no-playlist",
                "-o", dir.resolve("audio.%(ext)s").toString(),
                "--", url);

        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String log = new String(p.getInputStream().readAllBytes());
        if (!p.waitFor(30, TimeUnit.MINUTES) || p.exitValue() != 0) {
            throw new IOException("yt-dlp failed: " + log);
        }

        try (Stream<Path> files = Files.list(dir)) {
            return files.findFirst()
                    .orElseThrow(() -> new IOException("No audio file produced"));
        }
    }
}
