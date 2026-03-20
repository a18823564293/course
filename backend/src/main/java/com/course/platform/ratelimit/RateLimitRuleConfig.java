package com.course.platform.ratelimit;

public class RateLimitRuleConfig {

    private String ruleKey;
    private Long maxRequests;
    private Long windowSeconds;
    private Boolean enabled;

    public RateLimitRuleConfig() {
    }

    public RateLimitRuleConfig(String ruleKey, Long maxRequests, Long windowSeconds, Boolean enabled) {
        this.ruleKey = ruleKey;
        this.maxRequests = maxRequests;
        this.windowSeconds = windowSeconds;
        this.enabled = enabled;
    }

    public String getRuleKey() {
        return ruleKey;
    }

    public void setRuleKey(String ruleKey) {
        this.ruleKey = ruleKey;
    }

    public Long getMaxRequests() {
        return maxRequests;
    }

    public void setMaxRequests(Long maxRequests) {
        this.maxRequests = maxRequests;
    }

    public Long getWindowSeconds() {
        return windowSeconds;
    }

    public void setWindowSeconds(Long windowSeconds) {
        this.windowSeconds = windowSeconds;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
