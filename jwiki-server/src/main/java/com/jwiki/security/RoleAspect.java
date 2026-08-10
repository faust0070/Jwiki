package com.jwiki.security;

import com.jwiki.common.BusinessException;
import cn.hutool.core.util.ArrayUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class RoleAspect {

    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint pjp, RequireRole requireRole) throws Throwable {
        String currentRole = UserContext.getRole();
        if (currentRole == null) {
            throw BusinessException.unauthorized("Not logged in");
        }
        if (!ArrayUtil.contains(requireRole.value(), currentRole)) {
            throw BusinessException.forbidden("Permission denied");
        }
        return pjp.proceed();
    }
}
