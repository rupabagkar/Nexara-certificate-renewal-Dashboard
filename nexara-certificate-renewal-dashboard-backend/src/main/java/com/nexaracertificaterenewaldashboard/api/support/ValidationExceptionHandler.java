package com.nexaracertificaterenewaldashboard.api.support;

import jakarta.validation.ConstraintViolation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Invalid request bodies, answered in the Express validation format (consulted before any other handler). */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ValidationExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Object> invalid(MethodArgumentNotValidException e) {
    List<ConstraintViolation<?>> violations = new ArrayList<>();
    for (ObjectError error : e.getBindingResult().getAllErrors()) {
      try {
        violations.add(error.unwrap(ConstraintViolation.class));
      } catch (IllegalArgumentException notBeanValidation) {
        // a binding error without a constraint behind it
      }
    }
    ResponseEntity<Object> whole = RequestValidation.wholeBody(e.getParameter().getParameterType(), null);
    return whole != null ? whole : RequestValidation.response(e.getParameter().getParameterType(), violations);
  }

  @ExceptionHandler(RequestValidation.Invalid.class)
  public ResponseEntity<Object> invalidEmpty(RequestValidation.Invalid e) {
    return e.response();
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Object> unreadable(HttpMessageNotReadableException e) {
    ResponseEntity<Object> typed = RequestValidation.typeProblem(e);
    if (typed != null) return typed;
    // Not a record field's type: the Express body parser's SyntaxError.
    String detail = e.getMessage() == null ? "" : e.getMessage().split("\\R")[0];
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("success", false);
    body.put("error", "SyntaxError");
    body.put("message", detail.isEmpty() ? "The request body is not valid JSON for this endpoint" : detail);
    return ResponseEntity.badRequest().body(body);
  }
}
