package com.course.platform.controller;

import com.course.platform.audit.AuditIgnore;
import com.course.platform.common.ApiResponse;
import com.course.platform.context.RequestContext;
import com.course.platform.dto.LoginRequest;
import com.course.platform.dto.LoginResponse;
import com.course.platform.dto.RegisterRequest;
import com.course.platform.enums.RoleType;
import com.course.platform.exception.BizException;
import com.course.platform.model.User;
import com.course.platform.ratelimit.RateLimit;
import com.course.platform.security.RequireRole;
import com.course.platform.service.AuthService;
import com.course.platform.service.LoginLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final LoginLogService loginLogService;

    public AuthController(AuthService authService, LoginLogService loginLogService) {
        this.authService = authService;
        this.loginLogService = loginLogService;
    }

    @GetMapping("/ping")
    @AuditIgnore
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.success(Map.of("message", "course platform backend is running"));
    }

    @PostMapping("/auth/register")
    @AuditIgnore
    @RateLimit(key = "auth_register", maxRequests = 6, windowSeconds = 60)
    public ApiResponse<?> register(@RequestBody @Valid RegisterRequest request) {
        return ApiResponse.success("注册成功，请使用新账号登录", authService.registerStudent(
                request.username().trim(),
                request.password(),
                request.displayName().trim()
        ));
    }

    @PostMapping("/auth/login")
    @AuditIgnore
    @RateLimit(key = "auth_login", maxRequests = 8, windowSeconds = 60)
    public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request,
                                            HttpServletRequest httpServletRequest) {
        String ip = resolveClientIp(httpServletRequest);
        String userAgent = httpServletRequest.getHeader("User-Agent");

        try {
            LoginResponse response = authService.login(request.username(), request.password());
            loginLogService.record(
                    response.userId(),
                    request.username(),
                    response.role().name(),
                    "LOGIN_SUCCESS",
                    ip,
                    userAgent,
                    "登录成功"
            );
            return ApiResponse.success(response);
        } catch (BizException ex) {
            loginLogService.record(
                    null,
                    request.username(),
                    null,
                    "LOGIN_FAIL",
                    ip,
                    userAgent,
                    ex.getMessage()
            );
            throw ex;
        } catch (Exception ex) {
            loginLogService.record(
                    null,
                    request.username(),
                    null,
                    "LOGIN_FAIL",
                    ip,
                    userAgent,
                    "系统异常"
            );
            throw ex;
        }
    }

    @PostMapping("/auth/logout")
    @RequireRole({RoleType.SUPER_ADMIN, RoleType.AGENT, RoleType.STUDENT})
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization,
                                    HttpServletRequest httpServletRequest) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BizException(4010, "请先登录");
        }

        User user = RequestContext.getUser();
        loginLogService.record(
                user == null ? null : user.getId(),
                user == null ? "unknown" : user.getUsername(),
                user == null ? null : user.getRole().name(),
                "LOGOUT",
                resolveClientIp(httpServletRequest),
                httpServletRequest.getHeader("User-Agent"),
                "用户退出登录"
        );

        authService.logout(authorization.substring(7));
        return ApiResponse.success("已退出登录", null);
    }

    @GetMapping("/auth/me")
    @RequireRole({RoleType.SUPER_ADMIN, RoleType.AGENT, RoleType.STUDENT})
    public ApiResponse<Map<String, Object>> me() {
        User user = RequestContext.getUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getId());
        data.put("displayName", user.getDisplayName());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("permissions", authService.getPermissionNames(user.getId()));
        data.put("vipType", user.getVipType());
        data.put("vipExpireAt", user.getVipExpireAt());
        return ApiResponse.success(data);
    }

    @GetMapping("/auth/login-logs")
    @RequireRole({RoleType.SUPER_ADMIN, RoleType.AGENT, RoleType.STUDENT})
    public ApiResponse<?> myLoginLogs(@RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(loginLogService.queryByUser(RequestContext.getUserId(), page, size));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
