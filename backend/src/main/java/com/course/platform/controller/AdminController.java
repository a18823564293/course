package com.course.platform.controller;

import com.course.platform.audit.AuditLogService;
import com.course.platform.common.ApiResponse;
import com.course.platform.context.RequestContext;
import com.course.platform.dto.AssignPermissionRequest;
import com.course.platform.dto.CourseCategoryUpsertRequest;
import com.course.platform.dto.CourseChapterSortRequest;
import com.course.platform.dto.CourseChapterUpsertRequest;
import com.course.platform.dto.CourseUpsertRequest;
import com.course.platform.dto.RateLimitRuleRequest;
import com.course.platform.dto.TextResourceCreateRequest;
import com.course.platform.enums.CourseStatus;
import com.course.platform.enums.RoleType;
import com.course.platform.ratelimit.RateLimitRuleCatalogService;
import com.course.platform.ratelimit.RateLimitService;
import com.course.platform.security.RequireRole;
import com.course.platform.service.AuthService;
import com.course.platform.service.CourseResourceService;
import com.course.platform.service.CourseService;
import com.course.platform.service.DashboardService;
import com.course.platform.service.LoginLogService;
import com.course.platform.service.OrderService;
import com.course.platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final AuthService authService;
    private final CourseService courseService;
    private final DashboardService dashboardService;
    private final OrderService orderService;
    private final AuditLogService auditLogService;
    private final LoginLogService loginLogService;
    private final RateLimitService rateLimitService;
    private final RateLimitRuleCatalogService rateLimitRuleCatalogService;
    private final CourseResourceService courseResourceService;

    public AdminController(UserService userService,
                           AuthService authService,
                           CourseService courseService,
                           DashboardService dashboardService,
                           OrderService orderService,
                           AuditLogService auditLogService,
                           LoginLogService loginLogService,
                           RateLimitService rateLimitService,
                           RateLimitRuleCatalogService rateLimitRuleCatalogService,
                           CourseResourceService courseResourceService) {
        this.userService = userService;
        this.authService = authService;
        this.courseService = courseService;
        this.dashboardService = dashboardService;
        this.orderService = orderService;
        this.auditLogService = auditLogService;
        this.loginLogService = loginLogService;
        this.rateLimitService = rateLimitService;
        this.rateLimitRuleCatalogService = rateLimitRuleCatalogService;
        this.courseResourceService = courseResourceService;
    }

    @GetMapping("/agents")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<List<Map<String, Object>>> listAgents() {
        List<Map<String, Object>> data = userService.listAgents().stream()
                .map(item -> Map.<String, Object>of(
                        "agentId", item.getId(),
                        "username", item.getUsername(),
                        "displayName", item.getDisplayName(),
                        "enabled", item.isEnabled(),
                        "permissions", authService.getPermissionNames(item.getId())
                ))
                .toList();
        return ApiResponse.success(data);
    }

    @PostMapping("/agents/{agentId}/permissions")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> assignAgentPermission(@PathVariable Long agentId,
                                                   @RequestBody @Valid AssignPermissionRequest request) {
        authService.assignAgentPermissions(agentId, request.permissionCodes());
        return ApiResponse.success("Agent permissions updated", null);
    }

    @GetMapping("/categories")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listCategories() {
        return ApiResponse.success(courseService.listCategories());
    }

    @PostMapping("/categories")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> createCategory(@RequestBody @Valid CourseCategoryUpsertRequest request) {
        return ApiResponse.success("Category created", courseService.createCategory(request));
    }

    @PutMapping("/categories/{categoryId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> updateCategory(@PathVariable Long categoryId,
                                         @RequestBody @Valid CourseCategoryUpsertRequest request) {
        return ApiResponse.success("Category updated", courseService.updateCategory(categoryId, request));
    }

    @DeleteMapping("/categories/{categoryId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> deleteCategory(@PathVariable Long categoryId) {
        courseService.deleteCategory(categoryId);
        return ApiResponse.success("Category deleted", null);
    }

    @GetMapping("/courses")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listCourses() {
        return ApiResponse.success(courseService.listAdminCourses());
    }

    @PostMapping("/courses")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> addCourse(@RequestBody @Valid CourseUpsertRequest request) {
        return ApiResponse.success("Course created", courseService.createCourse(request));
    }

    @PutMapping("/courses/{courseId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> updateCourse(@PathVariable Long courseId, @RequestBody @Valid CourseUpsertRequest request) {
        return ApiResponse.success("Course updated", courseService.updateCourse(courseId, request));
    }

    @PostMapping("/courses/{courseId}/status")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> updateCourseStatus(@PathVariable Long courseId, @RequestParam CourseStatus status) {
        return ApiResponse.success("Course status updated", courseService.updateCourseStatus(courseId, status));
    }

    @DeleteMapping("/courses/{courseId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> deleteCourse(@PathVariable Long courseId) {
        courseService.deleteCourse(courseId);
        return ApiResponse.success("Course deleted", null);
    }

    @GetMapping("/courses/{courseId}/chapters")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listCourseChapters(@PathVariable Long courseId) {
        return ApiResponse.success(courseService.listCourseChapters(courseId));
    }

    @PostMapping("/courses/{courseId}/chapters")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> createCourseChapter(@PathVariable Long courseId,
                                              @RequestBody @Valid CourseChapterUpsertRequest request) {
        return ApiResponse.success("Chapter created", courseService.createCourseChapter(courseId, request));
    }

    @PutMapping("/courses/{courseId}/chapters/{chapterId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> updateCourseChapter(@PathVariable Long courseId,
                                              @PathVariable Long chapterId,
                                              @RequestBody @Valid CourseChapterUpsertRequest request) {
        return ApiResponse.success("Chapter updated", courseService.updateCourseChapter(courseId, chapterId, request));
    }

    @PostMapping("/courses/{courseId}/chapters/reorder")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> reorderCourseChapters(@PathVariable Long courseId,
                                                @RequestBody @Valid CourseChapterSortRequest request) {
        return ApiResponse.success("Chapter order updated", courseService.reorderCourseChapters(courseId, request.chapterIds()));
    }

    @DeleteMapping("/courses/{courseId}/chapters/{chapterId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> deleteCourseChapter(@PathVariable Long courseId,
                                                 @PathVariable Long chapterId) {
        courseService.deleteCourseChapter(courseId, chapterId);
        return ApiResponse.success("Chapter deleted", null);
    }

    @PostMapping("/courses/{courseId}/resources/upload")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> uploadCourseResource(@PathVariable Long courseId,
                                               @RequestParam("chapterId") Long chapterId,
                                               @RequestParam("file") MultipartFile file,
                                               @RequestParam(value = "title", required = false) String title) {
        return ApiResponse.success("Resource uploaded", courseResourceService.uploadResource(
                courseId,
                RequestContext.getUserId(),
                chapterId,
                file,
                title
        ));
    }

    @PostMapping("/courses/{courseId}/resources/text")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> createTextResource(@PathVariable Long courseId,
                                             @RequestBody @Valid TextResourceCreateRequest request) {
        return ApiResponse.success("Text resource created", courseResourceService.createTextResource(
                courseId,
                RequestContext.getUserId(),
                request
        ));
    }

    @GetMapping("/courses/{courseId}/resources")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listCourseResources(@PathVariable Long courseId) {
        return ApiResponse.success(courseResourceService.listCourseResourcesForAdmin(courseId));
    }

    @DeleteMapping("/courses/{courseId}/resources/{resourceId}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> deleteCourseResource(@PathVariable Long courseId, @PathVariable Long resourceId) {
        courseResourceService.deleteCourseResource(courseId, resourceId);
        return ApiResponse.success("Resource deleted", null);
    }

    @GetMapping("/dashboard")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> dashboard() {
        return ApiResponse.success(dashboardService.adminSummary());
    }

    @GetMapping("/orders")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> allOrders() {
        return ApiResponse.success(orderService.listAllOrders());
    }

    @GetMapping("/orders/export")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ResponseEntity<byte[]> exportOrders() {
        return buildCsvResponse(orderService.exportAllOrdersCsv(), "admin-orders");
    }

    @GetMapping("/ops/audit/logs")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> queryAuditLogs(@RequestParam(required = false) String username,
                                         @RequestParam(required = false) String path,
                                         @RequestParam(required = false) Boolean success,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startAt,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endAt,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(auditLogService.queryLogs(username, path, success, startAt, endAt, page, size));
    }

    @GetMapping("/ops/login/logs")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> queryLoginLogs(@RequestParam(required = false) String username,
                                         @RequestParam(required = false) String action,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startAt,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endAt,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "20") long size) {
        return ApiResponse.success(loginLogService.queryAdmin(username, action, startAt, endAt, page, size));
    }

    @GetMapping("/ops/rate-limit/rules")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listRateLimitRules() {
        return ApiResponse.success(rateLimitRuleCatalogService.listRulesWithDefaults());
    }

    @PostMapping("/ops/rate-limit/rules")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> upsertRateLimitRule(@RequestBody @Valid RateLimitRuleRequest request) {
        return ApiResponse.success("Rate limit rule saved", rateLimitService.upsertRuleConfig(
                request.ruleKey(),
                request.maxRequests(),
                request.windowSeconds(),
                request.enabled()
        ));
    }

    @DeleteMapping("/ops/rate-limit/rules/{ruleKey}")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<Void> deleteRateLimitRule(@PathVariable String ruleKey) {
        rateLimitService.deleteRuleConfig(ruleKey);
        return ApiResponse.success("Rate limit rule deleted", null);
    }

    @GetMapping("/ops/rate-limit/counters")
    @RequireRole(RoleType.SUPER_ADMIN)
    public ApiResponse<?> listRateLimitCounters(@RequestParam(defaultValue = "200") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 1000));
        return ApiResponse.success(rateLimitService.listCounterSnapshots(safeLimit));
    }

    private ResponseEntity<byte[]> buildCsvResponse(String csvContent, String filePrefix) {
        String fileName = filePrefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv";
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        byte[] bytes = csvContent.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .contentLength(bytes.length)
                .body(bytes);
    }
}
