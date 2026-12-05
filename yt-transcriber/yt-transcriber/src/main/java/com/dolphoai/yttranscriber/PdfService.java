package com.dolphoai.yttranscriber;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfService {

    private static final Parser PARSER = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .build();

    private static final String CSS = """
            @page {
              size: A4;
              margin: 2.2cm 2cm 2.2cm 2cm;
              @bottom-center { content: "Page " counter(page); font-size: 9pt; color: #777777; }
            }
            body { font-family: Helvetica, sans-serif; font-size: 11pt; line-height: 1.55; color: #1f2937; }
            h1 { font-size: 24pt; color: #1e3a8a; border-bottom: 3px solid #2563eb; padding-bottom: 8px; margin: 0 0 18px 0; }
            h2 { font-size: 15pt; color: #1e40af; border-bottom: 1px solid #cbd5e1; padding-bottom: 4px; margin: 26px 0 10px 0; }
            h3 { font-size: 12.5pt; color: #334155; margin: 18px 0 6px 0; }
            p { margin: 0 0 9px 0; text-align: justify; }
            ul, ol { margin: 0 0 10px 0; padding-left: 22px; }
            li { margin-bottom: 4px; }
            strong { color: #111827; }
            blockquote { margin: 10px 0; padding: 6px 14px; border-left: 4px solid #93c5fd; background: #f1f5f9; color: #475569; }
            code { font-family: Courier, monospace; background: #f1f5f9; padding: 1px 4px; }
            """;

    public String toHtmlBody(String markdown) {
        return RENDERER.render(PARSER.parse(markdown == null ? "" : markdown));
    }

    public byte[] toPdf(String markdown) throws IOException {
        String xhtml = "<html xmlns=\"http://www.w3.org/1999/xhtml\"><head>"
                + "<meta charset=\"UTF-8\"/><style>" + CSS + "</style></head><body>"
                + toHtmlBody(markdown) + "</body></html>";

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtml, null);
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        }
    }
}
