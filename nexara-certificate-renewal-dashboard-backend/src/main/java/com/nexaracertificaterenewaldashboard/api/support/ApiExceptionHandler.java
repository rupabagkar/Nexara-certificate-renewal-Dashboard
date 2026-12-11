// agent-studio-fingerprint: 5e5144fba23c24bba901cf8c0f0e2c78f199f646ba0c0a0071c8a00d5895113b
package com.nexaracertificaterenewaldashboard.api.support;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** ApiException answers - the body and status the engine's respond() gives a failed result. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {
  @ExceptionHandler(ApiException.class)
  public ResponseEntity<Object> failed(ApiException e) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("success", false);
    body.put("error", e.error());
    body.put("message", e.getMessage());
    return ResponseEntity.status(HttpStatus.valueOf(e.status())).body(body);
  }
}
