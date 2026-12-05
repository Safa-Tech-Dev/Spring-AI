package com.dolphoai.yttranscriber.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownServiceTest {

    private final MarkdownService service = new MarkdownService();

    @Test
    void rendersHeadings() {
        assertTrue(service.toHtml("# Title").contains("<h1>Title</h1>"));
    }

    @Test
    void escapesRawHtml() {
        String html = service.toHtml("<script>alert(1)</script>");
        assertFalse(html.contains("<script>"));
    }
}
