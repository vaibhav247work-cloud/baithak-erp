package com.baithak.security.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for role-based access control.
 * Can be placed on controller methods or classes.
 *
 * Usage:
 * @RoleRequired({"SUPER_ADMIN", "ADMIN"})
 * public ResponseEntity<...> someEndpoint() { ... }
 *
 * The user must have AT LEAST ONE of the specified roles.
 * Enforced by RoleRequiredAspect via AOP.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleRequired {
    String[] value() default {}; // Roles

    String[] permissions() default {}; // Granular custom permissions
}
