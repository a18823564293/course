package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.platform.mapper.LoginLogMapper;
import com.course.platform.model.LoginLog;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LoginLogService {

    private final LoginLogMapper loginLogMapper;

    public LoginLogService(LoginLogMapper loginLogMapper) {
        this.loginLogMapper = loginLogMapper;
    }

    public void record(Long userId,
                       String username,
                       String role,
                       String action,
                       String ip,
                       String userAgent,
                       String message) {
        try {
            LoginLog log = new LoginLog();
            log.setUserId(userId);
            log.setUsername(username == null || username.isBlank() ? "unknown" : username.trim());
            log.setRole(role);
            log.setAction(action);
            log.setIp(limit(ip, 64));
            log.setUserAgent(limit(userAgent, 500));
            log.setMessage(limit(message, 255));
            log.setCreatedAt(LocalDateTime.now());
            loginLogMapper.insert(log);
        } catch (Exception ignored) {
            // Logging should never break the business flow.
        }
    }

    public Map<String, Object> queryAdmin(String username,
                                          String action,
                                          LocalDateTime startAt,
                                          LocalDateTime endAt,
                                          long page,
                                          long size) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.like(LoginLog::getUsername, username.trim());
        }
        if (action != null && !action.isBlank()) {
            wrapper.eq(LoginLog::getAction, action.trim());
        }
        if (startAt != null) {
            wrapper.ge(LoginLog::getCreatedAt, startAt);
        }
        if (endAt != null) {
            wrapper.le(LoginLog::getCreatedAt, endAt);
        }
        wrapper.orderByDesc(LoginLog::getId);
        return query(wrapper, page, size);
    }

    public Map<String, Object> queryByUser(Long userId, long page, long size) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<LoginLog>()
                .eq(LoginLog::getUserId, userId)
                .orderByDesc(LoginLog::getId);
        return query(wrapper, page, size);
    }

    private Map<String, Object> query(LambdaQueryWrapper<LoginLog> wrapper, long page, long size) {
        long safePage = page <= 0 ? 1 : page;
        long safeSize = Math.max(1, Math.min(size, 200));
        Page<LoginLog> pager = new Page<>(safePage, safeSize);
        Page<LoginLog> resultPage = loginLogMapper.selectPage(pager, wrapper);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("page", resultPage.getCurrent());
        result.put("size", resultPage.getSize());
        result.put("total", resultPage.getTotal());
        result.put("pages", resultPage.getPages());
        result.put("records", resultPage.getRecords());
        return result;
    }

    private String limit(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen);
    }
}
