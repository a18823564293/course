package com.course.platform.service;

import com.course.platform.exception.BizException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
public class AlipayFaceToFaceService {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CHANNEL = "ALIPAY_F2F";
    private static final String SIGN_TYPE = "RSA2";
    private static final String CHARSET = "utf-8";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${platform.payment.alipay.enabled:false}")
    private boolean enabled;

    @Value("${platform.payment.alipay.gateway-url:}")
    private String gatewayUrl;

    @Value("${platform.payment.alipay.app-id:}")
    private String appId;

    @Value("${platform.payment.alipay.merchant-private-key:}")
    private String merchantPrivateKey;

    @Value("${platform.payment.alipay.alipay-public-key:}")
    private String alipayPublicKey;

    @Value("${platform.payment.alipay.notify-url:}")
    private String notifyUrl;

    @Value("${platform.payment.alipay.store-id:}")
    private String storeId;

    @Value("${platform.payment.alipay.timeout-express:30m}")
    private String timeoutExpress;

    private volatile PrivateKey cachedPrivateKey;
    private volatile PublicKey cachedPublicKey;

    public AlipayFaceToFaceService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public Map<String, Object> precreate(String orderNo,
                                         String subject,
                                         BigDecimal amount,
                                         String body) {
        ensureConfigured();

        Map<String, Object> bizContent = new LinkedHashMap<>();
        bizContent.put("out_trade_no", orderNo);
        bizContent.put("total_amount", amount.toPlainString());
        bizContent.put("subject", subject);
        if (body != null && !body.isBlank()) {
            bizContent.put("body", body.trim());
        }
        if (storeId != null && !storeId.isBlank()) {
            bizContent.put("store_id", storeId.trim());
        }
        if (timeoutExpress != null && !timeoutExpress.isBlank()) {
            bizContent.put("timeout_express", timeoutExpress.trim());
        }

        JsonNode response = execute("alipay.trade.precreate", bizContent, true);
        String code = textValue(response, "code");
        if (!"10000".equals(code)) {
            throw new BizException(4403, messageOrDefault(response, "支付宝预下单失败"));
        }
        String qrCode = textValue(response, "qr_code");
        if (qrCode == null || qrCode.isBlank()) {
            throw new BizException(4405, "支付宝未返回收款码，请稍后重试");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("channel", CHANNEL);
        result.put("orderNo", orderNo);
        result.put("qrCode", qrCode);
        result.put("providerTradeStatus", "WAIT_BUYER_PAY");
        result.put("expiresInMinutes", extractExpireMinutes(timeoutExpress));
        result.put("gatewayResponseCode", textValue(response, "code"));
        result.put("gatewayResponseMsg", textValue(response, "msg"));
        return result;
    }

    public TradeQueryResult queryTrade(String orderNo) {
        ensureConfigured();

        Map<String, Object> bizContent = Map.of("out_trade_no", orderNo);
        JsonNode response = execute("alipay.trade.query", bizContent, false);

        String code = textValue(response, "code");
        if (!"10000".equals(code)) {
            String subCode = textValue(response, "sub_code");
            if ("ACQ.TRADE_NOT_EXIST".equalsIgnoreCase(subCode)) {
                return new TradeQueryResult(false, "NOT_FOUND", null, null, code, textValue(response, "sub_msg"));
            }
            throw new BizException(4406, messageOrDefault(response, "支付宝查单失败"));
        }

        return new TradeQueryResult(
                true,
                textValue(response, "trade_status"),
                textValue(response, "trade_no"),
                textValue(response, "send_pay_date"),
                code,
                textValue(response, "msg")
        );
    }

    public NotifyPayload verifyAndParseNotify(MultiValueMap<String, String> formData) {
        ensureConfigured();

        Map<String, String> params = flattenParams(formData);
        String sign = params.remove("sign");
        params.remove("sign_type");
        if (sign == null || sign.isBlank()) {
            throw new BizException(4407, "支付宝回调缺少签名");
        }
        if (!verifySignature(buildSignContent(params), sign)) {
            throw new BizException(4408, "支付宝回调验签失败");
        }
        String notifyAppId = params.get("app_id");
        if (notifyAppId != null && !notifyAppId.isBlank() && !notifyAppId.equals(appId)) {
            throw new BizException(4409, "支付宝回调应用ID不匹配");
        }

        return new NotifyPayload(
                params.get("out_trade_no"),
                params.get("trade_no"),
                params.get("trade_status"),
                params.get("notify_time"),
                params
        );
    }

    public boolean isEnabled() {
        return enabled;
    }

    private JsonNode execute(String method, Map<String, Object> bizContent, boolean includeNotifyUrl) {
        try {
            Map<String, String> params = new TreeMap<>();
            params.put("app_id", appId.trim());
            params.put("method", method);
            params.put("charset", CHARSET);
            params.put("sign_type", SIGN_TYPE);
            params.put("timestamp", TIMESTAMP_FORMATTER.format(LocalDateTime.now()));
            params.put("version", "1.0");
            params.put("biz_content", objectMapper.writeValueAsString(bizContent));
            if (includeNotifyUrl && notifyUrl != null && !notifyUrl.isBlank()) {
                params.put("notify_url", notifyUrl.trim());
            }

            String signContent = buildSignContent(params);
            params.put("sign", sign(signContent));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(gatewayUrl.trim()))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(buildFormBody(params), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BizException(4401, "支付宝网关请求失败，HTTP状态码: " + response.statusCode());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String responseKey = method.replace('.', '_') + "_response";
            JsonNode bizResponse = root.path(responseKey);
            if (bizResponse.isMissingNode() || bizResponse.isNull()) {
                throw new BizException(4402, "支付宝响应结构异常");
            }
            return bizResponse;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException(4404, "调用支付宝接口失败: " + ex.getMessage());
        }
    }

    private void ensureConfigured() {
        if (!enabled) {
            throw new BizException(4410, "支付宝当面付未启用，请先配置支付参数");
        }
        if (isBlank(gatewayUrl) || isBlank(appId) || isBlank(merchantPrivateKey) || isBlank(alipayPublicKey)) {
            throw new BizException(4411, "支付宝当面付配置不完整，请检查网关、应用ID和密钥");
        }
    }

    private Map<String, String> flattenParams(MultiValueMap<String, String> formData) {
        Map<String, String> params = new TreeMap<>();
        if (formData == null) {
            return params;
        }
        for (Map.Entry<String, List<String>> entry : formData.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isBlank()) {
                continue;
            }
            String value = entry.getValue() == null || entry.getValue().isEmpty() ? null : entry.getValue().get(0);
            if (value != null && !value.isBlank()) {
                params.put(key, value);
            }
        }
        return params;
    }

    private String messageOrDefault(JsonNode node, String fallback) {
        String subMsg = textValue(node, "sub_msg");
        if (subMsg != null && !subMsg.isBlank()) {
            return subMsg;
        }
        String msg = textValue(node, "msg");
        if (msg != null && !msg.isBlank()) {
            return msg;
        }
        return fallback;
    }

    private String buildFormBody(Map<String, String> params) {
        LinkedMultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        params.forEach(formData::add);
        StringBuilder body = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, List<String>> entry : formData.entrySet()) {
            for (String value : entry.getValue()) {
                if (!first) {
                    body.append('&');
                }
                first = false;
                body.append(urlEncode(entry.getKey()))
                        .append('=')
                        .append(urlEncode(value));
            }
        }
        return body.toString();
    }

    private String buildSignContent(Map<String, String> params) {
        StringBuilder builder = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                continue;
            }
            if (!first) {
                builder.append('&');
            }
            first = false;
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return builder.toString();
    }

    private String sign(String content) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(getPrivateKey());
            signature.update(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception ex) {
            throw new BizException(4412, "支付宝签名失败: " + ex.getMessage());
        }
    }

    private boolean verifySignature(String content, String sign) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(getPublicKey());
            signature.update(content.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception ex) {
            throw new BizException(4413, "支付宝验签失败: " + ex.getMessage());
        }
    }

    private PrivateKey getPrivateKey() throws Exception {
        if (cachedPrivateKey != null) {
            return cachedPrivateKey;
        }
        synchronized (this) {
            if (cachedPrivateKey == null) {
                byte[] decoded = Base64.getDecoder().decode(cleanPem(merchantPrivateKey));
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
                cachedPrivateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec);
            }
        }
        return cachedPrivateKey;
    }

    private PublicKey getPublicKey() throws Exception {
        if (cachedPublicKey != null) {
            return cachedPublicKey;
        }
        synchronized (this) {
            if (cachedPublicKey == null) {
                byte[] decoded = Base64.getDecoder().decode(cleanPem(alipayPublicKey));
                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
                cachedPublicKey = KeyFactory.getInstance("RSA").generatePublic(keySpec);
            }
        }
        return cachedPublicKey;
    }

    private String cleanPem(String keyContent) {
        return keyContent
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s+", "");
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String textValue(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return null;
        }
        String text = value.asText(null);
        return text == null ? null : text.trim();
    }

    private int extractExpireMinutes(String express) {
        if (express == null || express.isBlank()) {
            return 30;
        }
        String normalized = express.trim().toLowerCase(Locale.ROOT);
        if (normalized.endsWith("m")) {
            return parsePositiveInt(normalized.substring(0, normalized.length() - 1), 30);
        }
        if (normalized.endsWith("h")) {
            return parsePositiveInt(normalized.substring(0, normalized.length() - 1), 1) * 60;
        }
        return 30;
    }

    private int parsePositiveInt(String value, int fallback) {
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record TradeQueryResult(boolean success,
                                   String tradeStatus,
                                   String tradeNo,
                                   String sendPayDate,
                                   String responseCode,
                                   String responseMessage) {
    }

    public record NotifyPayload(String orderNo,
                                String tradeNo,
                                String tradeStatus,
                                String notifyTime,
                                Map<String, String> rawParams) {
    }
}
