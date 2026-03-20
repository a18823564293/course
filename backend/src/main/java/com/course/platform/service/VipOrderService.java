package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.PaymentCallbackRequest;
import com.course.platform.enums.OrderStatus;
import com.course.platform.enums.VipPlanType;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.UserMapper;
import com.course.platform.mapper.VipOrderInfoMapper;
import com.course.platform.model.User;
import com.course.platform.model.VipOrderInfo;
import com.course.platform.util.OrderNoGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class VipOrderService {

    private static final String CHANNEL_ALIPAY_F2F = "ALIPAY_F2F";

    private final VipOrderInfoMapper vipOrderInfoMapper;
    private final UserMapper userMapper;
    private final AlipayFaceToFaceService alipayFaceToFaceService;

    @Value("${platform.vip.monthly-price:39.90}")
    private BigDecimal monthlyPrice;

    @Value("${platform.vip.yearly-price:399.00}")
    private BigDecimal yearlyPrice;

    public VipOrderService(VipOrderInfoMapper vipOrderInfoMapper,
                           UserMapper userMapper,
                           AlipayFaceToFaceService alipayFaceToFaceService) {
        this.vipOrderInfoMapper = vipOrderInfoMapper;
        this.userMapper = userMapper;
        this.alipayFaceToFaceService = alipayFaceToFaceService;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createVipOrder(Long studentId, VipPlanType planType) {
        LocalDateTime now = LocalDateTime.now();
        VipOrderInfo order = new VipOrderInfo();
        order.setOrderNo(OrderNoGenerator.next("VIP"));
        order.setStudentId(studentId);
        order.setPlanType(planType);
        order.setAmount(resolvePlanPrice(planType));
        order.setStatus(OrderStatus.PENDING);
        order.setPayChannel(CHANNEL_ALIPAY_F2F);
        order.setPayTradeNo(null);
        order.setCreatedAt(now);
        order.setRemark("VIP订单已创建，等待支付宝支付");
        order.setDeleted(0);
        vipOrderInfoMapper.insert(order);

        Map<String, Object> result = toOrderView(order);
        result.put("expireAt", now.plusMinutes(30));
        result.put("paymentAction", "ALIPAY_F2F_PRECREATE");
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAlipayPayment(Long studentId, String orderNo) {
        VipOrderInfo order = findStudentOrder(studentId, orderNo);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BizException(4325, "VIP订单当前不是待支付状态");
        }

        Map<String, Object> payment = alipayFaceToFaceService.precreate(
                order.getOrderNo(),
                buildPaymentSubject(order.getPlanType()),
                order.getAmount(),
                "VIP开通：" + planDisplayName(order.getPlanType())
        );

        Map<String, Object> result = toOrderView(order);
        result.putAll(payment);
        result.put("expireAt", order.getCreatedAt().plusMinutes(30));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> refreshAlipayPaymentStatus(Long studentId, String orderNo) {
        VipOrderInfo order = findStudentOrder(studentId, orderNo);
        if (order.getStatus() != OrderStatus.PENDING) {
            return toOrderView(order);
        }

        AlipayFaceToFaceService.TradeQueryResult queryResult = alipayFaceToFaceService.queryTrade(order.getOrderNo());
        return applyGatewayStatus(order, queryResult.tradeStatus(), queryResult.tradeNo(), "student_query");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancelVipOrderByStudent(Long studentId, String orderNo, String reason) {
        VipOrderInfo order = findStudentOrder(studentId, orderNo);
        String remark = (reason == null || reason.isBlank()) ? "学员主动取消VIP订单" : reason;
        return transitionOrderStatus(order, OrderStatus.CANCELED, order.getPayChannel(), order.getPayTradeNo(), remark, "student_cancel");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> simulatePaySuccess(Long studentId, String orderNo, String channel) {
        VipOrderInfo order = findStudentOrder(studentId, orderNo);
        String payChannel = (channel == null || channel.isBlank()) ? "MOCK" : channel;
        String tradeNo = "VIP-TRADE-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return transitionOrderStatus(order, OrderStatus.PAID, payChannel, tradeNo, "VIP模拟支付成功", "student_mock_pay");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handlePaymentCallback(PaymentCallbackRequest request) {
        VipOrderInfo order = findByOrderNo(request.orderNo());
        OrderStatus target = parseCallbackStatus(request.payStatus());
        String channel = request.payChannel() == null || request.payChannel().isBlank() ? "UNKNOWN" : request.payChannel();
        String tradeNo = request.payTradeNo() == null || request.payTradeNo().isBlank()
                ? "VIP-CALLBACK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16)
                : request.payTradeNo();
        String remark = target == OrderStatus.PAID ? "支付网关回调确认VIP支付成功" : "支付网关回调确认VIP交易关闭";
        return transitionOrderStatus(order, target, channel, tradeNo, remark, "gateway_callback");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handleAlipayNotify(String orderNo, String tradeStatus, String tradeNo) {
        VipOrderInfo order = findByOrderNo(orderNo);
        return applyGatewayStatus(order, tradeStatus, tradeNo, "alipay_notify");
    }

    public List<Map<String, Object>> listStudentVipOrders(Long studentId) {
        return vipOrderInfoMapper.selectList(new LambdaQueryWrapper<VipOrderInfo>()
                        .eq(VipOrderInfo::getStudentId, studentId)
                        .orderByDesc(VipOrderInfo::getId))
                .stream()
                .map(this::toOrderView)
                .toList();
    }

    private Map<String, Object> applyGatewayStatus(VipOrderInfo order,
                                                   String tradeStatus,
                                                   String tradeNo,
                                                   String source) {
        String normalized = normalizeGatewayTradeStatus(tradeStatus);
        if ("TRADE_SUCCESS".equals(normalized) || "TRADE_FINISHED".equals(normalized)) {
            return transitionOrderStatus(
                    order,
                    OrderStatus.PAID,
                    CHANNEL_ALIPAY_F2F,
                    tradeNo,
                    "支付宝回调确认VIP支付成功",
                    source
            );
        }
        if ("TRADE_CLOSED".equals(normalized)) {
            return transitionOrderStatus(
                    order,
                    OrderStatus.CANCELED,
                    CHANNEL_ALIPAY_F2F,
                    tradeNo,
                    "支付宝回调确认VIP交易关闭",
                    source
            );
        }

        Map<String, Object> result = toOrderView(order);
        result.put("providerTradeStatus", normalized == null ? "UNKNOWN" : normalized);
        result.put("source", source);
        result.put("idempotent", false);
        return result;
    }

    private Map<String, Object> transitionOrderStatus(VipOrderInfo order,
                                                      OrderStatus target,
                                                      String payChannel,
                                                      String tradeNo,
                                                      String remark,
                                                      String source) {
        OrderStatus current = order.getStatus();
        if (current == target) {
            Map<String, Object> idempotent = toOrderView(order);
            idempotent.put("idempotent", true);
            idempotent.put("source", source);
            return idempotent;
        }

        if (current != OrderStatus.PENDING) {
            throw new BizException(4322, "VIP订单当前状态不允许再次变更: " + current);
        }
        if (target != OrderStatus.PAID && target != OrderStatus.CANCELED) {
            throw new BizException(4323, "非法VIP订单状态流转: PENDING -> " + target);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime paidAt = target == OrderStatus.PAID ? now : null;
        LocalDateTime vipStartAt = null;
        LocalDateTime vipEndAt = null;
        User student = null;
        if (target == OrderStatus.PAID) {
            student = userMapper.selectByIdForUpdate(order.getStudentId());
            if (student == null) {
                throw new BizException(4005, "用户不存在");
            }
            vipStartAt = (student.getVipExpireAt() != null && student.getVipExpireAt().isAfter(now))
                    ? student.getVipExpireAt()
                    : now;
            vipEndAt = calcVipEnd(vipStartAt, order.getPlanType());
        }

        int updated = vipOrderInfoMapper.transitionFromPending(
                order.getId(),
                target,
                payChannel,
                tradeNo,
                vipStartAt,
                vipEndAt,
                paidAt,
                remark
        );

        if (updated == 0) {
            VipOrderInfo latest = vipOrderInfoMapper.selectById(order.getId());
            if (latest == null) {
                throw new BizException(4312, "VIP订单不存在");
            }
            if (latest.getStatus() == target) {
                Map<String, Object> idempotent = toOrderView(latest);
                idempotent.put("idempotent", true);
                idempotent.put("source", source);
                return idempotent;
            }
            throw new BizException(4324, "VIP订单状态已被更新为 " + latest.getStatus() + "，请刷新后重试");
        }

        if (target == OrderStatus.PAID) {
            student.setVipType(order.getPlanType().name());
            student.setVipExpireAt(vipEndAt);
            student.setUpdatedAt(now);
            userMapper.updateById(student);
        }

        order.setStatus(target);
        order.setPayChannel(payChannel);
        order.setPayTradeNo(tradeNo);
        order.setVipStartAt(vipStartAt);
        order.setVipEndAt(vipEndAt);
        order.setPaidAt(paidAt);
        order.setRemark(remark);

        Map<String, Object> result = toOrderView(order);
        result.put("idempotent", false);
        result.put("source", source);
        return result;
    }

    private Map<String, Object> toOrderView(VipOrderInfo order) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("orderId", order.getId());
        view.put("orderNo", order.getOrderNo());
        view.put("studentId", order.getStudentId());
        view.put("planType", order.getPlanType());
        view.put("planName", planDisplayName(order.getPlanType()));
        view.put("amount", order.getAmount());
        view.put("status", order.getStatus());
        view.put("payChannel", order.getPayChannel());
        view.put("payTradeNo", order.getPayTradeNo());
        view.put("vipStartAt", order.getVipStartAt());
        view.put("vipEndAt", order.getVipEndAt());
        view.put("createdAt", order.getCreatedAt());
        view.put("paidAt", order.getPaidAt());
        view.put("remark", order.getRemark());
        return view;
    }

    private BigDecimal resolvePlanPrice(VipPlanType planType) {
        return switch (planType) {
            case MONTHLY -> monthlyPrice;
            case YEARLY -> yearlyPrice;
        };
    }

    private LocalDateTime calcVipEnd(LocalDateTime start, VipPlanType planType) {
        return switch (planType) {
            case MONTHLY -> start.plusMonths(1);
            case YEARLY -> start.plusYears(1);
        };
    }

    private String planDisplayName(VipPlanType planType) {
        return switch (planType) {
            case MONTHLY -> "包月VIP";
            case YEARLY -> "包年VIP";
        };
    }

    private VipOrderInfo findStudentOrder(Long studentId, String orderNo) {
        VipOrderInfo order = findByOrderNo(orderNo);
        if (!Objects.equals(order.getStudentId(), studentId)) {
            throw new BizException(4320, "只能操作自己的VIP订单");
        }
        return order;
    }

    private VipOrderInfo findByOrderNo(String orderNo) {
        VipOrderInfo order = vipOrderInfoMapper.selectOne(new LambdaQueryWrapper<VipOrderInfo>()
                .eq(VipOrderInfo::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException(4312, "VIP订单不存在");
        }
        return order;
    }

    private OrderStatus parseCallbackStatus(String payStatus) {
        String normalized = normalizeGatewayTradeStatus(payStatus);
        return switch (normalized) {
            case "PAID", "SUCCESS", "TRADE_SUCCESS", "TRADE_FINISHED" -> OrderStatus.PAID;
            case "CANCELED", "CANCELLED", "FAILED", "CLOSED", "TRADE_CLOSED" -> OrderStatus.CANCELED;
            default -> throw new BizException(4326, "未知VIP支付回调状态: " + payStatus);
        };
    }

    private String normalizeGatewayTradeStatus(String tradeStatus) {
        return tradeStatus == null ? null : tradeStatus.trim().toUpperCase(Locale.ROOT);
    }

    private String buildPaymentSubject(VipPlanType planType) {
        return "VIP开通-" + planDisplayName(planType);
    }
}
