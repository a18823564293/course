package com.course.platform.controller;

import com.course.platform.common.ApiResponse;
import com.course.platform.context.RequestContext;
import com.course.platform.dto.ChatRequest;
import com.course.platform.enums.RoleType;
import com.course.platform.ratelimit.RateLimit;
import com.course.platform.security.RequireRole;
import com.course.platform.service.AiService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequireRole(RoleType.STUDENT)
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    @RateLimit(key = "student_ai_chat", maxRequests = 30, windowSeconds = 60)
    public ApiResponse<?> chat(@RequestBody @Valid ChatRequest request) {
        return ApiResponse.success(aiService.chat(RequestContext.getUserId(), request));
    }

    @GetMapping("/sessions")
    public ApiResponse<?> sessions() {
        return ApiResponse.success(aiService.listSessions(RequestContext.getUserId()));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public ApiResponse<?> sessionMessages(@PathVariable Long sessionId) {
        return ApiResponse.success(aiService.listSessionMessages(RequestContext.getUserId(), sessionId));
    }

    @GetMapping("/ws-url")
    public ApiResponse<?> wsUrl() {
        return ApiResponse.success(Map.of("path", "/ws/chat", "tokenRequired", true));
    }
}
