package com.course.platform.controller;

import com.course.platform.common.ApiResponse;
import com.course.platform.context.RequestContext;
import com.course.platform.dto.AgentShelfRequest;
import com.course.platform.dto.AgentShelfUpdateRequest;
import com.course.platform.enums.PermissionCode;
import com.course.platform.enums.RoleType;
import com.course.platform.security.RequirePermission;
import com.course.platform.security.RequireRole;
import com.course.platform.service.CourseService;
import com.course.platform.service.DashboardService;
import com.course.platform.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/agent")
@RequireRole(RoleType.AGENT)
public class AgentController {

    private final CourseService courseService;
    private final OrderService orderService;
    private final DashboardService dashboardService;

    public AgentController(CourseService courseService,
                           OrderService orderService,
                           DashboardService dashboardService) {
        this.courseService = courseService;
        this.orderService = orderService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/courses/available")
    @RequirePermission(PermissionCode.AGENT_COURSE_MANAGE)
    public ApiResponse<?> listAvailableCourses() {
        return ApiResponse.success(courseService.listAvailableForAgent());
    }

    @PostMapping("/courses/shelf")
    @RequirePermission(PermissionCode.AGENT_COURSE_MANAGE)
    public ApiResponse<?> shelfCourse(@RequestBody @Valid AgentShelfRequest request) {
        Long agentId = RequestContext.getUserId();
        return ApiResponse.success("上架成功", courseService.upsertAgentCourse(agentId, request));
    }

    @PutMapping("/courses/shelf/{agentCourseId}")
    @RequirePermission(PermissionCode.AGENT_COURSE_MANAGE)
    public ApiResponse<?> updateShelf(@PathVariable Long agentCourseId,
                                      @RequestBody @Valid AgentShelfUpdateRequest request) {
        Long agentId = RequestContext.getUserId();
        return ApiResponse.success("更新成功", courseService.updateAgentCourse(agentId, agentCourseId, request));
    }

    @GetMapping("/courses/mine")
    @RequirePermission(PermissionCode.AGENT_COURSE_MANAGE)
    public ApiResponse<?> mine() {
        return ApiResponse.success(courseService.listAgentCourses(RequestContext.getUserId()));
    }

    @GetMapping("/orders")
    @RequirePermission(PermissionCode.AGENT_ORDER_MANAGE)
    public ApiResponse<?> orders() {
        return ApiResponse.success(orderService.listAgentOrders(RequestContext.getUserId()));
    }

    @GetMapping("/orders/export")
    @RequirePermission(PermissionCode.AGENT_ORDER_MANAGE)
    public ResponseEntity<byte[]> exportOrders() {
        String csv = orderService.exportAgentOrdersCsv(RequestContext.getUserId());
        String fileName = "agent-orders-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".csv";
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .contentLength(bytes.length)
                .body(bytes);
    }

    @GetMapping("/dashboard")
    @RequirePermission(PermissionCode.AGENT_DASHBOARD_VIEW)
    public ApiResponse<?> dashboard() {
        return ApiResponse.success(dashboardService.agentSummary(RequestContext.getUserId()));
    }

    @GetMapping("/students")
    @RequirePermission(PermissionCode.AGENT_STUDENT_VIEW)
    public ApiResponse<?> students() {
        return ApiResponse.success(dashboardService.agentStudents(RequestContext.getUserId()));
    }
}
