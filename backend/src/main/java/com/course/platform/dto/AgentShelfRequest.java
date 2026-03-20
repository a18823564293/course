package com.course.platform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AgentShelfRequest(
        @NotNull(message = "课程ID不能为空") Long courseId,
        @NotNull(message = "渠道售价不能为空") @DecimalMin(value = "0.0", inclusive = false, message = "售价必须大于0") BigDecimal salePrice,
        boolean enabled
) {
}
