package com.dolphoai.yttranscriber.dto;

/** Response of POST /api/document: the document as Markdown and as HTML for preview. */
public record DocumentResponse(String markdown, String html) {
}
