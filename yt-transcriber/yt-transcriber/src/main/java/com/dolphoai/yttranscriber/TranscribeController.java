package com.dolphoai.yttranscriber;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TranscribeController {

    public record UrlRequest(String url) {}
    public record TextRequest(String text) {}

    private final TranscriptionService transcriptionService;
    private final DocumentGeneratorService documentService;
    private final PdfService pdfService;

    public TranscribeController(TranscriptionService transcriptionService,
                                DocumentGeneratorService documentService,
                                PdfService pdfService) {
        this.transcriptionService = transcriptionService;
        this.documentService = documentService;
        this.pdfService = pdfService;
    }

    /** Step 1: YouTube URL -> transcript */
    @PostMapping("/transcribe")
    public ResponseEntity<?> transcribe(@RequestBody UrlRequest req) {
        try {
            String text = transcriptionService.transcribeYoutube(req.url());
            return ResponseEntity.ok(Map.of("transcript", text));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", String.valueOf(e.getMessage())));
        }
    }

    /** Step 2: transcript -> professional document (Markdown + HTML preview) */
    @PostMapping("/document")
    public ResponseEntity<?> document(@RequestBody TextRequest req) {
        try {
            if (req.text() == null || req.text().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Transcript is empty"));
            }
            String markdown = documentService.generateMarkdown(req.text());
            return ResponseEntity.ok(Map.of(
                    "markdown", markdown,
                    "html", pdfService.toHtmlBody(markdown)));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", String.valueOf(e.getMessage())));
        }
    }

    /** Step 3: Markdown -> downloadable PDF */
    @PostMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@RequestBody TextRequest req) throws Exception {
        byte[] pdf = pdfService.toPdf(req.text());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("video-document.pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
