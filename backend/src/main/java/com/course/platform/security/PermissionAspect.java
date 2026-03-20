package com.course.platform.security;

import com.course.platform.context.RequestContext;
import com.course.platform.enums.PermissionCode;
import com.course.platform.enums.RoleType;
import com.course.platform.exception.BizException;
import com.course.platform.model.User;
import com.course.platform.service.AuthService;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class PermissionAspect {

    private final AuthService authService;

    public PermissionAspect(AuthService authService) {
        this.authService = authService;
    }

    @Before("@annotation(requirePermission)")
    public void checkPermission(RequirePermission requirePermission) {
        User current = RequestContext.getUser();
        if (current == null) {
            throw new BizException(4010, "未登录");
        }
        PermissionCode permissionCode = requirePermission.value();
        if (!authService.hasPermission(current.getId(), permissionCode)) {
            throw new BizException(4031, "权限不足: " + permissionCode.name());
        }
    }

    @Before("@annotation(requireRole)")
    public void checkRoleOnMethod(RequireRole requireRole) {
        doRoleCheck(requireRole);
    }

    @Before("@within(requireRole)")
    public void checkRoleOnClass(RequireRole requireRole) {
        doRoleCheck(requireRole);
    }

    private void doRoleCheck(RequireRole requireRole) {
        User current = RequestContext.getUser();
        if (current == null) {
            throw new BizException(4010, "未登录");
        }
        RoleType role = current.getRole();
        boolean allowed = Arrays.stream(requireRole.value()).anyMatch(item -> item == role);
        if (!allowed) {
            throw new BizException(4030, "角色无权访问");
        }
    }
}
