package com.course.platform.dto;

import com.course.platform.enums.PermissionCode;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record AssignPermissionRequest(
        @NotEmpty(message = "权限列表不能为空") Set<PermissionCode> permissionCodes
) {
}
