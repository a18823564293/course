package com.course.platform.ratelimit;

import com.course.platform.context.RequestContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {

    private static final String RULE_CONFIG_HASH_KEY = "rate_limit:config";
    private static final String COUNTER_PREFIX = "rate_limit:counter:";

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${platform.rate-limit.enabled:true}")
    private boolean enabled;

    public RateLimitService(StringRedisTemplate stringRedisTemplate, ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
    }

    public EffectiveRule resolveRule(String customKey, String path, long annotationMax, long annotationWindow) {
        String ruleKey = resolveRuleKey(customKey, path);
        RateLimitRuleConfig override = getRuleConfig(ruleKey);

        if (override == null) {
            return new EffectiveRule(ruleKey, annotationMax, annotationWindow, true);
        }

        long maxRequests = override.getMaxRequests() == null || override.getMaxRequests() <= 0
                ? annotationMax
                : override.getMaxRequests();
        long windowSeconds = override.getWindowSeconds() == null || override.getWindowSeconds() <= 0
                ? annotationWindow
                : override.getWindowSeconds();
        boolean ruleEnabled = override.getEnabled() == null || override.getEnabled();

        return new EffectiveRule(ruleKey, maxRequests, windowSeconds, ruleEnabled);
    }

    public boolean allow(EffectiveRule rule, String requester) {
        if (!enabled || !rule.enabled()) {
            return true;
        }
        return allow(buildCounterKey(rule.ruleKey(), requester), rule.maxRequests(), rule.windowSeconds());
    }

    public String resolveRuleKey(String customKey, String path) {
        if (customKey != null && !customKey.isBlank()) {
            return customKey.trim();
        }
        String route = path == null ? "" : path.replace('/', ':');
        while (route.startsWith(":")) {
            route = route.substring(1);
        }
        return route.isBlank() ? "root" : route;
    }

    public String buildCounterKey(String ruleKey, String requester) {
        String actor = requester == null || requester.isBlank() ? "anonymous" : requester.replace(":", "_");
        return COUNTER_PREFIX + ruleKey + ":" + actor;
    }

    public String resolveRequester(String fallbackIp) {
        Long userId = RequestContext.getUserId();
        if (userId != null) {
            return "u" + userId;
        }
        return fallbackIp;
    }

    public List<Map<String, Object>> listRuleConfigs() {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(RULE_CONFIG_HASH_KEY);
        if (entries == null || entries.isEmpty()) {
            return List.of();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            String ruleKey = String.valueOf(entry.getKey());
            RateLimitRuleConfig config = fromJson(String.valueOf(entry.getValue()));
            if (config == null) {
                continue;
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("ruleKey", ruleKey);
            row.put("maxRequests", config.getMaxRequests());
            row.put("windowSeconds", config.getWindowSeconds());
            row.put("enabled", config.getEnabled());
            result.add(row);
        }

        result.sort(Comparator.comparing(item -> String.valueOf(item.get("ruleKey"))));
        return result;
    }

    public Map<String, Object> upsertRuleConfig(String ruleKey, long maxRequests, long windowSeconds, boolean ruleEnabled) {
        RateLimitRuleConfig config = new RateLimitRuleConfig(ruleKey, maxRequests, windowSeconds, ruleEnabled);
        stringRedisTemplate.opsForHash().put(RULE_CONFIG_HASH_KEY, ruleKey, toJson(config));

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("ruleKey", ruleKey);
        row.put("maxRequests", maxRequests);
        row.put("windowSeconds", windowSeconds);
        row.put("enabled", ruleEnabled);
        return row;
    }

    public void deleteRuleConfig(String ruleKey) {
        stringRedisTemplate.opsForHash().delete(RULE_CONFIG_HASH_KEY, ruleKey);
    }

    public List<Map<String, Object>> listCounterSnapshots(int limit) {
        Set<String> keys = stringRedisTemplate.keys(COUNTER_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        keys.stream()
                .sorted()
                .limit(limit)
                .forEach(key -> {
                    String countText = stringRedisTemplate.opsForValue().get(key);
                    long currentCount = 0L;
                    if (countText != null && !countText.isBlank()) {
                        try {
                            currentCount = Long.parseLong(countText);
                        } catch (NumberFormatException ignored) {
                        }
                    }

                    Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
                    String suffix = key.substring(COUNTER_PREFIX.length());
                    int splitIndex = suffix.lastIndexOf(':');
                    String ruleKey = splitIndex > 0 ? suffix.substring(0, splitIndex) : suffix;
                    String requester = splitIndex > 0 ? suffix.substring(splitIndex + 1) : "unknown";

                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("counterKey", key);
                    item.put("ruleKey", ruleKey);
                    item.put("requester", requester);
                    item.put("currentCount", currentCount);
                    item.put("ttlSeconds", ttl == null ? -1 : ttl);
                    result.add(item);
                });

        return result;
    }

    private boolean allow(String key, long maxRequests, long windowSeconds) {
        try {
            Long value = stringRedisTemplate.opsForValue().increment(key);
            if (value == null) {
                return true;
            }
            if (value == 1L) {
                stringRedisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
            }
            return value <= maxRequests;
        } catch (Exception ex) {
            // Fail-open to avoid Redis transient errors causing full outage.
            return true;
        }
    }

    private RateLimitRuleConfig getRuleConfig(String ruleKey) {
        Object value = stringRedisTemplate.opsForHash().get(RULE_CONFIG_HASH_KEY, ruleKey);
        if (value == null) {
            return null;
        }
        return fromJson(String.valueOf(value));
    }

    private String toJson(RateLimitRuleConfig config) {
        try {
            return objectMapper.writeValueAsString(config);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to serialize rate-limit config", ex);
        }
    }

    private RateLimitRuleConfig fromJson(String text) {
        try {
            return objectMapper.readValue(text, RateLimitRuleConfig.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    public record EffectiveRule(String ruleKey, long maxRequests, long windowSeconds, boolean enabled) {
    }
}
