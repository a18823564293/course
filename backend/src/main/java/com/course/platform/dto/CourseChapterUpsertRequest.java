package com.course.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseChapterUpsertRequest(
        @NotBlank(message = "章节标题不能为空")
        @Size(max = 120, message = "章节标题长度不能超过120个字符")
        String title,
        Integer sortNo,
        @Size(max = 500, message = "章节说明长度不能超过500个字符")
        String description
) {
}
