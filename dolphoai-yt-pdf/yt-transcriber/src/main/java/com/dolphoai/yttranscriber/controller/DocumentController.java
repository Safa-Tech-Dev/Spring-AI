package com.dolphoai.yttranscriber.controller;

import com.dolphoai.yttranscriber.dto.DocumentResponse;
import com.dolphoai.yttranscriber.dto.TextRequest;
import com.dolphoai.yttranscriber.service.DocumentGeneratorService;
import com.dolphoai.yttranscriber.service.MarkdownService;
import com.dolphoai.yttranscriber.service.PdfService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DocumentController {

    private static final String SAMPLE_MARKDOWN = """
            # DolphoAI PDF Test

            ## Executive Summary
            If you can read this, PDF generation is working on your machine.

            ## Key Takeaways
            - Headings, **bold text** and *italic text* render correctly
            - Special characters such as "quotes", dashes - and arrows -> are handled

            ## Conclusion
            > PDF generation is ready.
            """;

    private final DocumentGeneratorService documentService;
    private final MarkdownService markdownService;
    private final PdfService pdfService;

    public DocumentController(DocumentGeneratorService documentService,
                              MarkdownService markdownService,
                              PdfService pdfService) {
        this.documentService = documentService;
        this.markdownService = markdownService;
        this.pdfService = pdfService;
    }

    /** Transcript -> professional document (Markdown plus HTML preview) */
    @PostMapping("/document")
    public DocumentResponse document(@RequestBody TextRequest request) {
        requireText(request, "Transcript is empty");
        String markdown = documentService.generateMarkdown(request.text());
        return new DocumentResponse(markdown, markdownService.toHtml(markdown));
    }

    /** Markdown -> downloadable PDF */
    @PostMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@RequestBody TextRequest request) {
        requireText(request, "Document is empty");
        return pdfResponse(pdfService.toPdf(request.text()));
    }

    /** Diagnostic: open http://localhost:8080/api/pdf/sample to test PDF generation on its own. */
    @GetMapping("/pdf/sample")
    public ResponseEntity<byte[]> sample() {
        return pdfResponse(pdfService.toPdf(SAMPLE_MARKDOWN));
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("DolphoAI-document.pdf").build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    private void requireText(TextRequest request, String message) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
