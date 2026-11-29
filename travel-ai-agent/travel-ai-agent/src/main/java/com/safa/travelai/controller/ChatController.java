package com.safa.travelai.controller;

import com.safa.travelai.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {

    private static final String DEFAULT_CONVERSATION_ID = "default";

    private final ChatService chatService;

    /**
     * Renders the classic Thymeleaf chat user interface.
     * Accessible at root '/', '/chat', and '/chat-ui' when requested by a browser (Accept: text/html).
     */
    @GetMapping(value = {"/", "/chat", "/chat-ui"}, produces = MediaType.TEXT_HTML_VALUE)
    public String chatPage(Model model) {
        model.addAttribute("title", "The Grand Concierge");
        model.addAttribute("subtitle", "Classic Travel & Order Desk");
        return "chat";
    }

    /**
     * JSON POST API: /chat
     * Header: Conversation-Id (optional, defaults to "default")
     * Request body: {"message": "..."}
     * Response: {"response": "...", "conversationId": "..."}
     */
    @PostMapping(value = "/chat", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, String>> chatJson(
            @RequestHeader(value = "Conversation-Id", required = false) String conversationId,
            @RequestBody(required = false) Map<String, String> payload) {
        String message = payload != null ? payload.getOrDefault("message", "") : "";
        if (message == null || message.trim().isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Message cannot be empty");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        String resolvedConversationId = resolveConversationId(conversationId);
        try {
            String response = chatService.chat(message.trim(), resolvedConversationId);
            Map<String, String> res = new HashMap<>();
            res.put("response", response != null ? response : "No response received.");
            res.put("conversationId", resolvedConversationId);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            log.error("Failed to process JSON chat for conversationId={}", resolvedConversationId, e);
            Map<String, String> err = new HashMap<>();
            err.put("error", "Failed to process chat: " + buildErrorDetail(e));
            return ResponseEntity.internalServerError().body(err);
        }
    }

    /**
     * Plain Text POST API: /chat
     * Header: Conversation-Id (optional, defaults to "default")
     * Request body: raw message string
     * Response: response string
     */
    @PostMapping(value = "/chat", consumes = {MediaType.TEXT_PLAIN_VALUE, MediaType.ALL_VALUE}, produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public ResponseEntity<String> chatTextPost(
            @RequestHeader(value = "Conversation-Id", required = false) String conversationId,
            @RequestBody(required = false) String message) {
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Message cannot be empty");
        }
        String resolvedConversationId = resolveConversationId(conversationId);
        try {
            String response = chatService.chat(message.trim(), resolvedConversationId);
            return ResponseEntity.ok(response != null ? response : "");
        } catch (Exception e) {
            log.error("Failed to process text chat for conversationId={}", resolvedConversationId, e);
            return ResponseEntity.internalServerError().body("Error: " + buildErrorDetail(e));
        }
    }

    /**
     * GET API: /chat
     * Supports Conversation-Id header and query param (?message=...) or request body.
     */
    @GetMapping(value = "/chat", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_PLAIN_VALUE})
    @ResponseBody
    public ResponseEntity<?> chatGet(
            @RequestHeader(value = "Conversation-Id", required = false) String conversationId,
            @RequestParam(value = "message", required = false) String paramMessage,
            @RequestBody(required = false) String bodyMessage,
            @RequestHeader(value = HttpHeaders.ACCEPT, required = false) String acceptHeader) {

        String query = (paramMessage != null && !paramMessage.trim().isEmpty()) ? paramMessage.trim() :
                (bodyMessage != null ? bodyMessage.trim() : null);

        if (query == null || query.isEmpty()) {
            return ResponseEntity.badRequest().body("Message is required (via ?message= or request body)");
        }

        String resolvedConversationId = resolveConversationId(conversationId);
        try {
            String reply = chatService.chat(query, resolvedConversationId);
            if (acceptHeader != null && acceptHeader.contains(MediaType.APPLICATION_JSON_VALUE)) {
                Map<String, String> res = new HashMap<>();
                res.put("response", reply != null ? reply : "");
                res.put("conversationId", resolvedConversationId);
                return ResponseEntity.ok(res);
            }
            return ResponseEntity.ok(reply != null ? reply : "");
        } catch (Exception e) {
            log.error("Failed to process GET chat for conversationId={}", resolvedConversationId, e);
            return ResponseEntity.internalServerError().body("Error: " + buildErrorDetail(e));
        }
    }

    private String resolveConversationId(String conversationId) {
        return (conversationId != null && !conversationId.trim().isEmpty())
                ? conversationId.trim()
                : DEFAULT_CONVERSATION_ID;
    }

    private String buildErrorDetail(Exception e) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String topMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        if (root != e) {
            String rootMsg = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
            if (!topMsg.contains(rootMsg)) {
                return topMsg + " (" + root.getClass().getSimpleName() + ": " + rootMsg + ")";
            }
        }
        return topMsg;
    }
}
