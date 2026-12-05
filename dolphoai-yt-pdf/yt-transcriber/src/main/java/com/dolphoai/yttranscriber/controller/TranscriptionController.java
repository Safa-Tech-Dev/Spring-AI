package com.dolphoai.yttranscriber.controller;

import com.dolphoai.yttranscriber.dto.TranscriptResponse;
import com.dolphoai.yttranscriber.dto.UrlRequest;
import com.dolphoai.yttranscriber.service.TranscriptionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TranscriptionController {

    private final TranscriptionService transcriptionService;

    public TranscriptionController(TranscriptionService transcriptionService) {
        this.transcriptionService = transcriptionService;
    }

    /** YouTube URL -> transcript */
    @PostMapping("/transcribe")
    public TranscriptResponse transcribe(@RequestBody UrlRequest request) {
        return new TranscriptResponse(transcriptionService.transcribeYoutube(request.url()));
    }
}
