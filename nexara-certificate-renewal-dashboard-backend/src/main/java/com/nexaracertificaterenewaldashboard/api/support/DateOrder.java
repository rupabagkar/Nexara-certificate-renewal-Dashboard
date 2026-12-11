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
import java.time.Instant;

/** One date field not before (or not after) another; reported on that field. */
@Documented
@Constraint(validatedBy = DateOrder.Check.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(DateOrder.List.class)
public @interface DateOrder {
  String field();

  String other();

  boolean notBefore();

  String message();

  /** The message when the other date cannot be read. */
  String unreadableMessage();

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  /** Several date rules on one record. */
  @Documented
  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.RUNTIME)
  @interface List {
    DateOrder[] value();
  }

  /** The check. */
  class Check implements ConstraintValidator<DateOrder, Record> {
    private DateOrder rule;

    @Override
    public void initialize(DateOrder rule) {
      this.rule = rule;
    }

    @Override
    public boolean isValid(Record request, ConstraintValidatorContext context) {
      if (request == null) return true;
      Object value = component(request, rule.field());
      if (value == null) return true;
      Instant date = RequestValidation.toInstant(value);
      if (date == null) return true; // the field's own date check reports it
      Instant other = RequestValidation.toInstant(component(request, rule.other()));
      String message = other == null ? rule.unreadableMessage()
          : (rule.notBefore() ? (date.isBefore(other) ? rule.message() : null) : (date.isAfter(other) ? rule.message() : null));
      if (message == null) return true;
      context.disableDefaultConstraintViolation();
      context.buildConstraintViolationWithTemplate(message.replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}").replace("$", "\\$"))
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
