package com.course.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record VipOrderCreateRequest(
        @NotBlank(message = "VIP套餐不能为空") String planType
) {
}
