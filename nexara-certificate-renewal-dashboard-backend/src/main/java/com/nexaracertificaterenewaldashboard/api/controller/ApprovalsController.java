package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.dto.ApprovalsPatchApprovalIdEscalatedDecisionRequest;
import com.nexaracertificaterenewaldashboard.api.dto.ApprovalsPostApprovalIdDecisionRequest;
import com.nexaracertificaterenewaldashboard.api.dto.ApprovalsPostApprovalIdValidateDecisionRequest;
import com.nexaracertificaterenewaldashboard.api.service.ApprovalsService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/approvals - generated from the API contracts. */
@RestController
public class ApprovalsController {
  private final ApprovalsService approvalsService;

  public ApprovalsController(ApprovalsService approvalsService) {
    this.approvalsService = approvalsService;
  }

  @PostMapping("/api/v1/approvals/{approvalId}/validate-decision")
  public ResponseEntity<Object> postApprovalIdValidateDecision(@Valid @RequestBody(required = false) ApprovalsPostApprovalIdValidateDecisionRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, ApprovalsPostApprovalIdValidateDecisionRequest::empty).toMap();
    return ApiSupport.respond(approvalsService.postApprovalIdValidateDecision(body, params, query), false);
  }

  @PostMapping("/api/v1/approvals/{approvalId}/decision")
  public ResponseEntity<Object> postApprovalIdDecision(@Valid @RequestBody(required = false) ApprovalsPostApprovalIdDecisionRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, ApprovalsPostApprovalIdDecisionRequest::empty).toMap();
    return ApiSupport.respond(approvalsService.postApprovalIdDecision(body, params, query), false);
  }

  @PatchMapping("/api/v1/approvals/{approvalId}/escalated-decision")
  public ResponseEntity<Object> patchApprovalIdEscalatedDecision(@Valid @RequestBody(required = false) ApprovalsPatchApprovalIdEscalatedDecisionRequest request, @PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    Map<String, Object> body = RequestValidation.present(request, ApprovalsPatchApprovalIdEscalatedDecisionRequest::empty).toMap();
    return ApiSupport.respond(approvalsService.patchApprovalIdEscalatedDecision(body, params, query), false);
  }

  @GetMapping("/api/v1/approvals/{approvalId}")
  public ResponseEntity<Object> getApprovalId(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(approvalsService.getApprovalId(Map.of(), params, query), false);
  }

  @GetMapping("/api/v1/approvals/{approvalId}/escalated")
  public ResponseEntity<Object> getApprovalIdEscalated(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(approvalsService.getApprovalIdEscalated(Map.of(), params, query), false);
  }
}
