package com.course.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TextResourceCreateRequest(
        @NotNull(message = "章节不能为空")
        Long chapterId,

        @NotBlank(message = "资源标题不能为空")
        @Size(max = 120, message = "资源标题长度不能超过120个字符")
        String title,

        @NotBlank(message = "文本内容不能为空")
        String textContent,

        @Size(max = 120, message = "文件名长度不能超过120个字符")
        String fileName,

        @Size(max = 20, message = "文本格式字段长度不能超过20个字符")
        String contentFormat
) {
}
