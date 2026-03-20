package com.course.platform.service;

import com.course.platform.dto.PaymentCallbackRequest;
import com.course.platform.exception.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;

@Service
public class PaymentSecurityService {

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${platform.payment.sign-secret:demo-sign-secret}")
    private String signSecret;

    @Value("${platform.payment.sign-window-seconds:300}")
    private long signWindowSeconds;

    @Value("${platform.payment.replay-ttl-seconds:600}")
    private long replayTtlSeconds;

    public PaymentSecurityService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void verifyCallback(PaymentCallbackRequest request) {
        verifyTimestamp(request.timestamp());
        verifySignature(request);
        verifyReplay(request.nonce());
    }

    private void verifyTimestamp(Long timestamp) {
        if (timestamp == null) {
            throw new BizException(4038, "回调时间戳不能为空");
        }
        long now = Instant.now().getEpochSecond();
        long diff = Math.abs(now - timestamp);
        if (diff > signWindowSeconds) {
            throw new BizException(4035, "回调请求已过期");
        }
    }

    private void verifyReplay(String nonce) {
        if (nonce == null || nonce.isBlank()) {
            throw new BizException(4039, "回调随机串不能为空");
        }
        String key = "payment:nonce:" + nonce;
        Boolean success = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", Duration.ofSeconds(replayTtlSeconds));
        if (Boolean.FALSE.equals(success)) {
            throw new BizException(4036, "重复回调已被拦截");
        }
    }

    private void verifySignature(PaymentCallbackRequest request) {
        String canonical = canonicalMessage(request);
        String expected = hmacSha256Hex(canonical, signSecret);
        String provided = request.signature().trim().toLowerCase();
        if (!equalsConstantTime(expected, provided)) {
            throw new BizException(4037, "回调签名校验失败");
        }
    }

    private String canonicalMessage(PaymentCallbackRequest request) {
        return String.join("|",
                normalize(request.orderNo()),
                normalize(request.payStatus()),
                normalize(request.payChannel()),
                normalize(request.payTradeNo()),
                String.valueOf(request.timestamp()),
                normalize(request.nonce())
        );
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean equalsConstantTime(String left, String right) {
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }

    private String hmacSha256Hex(String content, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] digest = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (Exception ex) {
            throw new BizException(5001, "支付回调签名计算失败");
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
