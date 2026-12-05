package com.dolphoai.yttranscriber.service;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfServiceTest {

    private final PdfService service =
            new PdfService(new MarkdownService(), new ClassPathResource("pdf/document.css"));

    private void assertIsPdf(byte[] pdf) {
        assertTrue(pdf.length > 500, "PDF is unexpectedly small");
        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
    }

    @Test
    void createsPdfFromMarkdown() {
        assertIsPdf(service.toPdf("# Title\n\nHello **world**\n\n- one\n- two"));
    }

    @Test
    void handlesCharactersTheStandardFontsCannotDraw() {
        assertIsPdf(service.toPdf("# Test\n\nArrow \u2192 check \u2713 emoji \uD83D\uDE00 \u201Cquotes\u201D \u2014 dash"));
    }

    @Test
    void replacesUnsupportedCharacters() {
        assertEquals("a -> b", PdfService.toPdfSafeText("a \u2192 b"));
    }
}
