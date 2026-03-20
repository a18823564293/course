package com.course.platform.audit;

import com.course.platform.context.RequestContext;
import com.course.platform.model.AuditLog;
import com.course.platform.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Aspect
@Component
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public AuditAspect(AuditLogService auditLogService, ObjectMapper objectMapper) {
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @Around("within(com.course.platform.controller..*) && execution(* *(..))")
    public Object aroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        if (method.isAnnotationPresent(AuditIgnore.class)
                || method.getDeclaringClass().isAnnotationPresent(AuditIgnore.class)) {
            return joinPoint.proceed();
        }

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();
        long begin = System.currentTimeMillis();
        boolean success = true;
        String errorMessage = null;

        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            success = false;
            errorMessage = ex.getMessage();
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - begin;
            AuditLog log = new AuditLog();
            User user = RequestContext.getUser();
            if (user != null) {
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
                log.setRole(user.getRole().name());
            }
            log.setAction(method.getDeclaringClass().getSimpleName() + "#" + method.getName());
            log.setHttpMethod(request.getMethod());
            log.setPath(request.getRequestURI());
            log.setQueryString(limit(request.getQueryString(), 500));
            log.setRequestBody(limit(maskSensitive(serializeRequestArgs(method, joinPoint.getArgs())), 4000));
            log.setIp(request.getRemoteAddr());
            log.setSuccess(success);
            log.setErrorMessage(limit(errorMessage, 500));
            log.setDurationMs(duration);
            log.setCreatedAt(LocalDateTime.now());
            auditLogService.saveQuietly(log);
        }
    }

    private String serializeRequestArgs(Method method, Object[] args) {
        Annotation[][] annotationMatrix = method.getParameterAnnotations();
        List<Object> requestBodies = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg == null) {
                continue;
            }
            if (arg instanceof BindingResult || arg instanceof MultipartFile || arg instanceof HttpServletRequest) {
                continue;
            }

            boolean annotatedRequestBody = false;
            for (Annotation annotation : annotationMatrix[i]) {
                if (annotation.annotationType() == RequestBody.class) {
                    annotatedRequestBody = true;
                    break;
                }
            }

            if (annotatedRequestBody) {
                requestBodies.add(arg);
            }
        }

        if (requestBodies.isEmpty()) {
            return null;
        }

        try {
            if (requestBodies.size() == 1) {
                return objectMapper.writeValueAsString(requestBodies.get(0));
            }
            return objectMapper.writeValueAsString(requestBodies);
        } catch (Exception ex) {
            return "{\"serializationError\":\"failed\"}";
        }
    }

    private String maskSensitive(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }
        return text
                .replaceAll("(?i)\\\"password\\\"\\s*:\\s*\\\"[^\\\"]*\\\"", "\"password\":\"***\"")
                .replaceAll("(?i)\\\"callbackToken\\\"\\s*:\\s*\\\"[^\\\"]*\\\"", "\"callbackToken\":\"***\"")
                .replaceAll("(?i)\\\"signature\\\"\\s*:\\s*\\\"[^\\\"]*\\\"", "\"signature\":\"***\"");
    }

    private String limit(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
