package com.course.platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RateLimitRuleRequest(
        @NotBlank(message = "规则Key不能为空") String ruleKey,
        @Min(value = 1, message = "最大请求数必须大于0") long maxRequests,
        @Min(value = 1, message = "时间窗口必须大于0") long windowSeconds,
        boolean enabled
) {
}
