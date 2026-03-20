package com.course.platform.controller;

import com.course.platform.common.ApiResponse;
import com.course.platform.context.RequestContext;
import com.course.platform.dto.LearningProgressUpdateRequest;
import com.course.platform.dto.OrderCancelRequest;
import com.course.platform.dto.OrderCreateRequest;
import com.course.platform.dto.VipOrderCreateRequest;
import com.course.platform.enums.RoleType;
import com.course.platform.enums.VipPlanType;
import com.course.platform.exception.BizException;
import com.course.platform.ratelimit.RateLimit;
import com.course.platform.security.RequireRole;
import com.course.platform.service.CourseResourceService;
import com.course.platform.service.CourseService;
import com.course.platform.service.OrderService;
import com.course.platform.service.StudentLearningService;
import com.course.platform.service.VipOrderService;
import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@RestController
@RequestMapping("/api/student")
@RequireRole(RoleType.STUDENT)
public class StudentController {

    private final CourseService courseService;
    private final OrderService orderService;
    private final VipOrderService vipOrderService;
    private final StudentLearningService studentLearningService;

    public StudentController(CourseService courseService,
                             OrderService orderService,
                             VipOrderService vipOrderService,
                             StudentLearningService studentLearningService) {
        this.courseService = courseService;
        this.orderService = orderService;
        this.vipOrderService = vipOrderService;
        this.studentLearningService = studentLearningService;
    }

    @GetMapping("/courses")
    @RateLimit(key = "student_market_courses", maxRequests = 120, windowSeconds = 60)
    public ApiResponse<?> listMarketCourses() {
        return ApiResponse.success(courseService.listStudentMarketCourses());
    }

    @PostMapping("/orders")
    @RateLimit(key = "student_create_order", maxRequests = 30, windowSeconds = 60)
    public ApiResponse<?> createOrder(@RequestBody @Valid OrderCreateRequest request) {
        return ApiResponse.success("订单创建成功，请生成支付宝收款码完成支付",
                orderService.createOrder(RequestContext.getUserId(), request));
    }

    @PostMapping("/orders/{orderNo}/pay/alipay-f2f")
    @RateLimit(key = "student_order_pay_alipay_f2f", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> createAlipayPayment(@PathVariable String orderNo) {
        return ApiResponse.success("支付宝收款码已生成",
                orderService.createAlipayPayment(RequestContext.getUserId(), orderNo));
    }

    @PostMapping("/orders/{orderNo}/pay/alipay-f2f/refresh")
    @RateLimit(key = "student_order_pay_alipay_f2f_refresh", maxRequests = 60, windowSeconds = 60)
    public ApiResponse<?> refreshOrderPaymentStatus(@PathVariable String orderNo) {
        return ApiResponse.success(orderService.refreshAlipayPaymentStatus(RequestContext.getUserId(), orderNo));
    }

    @PostMapping("/orders/{orderNo}/pay-mock")
    @RateLimit(key = "student_pay_mock", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> payMock(@PathVariable String orderNo,
                                  @RequestParam(required = false, defaultValue = "MOCK") String channel) {
        return ApiResponse.success("模拟支付成功",
                orderService.simulatePaySuccess(RequestContext.getUserId(), orderNo, channel));
    }

    @PostMapping("/orders/{orderNo}/cancel")
    @RateLimit(key = "student_cancel_order", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> cancelOrder(@PathVariable String orderNo,
                                      @RequestBody(required = false) OrderCancelRequest request) {
        String reason = request == null ? null : request.reason();
        return ApiResponse.success("订单已取消",
                orderService.cancelOrderByStudent(RequestContext.getUserId(), orderNo, reason));
    }

    @GetMapping("/orders")
    public ApiResponse<?> myOrders() {
        return ApiResponse.success(orderService.listStudentOrders(RequestContext.getUserId()));
    }

    @GetMapping("/vip/status")
    public ApiResponse<?> vipStatus() {
        return ApiResponse.success(studentLearningService.getVipStatus(RequestContext.getUserId()));
    }

    @PostMapping("/vip/orders")
    @RateLimit(key = "student_vip_order_create", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> createVipOrder(@RequestBody @Valid VipOrderCreateRequest request) {
        VipPlanType planType = parsePlanType(request.planType());
        return ApiResponse.success("VIP订单创建成功，请生成支付宝收款码完成支付",
                vipOrderService.createVipOrder(RequestContext.getUserId(), planType));
    }

    @GetMapping("/vip/orders")
    public ApiResponse<?> vipOrders() {
        return ApiResponse.success(vipOrderService.listStudentVipOrders(RequestContext.getUserId()));
    }

    @PostMapping("/vip/orders/{orderNo}/pay/alipay-f2f")
    @RateLimit(key = "student_vip_order_pay_alipay_f2f", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> createVipAlipayPayment(@PathVariable String orderNo) {
        return ApiResponse.success("支付宝收款码已生成",
                vipOrderService.createAlipayPayment(RequestContext.getUserId(), orderNo));
    }

    @PostMapping("/vip/orders/{orderNo}/pay/alipay-f2f/refresh")
    @RateLimit(key = "student_vip_order_pay_alipay_f2f_refresh", maxRequests = 60, windowSeconds = 60)
    public ApiResponse<?> refreshVipOrderPaymentStatus(@PathVariable String orderNo) {
        return ApiResponse.success(vipOrderService.refreshAlipayPaymentStatus(RequestContext.getUserId(), orderNo));
    }

    @PostMapping("/vip/orders/{orderNo}/pay-mock")
    @RateLimit(key = "student_vip_order_pay_mock", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> payVipOrderMock(@PathVariable String orderNo,
                                          @RequestParam(required = false, defaultValue = "MOCK") String channel) {
        return ApiResponse.success("VIP模拟支付成功",
                vipOrderService.simulatePaySuccess(RequestContext.getUserId(), orderNo, channel));
    }

    @PostMapping("/vip/orders/{orderNo}/cancel")
    @RateLimit(key = "student_vip_order_cancel", maxRequests = 20, windowSeconds = 60)
    public ApiResponse<?> cancelVipOrder(@PathVariable String orderNo,
                                         @RequestBody(required = false) OrderCancelRequest request) {
        String reason = request == null ? null : request.reason();
        return ApiResponse.success("VIP订单已取消",
                vipOrderService.cancelVipOrderByStudent(RequestContext.getUserId(), orderNo, reason));
    }

    @GetMapping("/resources")
    @RateLimit(key = "student_resources", maxRequests = 120, windowSeconds = 60)
    public ApiResponse<?> myResources() {
        return ApiResponse.success(studentLearningService.listAccessibleResources(RequestContext.getUserId()));
    }

    @PostMapping("/resources/{resourceId}/progress")
    @RateLimit(key = "student_resource_progress", maxRequests = 240, windowSeconds = 60)
    public ApiResponse<?> updateProgress(@PathVariable Long resourceId,
                                         @RequestBody @Valid LearningProgressUpdateRequest request) {
        return ApiResponse.success(studentLearningService.updateLearningProgress(RequestContext.getUserId(), resourceId, request));
    }

    @GetMapping("/progress")
    public ApiResponse<?> learningProgress() {
        return ApiResponse.success(studentLearningService.listLearningProgress(RequestContext.getUserId()));
    }

    @GetMapping("/progress/course-summary")
    public ApiResponse<?> courseSummary() {
        return ApiResponse.success(studentLearningService.listCourseProgressSummary(RequestContext.getUserId()));
    }

    @GetMapping("/resources/{resourceId}/play")
    @RateLimit(key = "student_resource_play", maxRequests = 120, windowSeconds = 60)
    public ResponseEntity<Resource> playResource(@PathVariable Long resourceId) throws IOException {
        CourseResourceService.StoredResource stored = studentLearningService.loadResourceForPlay(RequestContext.getUserId(), resourceId);
        return buildFileResponse(stored, false);
    }

    @GetMapping("/resources/{resourceId}/download")
    @RateLimit(key = "student_resource_download", maxRequests = 60, windowSeconds = 60)
    public ResponseEntity<Resource> downloadResource(@PathVariable Long resourceId) throws IOException {
        CourseResourceService.StoredResource stored = studentLearningService.loadResourceForDownload(RequestContext.getUserId(), resourceId);
        return buildFileResponse(stored, true);
    }

    private VipPlanType parsePlanType(String value) {
        try {
            return VipPlanType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new BizException(4311, "VIP套餐仅支持 MONTHLY 或 YEARLY");
        }
    }

    private ResponseEntity<Resource> buildFileResponse(CourseResourceService.StoredResource stored,
                                                       boolean download) throws IOException {
        Path path = stored.filePath();
        String fileName = stored.metadata().getFileName();
        String contentType = resolveContentType(stored, path);

        ContentDisposition disposition = ContentDisposition.builder(download ? "attachment" : "inline")
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        Resource body = new InputStreamResource(Files.newInputStream(path));
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (Exception ignored) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(mediaType)
                .contentLength(Files.size(path))
                .body(body);
    }

    private String resolveContentType(CourseResourceService.StoredResource stored, Path path) throws IOException {
        String contentType = stored.metadata().getContentType();
        if (contentType != null && !contentType.isBlank()) {
            return contentType;
        }
        String probed = Files.probeContentType(path);
        return (probed == null || probed.isBlank()) ? MediaType.APPLICATION_OCTET_STREAM_VALUE : probed;
    }
}
