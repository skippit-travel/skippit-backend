package com.skippit.validation.constraints;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = HasEnglishTextImpl.class)
public @interface HasEnglishText {
    String message() default "textEN.null";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
