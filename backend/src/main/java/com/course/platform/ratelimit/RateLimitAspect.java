package com.course.platform.ratelimit;

import com.course.platform.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class RateLimitAspect {

    private final RateLimitService rateLimitService;

    public RateLimitAspect(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Before("@annotation(rateLimit)")
    public void checkLimit(RateLimit rateLimit) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        String requester = rateLimitService.resolveRequester(request.getRemoteAddr());
        RateLimitService.EffectiveRule rule = rateLimitService.resolveRule(
                rateLimit.key(),
                request.getRequestURI(),
                rateLimit.maxRequests(),
                rateLimit.windowSeconds()
        );

        boolean allowed = rateLimitService.allow(rule, requester);
        if (!allowed) {
            throw new BizException(4290, "请求过于频繁，请稍后重试");
        }
    }
}
