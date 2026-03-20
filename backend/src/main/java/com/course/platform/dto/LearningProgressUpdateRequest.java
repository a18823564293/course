package com.course.platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LearningProgressUpdateRequest(
        @NotNull(message = "观看时长不能为空") @Min(value = 0, message = "观看时长不能小于0") Long watchedSeconds,
        @Min(value = 0, message = "总时长不能小于0") Long durationSeconds
) {
}
