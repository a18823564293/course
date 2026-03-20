package com.course.platform.audit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.course.platform.mapper.AuditLogMapper;
import com.course.platform.model.AuditLog;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;

    public AuditLogService(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    public void saveQuietly(AuditLog log) {
        try {
            auditLogMapper.insert(log);
        } catch (Exception ignored) {
            // Keep business request unaffected even if audit persistence fails.
        }
    }

    public Map<String, Object> queryLogs(String username,
                                         String path,
                                         Boolean success,
                                         LocalDateTime startAt,
                                         LocalDateTime endAt,
                                         long page,
                                         long size) {
        long safePage = page <= 0 ? 1 : page;
        long safeSize = Math.max(1, Math.min(size, 200));

        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.like(AuditLog::getUsername, username.trim());
        }
        if (path != null && !path.isBlank()) {
            wrapper.like(AuditLog::getPath, path.trim());
        }
        if (success != null) {
            wrapper.eq(AuditLog::isSuccess, success);
        }
        if (startAt != null) {
            wrapper.ge(AuditLog::getCreatedAt, startAt);
        }
        if (endAt != null) {
            wrapper.le(AuditLog::getCreatedAt, endAt);
        }
        wrapper.orderByDesc(AuditLog::getId);

        Page<AuditLog> pager = new Page<>(safePage, safeSize);
        Page<AuditLog> resultPage = auditLogMapper.selectPage(pager, wrapper);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("page", resultPage.getCurrent());
        result.put("size", resultPage.getSize());
        result.put("total", resultPage.getTotal());
        result.put("pages", resultPage.getPages());
        result.put("records", resultPage.getRecords());
        return result;
    }
}
