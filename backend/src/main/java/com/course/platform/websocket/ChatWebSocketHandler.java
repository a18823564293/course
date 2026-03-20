package com.course.platform.websocket;

import com.course.platform.dto.ChatRequest;
import com.course.platform.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatWebSocketSessionManager sessionManager;
    private final AiService aiService;
    private final ObjectMapper objectMapper;

    public ChatWebSocketHandler(ChatWebSocketSessionManager sessionManager, AiService aiService, ObjectMapper objectMapper) {
        this.sessionManager = sessionManager;
        this.aiService = aiService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = getUserId(session);
        if (userId != null) {
            sessionManager.register(userId, session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long userId = getUserId(session);
        if (userId == null) {
            safeSend(session, Map.of("type", "error", "message", "unauthorized"));
            return;
        }

        JsonNode node = objectMapper.readTree(message.getPayload());
        JsonNode contentNode = node.get("content");
        if (contentNode == null || contentNode.asText().isBlank()) {
            safeSend(session, Map.of("type", "error", "message", "content is required"));
            return;
        }

        Long sessionId = null;
        JsonNode sessionNode = node.get("sessionId");
        if (sessionNode != null && !sessionNode.isNull()) {
            sessionId = sessionNode.asLong();
        }

        Map<String, Object> result = aiService.chat(userId, new ChatRequest(sessionId, contentNode.asText()));
        safeSend(session, Map.of(
                "type", "queued",
                "sessionId", result.get("sessionId"),
                "time", LocalDateTime.now().toString()
        ));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = getUserId(session);
        if (userId != null) {
            sessionManager.unregister(userId, session);
        }
    }

    private void safeSend(WebSocketSession session, Map<String, Object> payload) throws IOException {
        synchronized (session) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
        }
    }

    private Long getUserId(WebSocketSession session) {
        Object raw = session.getAttributes().get("userId");
        if (raw instanceof Long userId) {
            return userId;
        }
        return null;
    }
}
