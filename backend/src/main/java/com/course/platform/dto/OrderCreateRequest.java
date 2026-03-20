package com.course.platform.dto;

import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(
        @NotNull(message = "渠道课程ID不能为空") Long agentCourseId
) {
}
