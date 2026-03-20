package com.course.platform.dto;

import com.course.platform.enums.RoleType;

import java.time.LocalDateTime;
import java.util.Set;

public record LoginResponse(
        String token,
        Long userId,
        String displayName,
        RoleType role,
        Set<String> permissions,
        String vipType,
        LocalDateTime vipExpireAt
) {
}
