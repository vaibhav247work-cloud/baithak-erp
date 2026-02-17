package com.baithak.security.aspect;

import com.baithak.common.exception.BusinessException;
import com.baithak.security.annotation.RoleRequired;
import com.baithak.security.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;

/**
 * AOP Aspect that enforces @RoleRequired annotation.
 * Checks if the current authenticated user has at least one of the required
 * roles.
 */
@Slf4j
@Aspect
@Component
public class RoleRequiredAspect {

    @Before("@annotation(roleRequired)")
    public void checkRole(JoinPoint joinPoint, RoleRequired roleRequired) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Unauthorized", "Authentication required");
        }

        String[] requiredRoles = roleRequired.value();
        Set<String> userRoles = user.getRoleNames();

        boolean hasRole = Arrays.stream(requiredRoles).anyMatch(userRoles::contains);

        if (!hasRole) {
            log.warn("Access denied for user {} — required: {}, has: {}",
                    user.getEmail(), Arrays.toString(requiredRoles), userRoles);
            throw new BusinessException(HttpStatus.FORBIDDEN, "Forbidden",
                    "You don't have the required role to access this resource");
        }
    }
}
