package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.service.CertificatesService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/certificates - generated from the API contracts. */
@RestController
public class CertificatesController {
  private final CertificatesService certificatesService;

  public CertificatesController(CertificatesService certificatesService) {
    this.certificatesService = certificatesService;
  }

  @GetMapping("/api/v1/certificates")
  public ResponseEntity<Object> get(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(certificatesService.get(Map.of(), params, query), false);
  }
}
