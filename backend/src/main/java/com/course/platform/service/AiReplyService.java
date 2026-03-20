package com.course.platform.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AiReplyService {

    @Value("${platform.ai.default-reply}")
    private String defaultReply;

    public String reply(String text) {
        String lower = text == null ? "" : text.toLowerCase(Locale.ROOT);
        if (lower.contains("退款")) {
            return "你可以先在订单详情确认支付状态。如果需要退款处理，请提供订单号，我会继续协助你。";
        }
        if (lower.contains("价格") || lower.contains("优惠")) {
            return "课程售价由代理商渠道决定，你可以对比不同渠道价格后再购买。";
        }
        if (lower.contains("支付") || lower.contains("失败")) {
            return "建议先检查网络和支付账户状态后重试，若仍失败请告诉我失败时间。";
        }
        if (lower.contains("课程") || lower.contains("学习")) {
            return "已购课程可以在“我的订单/已购课程”里查看学习入口。";
        }
        return defaultReply;
    }
}
