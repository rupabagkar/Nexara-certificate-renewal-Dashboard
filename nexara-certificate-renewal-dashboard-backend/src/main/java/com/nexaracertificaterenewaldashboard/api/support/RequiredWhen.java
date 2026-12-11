package com.nexaracertificaterenewaldashboard.api.support;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A field required (blank counting as missing) while another field holds a value, any case; reported on that field. */
@Documented
@Constraint(validatedBy = RequiredWhen.Check.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(RequiredWhen.List.class)
public @interface RequiredWhen {
  String field();

  String other();

  String value();

  String message();

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  /** Several such rules on one record. */
  @Documented
  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.RUNTIME)
  @interface List {
    RequiredWhen[] value();
  }

  /** The check. */
  class Check implements ConstraintValidator<RequiredWhen, Record> {
    private RequiredWhen rule;

    @Override
    public void initialize(RequiredWhen rule) {
      this.rule = rule;
    }

    @Override
    public boolean isValid(Record request, ConstraintValidatorContext context) {
      if (request == null) return true;
      if (!(component(request, rule.other()) instanceof String other) || !other.equalsIgnoreCase(rule.value())) return true;
      Object value = component(request, rule.field());
      if (value != null && !(value instanceof String s && s.isEmpty())) return true;
      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate(rule.message().replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}").replace("$", "\\$"))
          .addPropertyNode(rule.field()).addConstraintViolation();
      return false;
    }

    private static Object component(Record request, String name) {
      for (var c : request.getClass().getRecordComponents()) {
        if (!c.getName().equals(name)) continue;
        try {
          return c.getAccessor().invoke(request);
        } catch (ReflectiveOperationException e) {
          return null;
        }
      }
      return null;
    }
  }
}
