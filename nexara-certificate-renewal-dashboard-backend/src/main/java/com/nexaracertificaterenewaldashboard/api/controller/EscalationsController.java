package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.dto.EscalationsPostTier1TriggerRequest;
import com.nexaracertificaterenewaldashboard.api.dto.EscalationsPostTier2TriggerRequest;
import com.nexaracertificaterenewaldashboard.api.service.EscalationsService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/escalations - generated from the API contracts. */
@RestController
public class EscalationsController {
  private final EscalationsService escalationsService;

  public EscalationsController(EscalationsService escalationsService) {
    this.escalationsService = escalationsService;
  }

  @PostMapping("/api/v1/escalations/tier2/trigger")
  public ResponseEntity<Object> postTier2Trigger(@Valid @RequestBody(required = false) EscalationsPostTier2TriggerRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, EscalationsPostTier2TriggerRequest::empty).toMap();
    return ApiSupport.respond(escalationsService.postTier2Trigger(body, params, query), false);
  }

  @PostMapping("/api/v1/escalations/tier1/trigger")
  public ResponseEntity<Object> postTier1Trigger(@Valid @RequestBody(required = false) EscalationsPostTier1TriggerRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, EscalationsPostTier1TriggerRequest::empty).toMap();
    return ApiSupport.respond(escalationsService.postTier1Trigger(body, params, query), false);
  }

  @GetMapping("/api/v1/escalations/config")
  public ResponseEntity<Object> getConfig(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(escalationsService.getConfig(Map.of(), params, query), false);
  }
}
