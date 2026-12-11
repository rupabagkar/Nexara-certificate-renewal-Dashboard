package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.dto.AuditTrailPostRequest;
import com.nexaracertificaterenewaldashboard.api.service.AuditTrailService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/audit-trail - generated from the API contracts. */
@RestController
public class AuditTrailController {
  private final AuditTrailService auditTrailService;

  public AuditTrailController(AuditTrailService auditTrailService) {
    this.auditTrailService = auditTrailService;
  }

  @PostMapping("/api/v1/audit-trail")
  public ResponseEntity<Object> post(@Valid @RequestBody(required = false) AuditTrailPostRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, AuditTrailPostRequest::empty).toMap();
    return ApiSupport.respond(auditTrailService.post(body, params, query), true);
  }

  @GetMapping("/api/v1/audit-trail")
  public ResponseEntity<Object> get(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(auditTrailService.get(Map.of(), params, query), false);
  }
}
