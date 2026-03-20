package com.course.platform.util;

public final class RedisKeys {

    private RedisKeys() {
    }

    public static String token(String prefix, String token) {
        return prefix + token;
    }

    public static String permission(String prefix, Long userId) {
        return prefix + userId;
    }

    public static String courseDetail(Long courseId) {
        return "course:detail:" + courseId;
    }

    public static String hotCourseList() {
        return "course:hot:list";
    }
}
