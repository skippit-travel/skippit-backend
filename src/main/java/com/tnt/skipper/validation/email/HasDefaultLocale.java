package com.tnt.skipper.validation.email;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author TnT
 */
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = com.tnt.skipper.validation.email.HasDefaultLocaleImpl.class)
public @interface HasDefaultLocale {
	String message() default "email.translations.default.locale.null";
	Class<?>[] groups() default {};
	Class<? extends Payload>[] payload() default {};
}