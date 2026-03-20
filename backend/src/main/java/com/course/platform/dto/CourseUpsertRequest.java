package com.course.platform.dto;

import com.course.platform.enums.CourseStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CourseUpsertRequest(
        @NotBlank(message = "课程名称不能为空")
        String name,
        Long categoryId,
        String category,
        @NotBlank(message = "课程简介不能为空")
        String description,
        @NotNull(message = "课程价格不能为空")
        @DecimalMin(value = "0.0", inclusive = false, message = "课程价格必须大于0")
        BigDecimal basePrice,
        CourseStatus status
) {
}
