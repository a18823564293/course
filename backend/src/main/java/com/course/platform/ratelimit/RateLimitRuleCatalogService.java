package com.course.platform.ratelimit;

import org.springframework.stereotype.Service;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RateLimitRuleCatalogService {

    private final RequestMappingHandlerMapping handlerMapping;
    private final RateLimitService rateLimitService;

    public RateLimitRuleCatalogService(RequestMappingHandlerMapping handlerMapping,
                                       RateLimitService rateLimitService) {
        this.handlerMapping = handlerMapping;
        this.rateLimitService = rateLimitService;
    }

    public List<Map<String, Object>> listRulesWithDefaults() {
        Map<String, Map<String, Object>> merged = new LinkedHashMap<>();

        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            RateLimit annotation = handlerMethod.getMethodAnnotation(RateLimit.class);
            if (annotation == null) {
                continue;
            }

            String path = entry.getKey().getPatternValues().stream().findFirst().orElse("");
            String ruleKey = rateLimitService.resolveRuleKey(annotation.key(), path);

            Map<String, Object> row = merged.computeIfAbsent(ruleKey, key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("ruleKey", key);
                item.put("path", path);
                item.put("defaultMaxRequests", annotation.maxRequests());
                item.put("defaultWindowSeconds", annotation.windowSeconds());
                item.put("maxRequests", annotation.maxRequests());
                item.put("windowSeconds", annotation.windowSeconds());
                item.put("enabled", true);
                item.put("overridden", false);
                return item;
            });

            if (!row.containsKey("path") || row.get("path") == null || String.valueOf(row.get("path")).isBlank()) {
                row.put("path", path);
            }
        }

        for (Map<String, Object> override : rateLimitService.listRuleConfigs()) {
            String ruleKey = String.valueOf(override.get("ruleKey"));
            Map<String, Object> row = merged.computeIfAbsent(ruleKey, key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("ruleKey", key);
                item.put("path", "");
                item.put("defaultMaxRequests", null);
                item.put("defaultWindowSeconds", null);
                return item;
            });

            row.put("maxRequests", override.get("maxRequests"));
            row.put("windowSeconds", override.get("windowSeconds"));
            row.put("enabled", override.get("enabled"));
            row.put("overridden", true);
        }

        List<Map<String, Object>> result = new ArrayList<>(merged.values());
        result.sort(Comparator.comparing(item -> String.valueOf(item.get("ruleKey"))));
        return result;
    }
}
