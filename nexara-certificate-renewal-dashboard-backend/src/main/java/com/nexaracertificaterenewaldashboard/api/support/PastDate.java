package com.nexaracertificaterenewaldashboard.api.support;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Instant;

/** A date before now (a date of birth); an absent or unreadable value is left to the other checks. */
@Documented
@Constraint(validatedBy = PastDate.Check.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PastDate {
  String message() default "must be in the past";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  /** The check. */
  class Check implements ConstraintValidator<PastDate, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
      Instant at = value == null ? null : RequestValidation.toInstant(value);
      return at == null || at.isBefore(Instant.now());
    }
  }
}
