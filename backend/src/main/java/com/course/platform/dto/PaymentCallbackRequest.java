package com.course.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentCallbackRequest(
        @NotBlank(message = "订单号不能为空") String orderNo,
        @NotBlank(message = "支付状态不能为空") String payStatus,
        String payChannel,
        String payTradeNo,
        @NotNull(message = "时间戳不能为空") Long timestamp,
        @NotBlank(message = "随机串不能为空") String nonce,
        @NotBlank(message = "签名不能为空") String signature
) {
}
