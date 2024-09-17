package com.skippit.validation.constraints;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IbanValidationImpl.class)
public @interface IbanValidation {
    String message() default "IBAN is not valid";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
