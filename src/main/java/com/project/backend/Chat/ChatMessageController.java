package com.project.backend.Chat;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ChatMessageController — REST endpoints for the global community chat room.
 *
 * Base URL: /api/v3/chat
 *
 * All endpoints require a valid JWT (enforced by JwtAuthenticationFilter).
 * This is a single global chat room — no room/repo segmentation.
 */
@RestController
@RequestMapping("/api/v3/chat")
public class ChatMessageController {

    private final ChatMessageService chatMessageService;

    public ChatMessageController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    /**
     * POST /api/v3/chat
     * Post a new message to the global chat room.
     * Requires: valid JWT
     */
    @PostMapping
    public ResponseEntity<ChatMessageResponse> postMessage(
            @Valid @RequestBody CreateChatMessageRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(chatMessageService.postMessage(body, authentication));
    }

    /**
     * GET /api/v3/chat
     * Retrieve the last 100 messages (oldest first) from the global chat room.
     * Requires: valid JWT
     */
    @GetMapping
    public ResponseEntity<List<ChatMessageResponse>> getMessages() {
        return ResponseEntity.ok(chatMessageService.getMessages());
    }
}
