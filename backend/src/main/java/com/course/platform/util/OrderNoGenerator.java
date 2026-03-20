package com.course.platform.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoGenerator() {
    }

    public static String next() {
        return next("ORD");
    }

    public static String next(String prefix) {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        String safePrefix = (prefix == null || prefix.isBlank()) ? "ORD" : prefix.trim().toUpperCase();
        return safePrefix + LocalDateTime.now().format(FORMATTER) + suffix;
    }
}
