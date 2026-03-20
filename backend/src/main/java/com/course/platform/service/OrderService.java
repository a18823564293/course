package com.course.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.platform.dto.OrderCreateRequest;
import com.course.platform.dto.PaymentCallbackRequest;
import com.course.platform.enums.CourseStatus;
import com.course.platform.enums.OrderStatus;
import com.course.platform.exception.BizException;
import com.course.platform.mapper.CourseMapper;
import com.course.platform.mapper.OrderInfoMapper;
import com.course.platform.model.AgentCourse;
import com.course.platform.model.Course;
import com.course.platform.model.OrderInfo;
import com.course.platform.util.OrderNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CHANNEL_ALIPAY_F2F = "ALIPAY_F2F";

    private final OrderInfoMapper orderInfoMapper;
    private final CourseMapper courseMapper;
    private final CourseService courseService;
    private final AlipayFaceToFaceService alipayFaceToFaceService;

    public OrderService(OrderInfoMapper orderInfoMapper,
                        CourseMapper courseMapper,
                        CourseService courseService,
                        AlipayFaceToFaceService alipayFaceToFaceService) {
        this.orderInfoMapper = orderInfoMapper;
        this.courseMapper = courseMapper;
        this.courseService = courseService;
        this.alipayFaceToFaceService = alipayFaceToFaceService;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(Long studentId, OrderCreateRequest request) {
        AgentCourse agentCourse = courseService.mustGetAgentCourse(request.agentCourseId());
        if (!agentCourse.isEnabled()) {
            throw new BizException(4201, "该渠道课程已下架");
        }

        Course course = courseService.mustGetCourse(agentCourse.getCourseId());
        if (course.getStatus() != CourseStatus.ONLINE) {
            throw new BizException(4202, "课程当前不可购买");
        }

        LocalDateTime now = LocalDateTime.now();
        OrderInfo order = new OrderInfo();
        order.setOrderNo(OrderNoGenerator.next());
        order.setStudentId(studentId);
        order.setAgentId(agentCourse.getAgentId());
        order.setCourseId(course.getId());
        order.setAmount(agentCourse.getSalePrice());
        order.setStatus(OrderStatus.PENDING);
        order.setPayChannel(CHANNEL_ALIPAY_F2F);
        order.setPayTradeNo(null);
        order.setCreatedAt(now);
        order.setPaidAt(null);
        order.setRemark("订单已创建，等待支付宝支付");
        order.setDeleted(0);
        orderInfoMapper.insert(order);

        Map<String, Object> result = basePendingOrderView(order, course.getName());
        result.put("paymentAction", "ALIPAY_F2F_PRECREATE");
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAlipayPayment(Long studentId, String orderNo) {
        OrderInfo order = findStudentOrder(studentId, orderNo);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BizException(4203, "订单当前不是待支付状态");
        }

        String courseName = loadCourseName(order.getCourseId());
        Map<String, Object> payment = alipayFaceToFaceService.precreate(
                order.getOrderNo(),
                buildPaymentSubject(courseName),
                order.getAmount(),
                "课程购买：" + courseName
        );

        Map<String, Object> result = toOrderView(order, Map.of(order.getCourseId(), courseName));
        result.putAll(payment);
        result.put("expireAt", order.getCreatedAt().plusMinutes(30));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> refreshAlipayPaymentStatus(Long studentId, String orderNo) {
        OrderInfo order = findStudentOrder(studentId, orderNo);
        return syncAlipayPaymentStatus(order, "student_query");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancelOrderByStudent(Long studentId, String orderNo, String reason) {
        OrderInfo order = findStudentOrder(studentId, orderNo);
        String finalReason = reason == null || reason.isBlank() ? "学员主动取消课程订单" : reason;
        return transitionOrderStatus(
                order,
                OrderStatus.CANCELED,
                order.getPayChannel(),
                order.getPayTradeNo(),
                finalReason,
                "student_cancel"
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> simulatePaySuccess(Long studentId, String orderNo, String payChannel) {
        OrderInfo order = findStudentOrder(studentId, orderNo);
        String channel = payChannel == null || payChannel.isBlank() ? "MOCK" : payChannel;
        String tradeNo = "TRADE-" + UUID.randomUUID().toString().replace("-", "").substring(0, 18);
        return transitionOrderStatus(order, OrderStatus.PAID, channel, tradeNo, "模拟支付成功", "student_mock_pay");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handlePaymentCallback(PaymentCallbackRequest request) {
        OrderInfo order = findByOrderNo(request.orderNo());
        OrderStatus target = parseCallbackStatus(request.payStatus());

        String tradeNo = request.payTradeNo() == null || request.payTradeNo().isBlank()
                ? "CALLBACK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 18)
                : request.payTradeNo();
        String channel = request.payChannel() == null || request.payChannel().isBlank()
                ? "UNKNOWN"
                : request.payChannel();

        String remark = target == OrderStatus.PAID ? "支付网关回调确认支付成功" : "支付网关回调确认交易关闭";
        return transitionOrderStatus(order, target, channel, tradeNo, remark, "gateway_callback");
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handleAlipayNotify(String orderNo, String tradeStatus, String tradeNo) {
        OrderInfo order = findByOrderNo(orderNo);
        return applyGatewayStatus(order, tradeStatus, tradeNo, "alipay_notify");
    }

    public boolean hasPaidOrder(Long studentId, Long courseId) {
        Long count = orderInfoMapper.selectCount(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getStudentId, studentId)
                .eq(OrderInfo::getCourseId, courseId)
                .eq(OrderInfo::getStatus, OrderStatus.PAID));
        return count != null && count > 0;
    }

    public Set<Long> listPaidCourseIds(Long studentId) {
        return orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getStudentId, studentId)
                        .eq(OrderInfo::getStatus, OrderStatus.PAID)
                        .select(OrderInfo::getCourseId))
                .stream()
                .map(OrderInfo::getCourseId)
                .collect(Collectors.toSet());
    }

    public List<Map<String, Object>> listStudentOrders(Long studentId) {
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getStudentId, studentId)
                .orderByDesc(OrderInfo::getId));
        return toOrderViews(orders);
    }

    public List<Map<String, Object>> listAgentOrders(Long agentId) {
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getAgentId, agentId)
                .orderByDesc(OrderInfo::getId));
        return toOrderViews(orders);
    }

    public List<Map<String, Object>> listAllOrders() {
        List<OrderInfo> orders = orderInfoMapper.selectList(new LambdaQueryWrapper<OrderInfo>()
                .orderByDesc(OrderInfo::getId));
        return toOrderViews(orders);
    }

    public String exportAllOrdersCsv() {
        return toOrderCsv(listAllOrders());
    }

    public String exportAgentOrdersCsv(Long agentId) {
        return toOrderCsv(listAgentOrders(agentId));
    }

    private Map<String, Object> syncAlipayPaymentStatus(OrderInfo order, String source) {
        if (order.getStatus() != OrderStatus.PENDING) {
            String courseName = loadCourseName(order.getCourseId());
            return toOrderView(order, Map.of(order.getCourseId(), courseName));
        }

        AlipayFaceToFaceService.TradeQueryResult queryResult = alipayFaceToFaceService.queryTrade(order.getOrderNo());
        return applyGatewayStatus(order, queryResult.tradeStatus(), queryResult.tradeNo(), source);
    }

    private Map<String, Object> applyGatewayStatus(OrderInfo order,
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
                    "支付宝回调确认支付成功",
                    source
            );
        }
        if ("TRADE_CLOSED".equals(normalized)) {
            return transitionOrderStatus(
                    order,
                    OrderStatus.CANCELED,
                    CHANNEL_ALIPAY_F2F,
                    tradeNo,
                    "支付宝回调确认交易关闭",
                    source
            );
        }

        String courseName = loadCourseName(order.getCourseId());
        Map<String, Object> result = toOrderView(order, Map.of(order.getCourseId(), courseName));
        result.put("providerTradeStatus", normalized == null ? "UNKNOWN" : normalized);
        result.put("source", source);
        result.put("idempotent", false);
        return result;
    }

    private List<Map<String, Object>> toOrderViews(List<OrderInfo> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }

        Set<Long> courseIds = orders.stream().map(OrderInfo::getCourseId).collect(Collectors.toSet());
        Map<Long, String> courseNameMap = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .in(Course::getId, courseIds))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));

        List<Map<String, Object>> result = new ArrayList<>();
        for (OrderInfo order : orders) {
            result.add(toOrderView(order, courseNameMap));
        }
        return result;
    }

    private Map<String, Object> toOrderView(OrderInfo orderInfo, Map<Long, String> courseNameMap) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("orderId", orderInfo.getId());
        view.put("orderNo", orderInfo.getOrderNo());
        view.put("studentId", orderInfo.getStudentId());
        view.put("agentId", orderInfo.getAgentId());
        view.put("courseId", orderInfo.getCourseId());
        view.put("courseName", courseNameMap.getOrDefault(orderInfo.getCourseId(), "未知课程"));
        view.put("amount", orderInfo.getAmount());
        view.put("status", orderInfo.getStatus());
        view.put("payChannel", orderInfo.getPayChannel());
        view.put("payTradeNo", orderInfo.getPayTradeNo());
        view.put("createdAt", orderInfo.getCreatedAt());
        view.put("paidAt", orderInfo.getPaidAt());
        view.put("remark", orderInfo.getRemark());
        return view;
    }

    private Map<String, Object> basePendingOrderView(OrderInfo order, String courseName) {
        Map<String, Object> result = toOrderView(order, Map.of(order.getCourseId(), courseName));
        result.put("expireAt", order.getCreatedAt().plusMinutes(30));
        return result;
    }

    private Map<String, Object> transitionOrderStatus(OrderInfo order,
                                                      OrderStatus target,
                                                      String payChannel,
                                                      String tradeNo,
                                                      String remark,
                                                      String source) {
        OrderStatus current = order.getStatus();
        if (current == target) {
            String courseName = loadCourseName(order.getCourseId());
            Map<String, Object> idempotent = toOrderView(order, Map.of(order.getCourseId(), courseName));
            idempotent.put("idempotent", true);
            idempotent.put("source", source);
            return idempotent;
        }

        if (current != OrderStatus.PENDING) {
            throw new BizException(4204, "订单当前状态不允许再次变更: " + current);
        }
        if (target != OrderStatus.PAID && target != OrderStatus.CANCELED) {
            throw new BizException(4205, "非法订单状态流转: PENDING -> " + target);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime paidAt = target == OrderStatus.PAID ? now : null;
        int updated = orderInfoMapper.transitionFromPending(
                order.getId(),
                target,
                payChannel,
                tradeNo,
                paidAt,
                remark
        );

        if (updated == 0) {
            OrderInfo latest = orderInfoMapper.selectById(order.getId());
            if (latest == null) {
                throw new BizException(4200, "订单不存在");
            }
            if (latest.getStatus() == target) {
                String courseName = loadCourseName(latest.getCourseId());
                Map<String, Object> idempotent = toOrderView(latest, Map.of(latest.getCourseId(), courseName));
                idempotent.put("idempotent", true);
                idempotent.put("source", source);
                return idempotent;
            }
            throw new BizException(4206, "订单状态已被更新为 " + latest.getStatus() + "，请刷新后重试");
        }

        if (target == OrderStatus.PAID) {
            courseMapper.increaseSalesCount(order.getCourseId(), now);
        }

        order.setStatus(target);
        order.setPayChannel(payChannel);
        order.setPayTradeNo(tradeNo);
        order.setPaidAt(paidAt);
        order.setRemark(remark);

        String courseName = loadCourseName(order.getCourseId());
        Map<String, Object> result = toOrderView(order, Map.of(order.getCourseId(), courseName));
        result.put("idempotent", false);
        result.put("source", source);
        return result;
    }

    private OrderStatus parseCallbackStatus(String payStatus) {
        String normalized = normalizeGatewayTradeStatus(payStatus);
        return switch (normalized) {
            case "PAID", "SUCCESS", "TRADE_SUCCESS", "TRADE_FINISHED" -> OrderStatus.PAID;
            case "CANCELED", "CANCELLED", "FAILED", "CLOSED", "TRADE_CLOSED" -> OrderStatus.CANCELED;
            default -> throw new BizException(4207, "未知支付回调状态: " + payStatus);
        };
    }

    private OrderInfo findStudentOrder(Long studentId, String orderNo) {
        OrderInfo order = findByOrderNo(orderNo);
        if (!Objects.equals(order.getStudentId(), studentId)) {
            throw new BizException(4033, "只能操作自己的课程订单");
        }
        return order;
    }

    private OrderInfo findByOrderNo(String orderNo) {
        OrderInfo order = orderInfoMapper.selectOne(new LambdaQueryWrapper<OrderInfo>()
                .eq(OrderInfo::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException(4200, "订单不存在");
        }
        return order;
    }

    private String normalizeGatewayTradeStatus(String tradeStatus) {
        return tradeStatus == null ? null : tradeStatus.trim().toUpperCase(Locale.ROOT);
    }

    private String buildPaymentSubject(String courseName) {
        String raw = "课程购买-" + courseName;
        return raw.length() <= 128 ? raw : raw.substring(0, 128);
    }

    private String loadCourseName(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        return course == null ? "未知课程" : course.getName();
    }

    private String toOrderCsv(List<Map<String, Object>> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("orderNo,courseName,studentId,agentId,amount,status,payChannel,payTradeNo,createdAt,paidAt,remark\n");
        for (Map<String, Object> row : orders) {
            sb.append(csvCell(row.get("orderNo"))).append(',')
                    .append(csvCell(row.get("courseName"))).append(',')
                    .append(csvCell(row.get("studentId"))).append(',')
                    .append(csvCell(row.get("agentId"))).append(',')
                    .append(csvCell(formatDecimal(row.get("amount")))).append(',')
                    .append(csvCell(row.get("status"))).append(',')
                    .append(csvCell(row.get("payChannel"))).append(',')
                    .append(csvCell(row.get("payTradeNo"))).append(',')
                    .append(csvCell(formatTime(row.get("createdAt")))).append(',')
                    .append(csvCell(formatTime(row.get("paidAt")))).append(',')
                    .append(csvCell(row.get("remark")))
                    .append('\n');
        }
        return sb.toString();
    }

    private String formatTime(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDateTime time) {
            return TIME_FORMATTER.format(time);
        }
        return String.valueOf(value);
    }

    private String formatDecimal(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        return String.valueOf(value);
    }

    private String csvCell(Object value) {
        if (value == null) {
            return "";
        }
        String text = String.valueOf(value);
        boolean needQuote = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r");
        if (!needQuote) {
            return text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
