package com.dolphoai.yttranscriber.dto;

/** Request body containing plain text (a transcript, or Markdown for the PDF). */
public record TextRequest(String text) {
}
