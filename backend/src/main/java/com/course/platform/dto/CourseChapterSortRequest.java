package com.course.platform.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CourseChapterSortRequest(
        @NotEmpty(message = "章节排序列表不能为空")
        List<Long> chapterIds
) {
}
