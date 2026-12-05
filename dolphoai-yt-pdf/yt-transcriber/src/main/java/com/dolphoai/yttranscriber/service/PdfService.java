package com.dolphoai.yttranscriber.service;

import com.dolphoai.yttranscriber.exception.PdfGenerationException;
import com.dolphoai.yttranscriber.util.Errors;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Renders a Markdown document as a styled A4 PDF.
 * The PDF styling lives in src/main/resources/pdf/document.css.
 */
@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    /** The built-in PDF fonts can only draw characters from this character set. */
    private static final Charset WIN_1252 = Charset.forName("windows-1252");

    private final MarkdownService markdownService;
    private final String css;

    public PdfService(MarkdownService markdownService,
                      @Value("classpath:pdf/document.css") Resource cssFile) {
        this.markdownService = markdownService;
        try {
            this.css = cssFile.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read pdf/document.css", e);
        }
    }

    public byte[] toPdf(String markdown) {
        String html = markdownService.toHtml(toPdfSafeText(markdown));
        String xhtml = "<html xmlns=\"http://www.w3.org/1999/xhtml\"><head>"
                + "<meta charset=\"UTF-8\"/><style>" + css + "</style></head><body>"
                + html + "</body></html>";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtml, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            // Full stack trace goes to the server console; a readable summary goes to the UI
            log.error("PDF generation failed", e);
            throw new PdfGenerationException("Could not create the PDF: " + Errors.rootMessage(e), e);
        }
    }

    /**
     * Makes text safe for the PDF renderer: characters the standard PDF fonts cannot draw
     * (arrows, emoji, other scripts) are replaced, and characters that are illegal in XML are removed.
     */
    static String toPdfSafeText(String text) {
        if (text == null) {
            return "";
        }
        CharsetEncoder encoder = WIN_1252.newEncoder();
        StringBuilder out = new StringBuilder(text.length());
        text.codePoints().forEach(cp -> out.append(mapForPdf(cp, encoder)));
        return out.toString();
    }

    private static String mapForPdf(int cp, CharsetEncoder encoder) {
        switch (cp) {
            case 0x2192: return "->";
            case 0x2190: return "<-";
            case 0x21D2: return "=>";
            case 0x2265: return ">=";
            case 0x2264: return "<=";
            case 0x2260: return "!=";
            case 0x2248: return "~";
            case 0x2010:
            case 0x2011: return "-";
            case 0x2007:
            case 0x2008:
            case 0x2009:
            case 0x200A:
            case 0x202F: return " ";
            case 0x200B:
            case 0x200C:
            case 0x200D:
            case 0x2060:
            case 0xFE0F:
            case 0xFEFF: return "";
            default: break;
        }
        if (cp == '\t' || cp == '\n' || cp == '\r') {
            return String.valueOf((char) cp);
        }
        if (cp < 0x20) {
            return "";            // other control characters are illegal in XML
        }
        if (cp > 0xFFFF) {
            return "";            // emoji and other supplementary characters
        }
        return encoder.canEncode((char) cp) ? String.valueOf((char) cp) : "?";
    }
}
