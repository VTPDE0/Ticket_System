package iu.piisj.eventmanager.accessmanagement;

import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Interceptor annotation for methods that require elevated access
 * (TESTMANAGER, REQUIREMENTS_ENGINEER, or ADMIN role).
 */
@InterceptorBinding
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface OrganizerOnly {
}
