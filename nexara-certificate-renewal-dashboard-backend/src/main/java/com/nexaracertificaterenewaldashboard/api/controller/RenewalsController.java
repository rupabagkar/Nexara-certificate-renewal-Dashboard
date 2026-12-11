package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.dto.RenewalsPostFailuresFailureIdRetryRequest;
import com.nexaracertificaterenewaldashboard.api.service.RenewalsService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/renewals - generated from the API contracts. */
@RestController
public class RenewalsController {
  private final RenewalsService renewalsService;

  public RenewalsController(RenewalsService renewalsService) {
    this.renewalsService = renewalsService;
  }

  @PostMapping("/api/v1/renewals/failures/{failureId}/retry")
  public ResponseEntity<Object> postFailuresFailureIdRetry(@Valid @RequestBody(required = false) RenewalsPostFailuresFailureIdRetryRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, RenewalsPostFailuresFailureIdRetryRequest::empty).toMap();
    return ApiSupport.respond(renewalsService.postFailuresFailureIdRetry(body, params, query), false);
  }

  @GetMapping("/api/v1/renewals/failures/{failureId}")
  public ResponseEntity<Object> getFailuresFailureId(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(renewalsService.getFailuresFailureId(Map.of(), params, query), false);
  }
}
