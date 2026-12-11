package com.nexaracertificaterenewaldashboard.api.controller;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** The contract-derived OpenAPI document that /api-docs (Swagger UI) shows. */
@RestController
public class ApiDocsController {
  @GetMapping(value = "/openapi.json", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<String> openApi() throws java.io.IOException {
    try (InputStream in = ApiDocsController.class.getResourceAsStream("/openapi.json")) {
      if (in == null) return ResponseEntity.notFound().build();
      return ResponseEntity.ok(new String(in.readAllBytes(), StandardCharsets.UTF_8));
    }
  }
}
