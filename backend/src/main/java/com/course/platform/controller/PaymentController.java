package com.course.platform.controller;

import com.course.platform.common.ApiResponse;
import com.course.platform.dto.PaymentCallbackRequest;
import com.course.platform.ratelimit.RateLimit;
import com.course.platform.service.AlipayFaceToFaceService;
import com.course.platform.service.OrderService;
import com.course.platform.service.PaymentSecurityService;
import com.course.platform.service.VipOrderService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final OrderService orderService;
    private final VipOrderService vipOrderService;
    private final PaymentSecurityService paymentSecurityService;
    private final AlipayFaceToFaceService alipayFaceToFaceService;

    public PaymentController(OrderService orderService,
                             VipOrderService vipOrderService,
                             PaymentSecurityService paymentSecurityService,
                             AlipayFaceToFaceService alipayFaceToFaceService) {
        this.orderService = orderService;
        this.vipOrderService = vipOrderService;
        this.paymentSecurityService = paymentSecurityService;
        this.alipayFaceToFaceService = alipayFaceToFaceService;
    }

    @PostMapping("/callback")
    @RateLimit(key = "payment_callback", maxRequests = 300, windowSeconds = 60)
    public ApiResponse<?> callback(@RequestBody @Valid PaymentCallbackRequest request) {
        paymentSecurityService.verifyCallback(request);
        Object result = request.orderNo().startsWith("VIP")
                ? vipOrderService.handlePaymentCallback(request)
                : orderService.handlePaymentCallback(request);
        return ApiResponse.success("回调处理完成", result);
    }

    @PostMapping(
            value = "/alipay/notify",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    @RateLimit(key = "payment_alipay_notify", maxRequests = 600, windowSeconds = 60)
    public String alipayNotify(@RequestParam MultiValueMap<String, String> formData) {
        try {
            AlipayFaceToFaceService.NotifyPayload payload = alipayFaceToFaceService.verifyAndParseNotify(formData);
            if (payload.orderNo() == null || payload.orderNo().isBlank()) {
                return "failure";
            }
            if (payload.orderNo().startsWith("VIP")) {
                vipOrderService.handleAlipayNotify(payload.orderNo(), payload.tradeStatus(), payload.tradeNo());
            } else {
                orderService.handleAlipayNotify(payload.orderNo(), payload.tradeStatus(), payload.tradeNo());
            }
            return "success";
        } catch (Exception ex) {
            return "failure";
        }
    }
}
