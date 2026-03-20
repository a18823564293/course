package com.course.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        Long sessionId,
        @NotBlank(message = "消息不能为空") String content
) {
}
