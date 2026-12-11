package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.ApprovalsStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiException;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RuleNotifications;
import com.nexaracertificaterenewaldashboard.api.support.RuleSupport;
import com.nexaracertificaterenewaldashboard.api.support.SampleData;
import com.nexaracertificaterenewaldashboard.api.support.Store;
import com.nexaracertificaterenewaldashboard.api.support.Stores;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/approvals - generated from the API contracts. */
@Service
public class ApprovalsService {
  private static final Logger LOG = LoggerFactory.getLogger(ApprovalsService.class);
  private final ApprovalsStore approvalsStore;

  public ApprovalsService(ApprovalsStore approvalsStore) {
    this.approvalsStore = approvalsStore;
  }

  public Map<String, Object> postApprovalIdValidateDecision(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("approvalId"));
    LOG.info("approvals validate-decision: id={}", id == null ? null : id.replace('\n', '_').replace('\r', '_'));
    SampleData.storeInto(Stores.of("approvals"), "approvals");
    // business rules (story) POST /api/v1/approvals/{approvalId}/validate-decision - before the store call
    Map<String, Object> ruleResult = new LinkedHashMap<>();
    Map<String, Object> ruleRecord = RuleSupport.load(Stores.of("approvals"), id, "approvalId");
    String ruleOutcome = null;
    // conditions: the first one that matches decides; an error while evaluating answers the fail-safe
    String ruleVerdict;
    try {
      if (RuleSupport.matches(RuleSupport.requestValue(body, ruleRecord, "decisionSource"), List.of("human"))) ruleVerdict = "allow";
      else if (RuleSupport.matches(RuleSupport.requestValue(body, ruleRecord, "decisionSource"), List.of("system", "automated"))) ruleVerdict = "reject";
      else ruleVerdict = "reject";
    } catch (RuntimeException e) {
      LOG.error("validation engine error: {}", e.getMessage());
      ruleVerdict = "reject";
    }
    ruleOutcome = "reject".equals(ruleVerdict) ? "rejected" : "allowed";
    if ("reject".equals(ruleVerdict)) {
      // write "blocked auto-approval attempt" (POST /api/v1/audit-trail): up to 3 attempts, never dropped silently
      Map<String, Object> ruleWrite1 = new LinkedHashMap<>();
      ruleWrite1.put("action", "blocked auto-approval attempt");
      ruleWrite1.put("actorType", RuleSupport.actorType(body));
      ruleWrite1.put("actorId", RuleSupport.actor(body));
      ruleWrite1.put("certificateId", RuleSupport.value(body, ruleRecord, "certificateId"));
      ruleWrite1.put("certificateName", RuleSupport.value(body, ruleRecord, "certificateName"));
      ruleWrite1.put("outcome", ruleOutcome);
      ruleWrite1.put("metadata", RuleSupport.context("approvalId", RuleSupport.idOf(ruleRecord, "approvalId"), "POST /api/v1/approvals/{approvalId}/validate-decision"));
      ruleWrite1.put("timestamp", RuleSupport.now());
      RuleSupport.write(Stores.of("audit-trails"), ruleWrite1, 3, "operations", "blocked auto-approval attempt");
      String ruleWhy = "decisionSource=" + RuleSupport.requestValue(body, ruleRecord, "decisionSource");
      LOG.warn("POST /api/v1/approvals/{approvalId}/validate-decision: rejected by the story's rules ({})", ruleWhy);
      throw new ApiException(409, "Conflict", "Rejected by the business rules: " + ruleWhy);
    }
    Map<String, Object> ruleAnswer = ApiSupport.recordAction(approvalsStore, id, body, ApiSupport.map(ApiSupport.data("ApprovalsService.postApprovalIdValidateDecision.action")), ApiSupport.map(ApiSupport.data("ApprovalsService.postApprovalIdValidateDecision.sample")), ApiSupport.list(ApiSupport.data("ApprovalsService.postApprovalIdValidateDecision.lookups")), null, "approval");
    // the rules let the request through: its answer names what it sent, and that it passed
    if (ruleAnswer != null && ruleAnswer.get("data") instanceof Map<?, ?> ruleData) {
      @SuppressWarnings("unchecked")
      Map<String, Object> ruleFields = (Map<String, Object>) ruleData;
      for (String ruleField : List.of("approvalId", "valid", "rejectionReason", "decisionSource")) if (ruleFields.get(ruleField) == null && body != null && body.get(ruleField) != null) ruleFields.put(ruleField, body.get(ruleField));
      ruleFields.put("valid", true);
    }
    return ruleAnswer;
  }

  public Map<String, Object> postApprovalIdDecision(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("approvalId"));
    LOG.info("approvals decision: id={}", id == null ? null : id.replace('\n', '_').replace('\r', '_'));
    return ApiSupport.recordAction(approvalsStore, id, body, ApiSupport.map(ApiSupport.data("ApprovalsService.postApprovalIdDecision.action")), ApiSupport.map(ApiSupport.data("ApprovalsService.postApprovalIdDecision.sample")), ApiSupport.list(ApiSupport.data("ApprovalsService.postApprovalIdDecision.lookups")), com.nexaracertificaterenewaldashboard.api.support.Stores.of("audit-trails"), "approval");
  }

  public Map<String, Object> patchApprovalIdEscalatedDecision(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("approvalId"));
    LOG.info("approvals escalated-decision: id={}", id == null ? null : id.replace('\n', '_').replace('\r', '_'));
    return ApiSupport.recordAction(approvalsStore, id, body, ApiSupport.map(ApiSupport.data("ApprovalsService.patchApprovalIdEscalatedDecision.action")), ApiSupport.map(ApiSupport.data("ApprovalsService.patchApprovalIdEscalatedDecision.sample")), ApiSupport.list(ApiSupport.data("ApprovalsService.patchApprovalIdEscalatedDecision.lookups")), com.nexaracertificaterenewaldashboard.api.support.Stores.of("audit-trails"), "approval");
  }

  public Map<String, Object> getApprovalId(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("approvalId"));
    Map<String, Object> record = approvalsStore.findById(id);
    if (record == null && id != null) record = approvalsStore.findByField("approvalId", id);
    if (record != null) return ApiSupport.ok(record);
    // sample data only while the table has no records at all, or for an id the design's rows show: another unknown id among stored records is not found
    if (!approvalsStore.mockWhenEmpty() || (record == null && !approvalsStore.findAll(Map.of()).isEmpty() && ApiSupport.lookup(ApiSupport.list(ApiSupport.data("ApprovalsService.getApprovalId.lookups")), id).isEmpty())) return ApiSupport.fail("approval not found");
    Map<String, Object> data = ApiSupport.map(ApiSupport.data("ApprovalsService.getApprovalId.example"));
    data.putAll(ApiSupport.lookup(ApiSupport.list(ApiSupport.data("ApprovalsService.getApprovalId.lookups")), id));
    if (id != null) data.put("approvalId", id);
    Map<String, Object> result = ApiSupport.ok(data);
    result.put("mockData", true);
    return result;
  }

  public Map<String, Object> getApprovalIdEscalated(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("approvalId"));
    Map<String, Object> record = approvalsStore.findById(id);
    if (record == null && id != null) record = approvalsStore.findByField("approvalId", id);
    if (record != null) return ApiSupport.ok(record);
    // sample data only while the table has no records at all, or for an id the design's rows show: another unknown id among stored records is not found
    if (!approvalsStore.mockWhenEmpty() || (record == null && !approvalsStore.findAll(Map.of()).isEmpty() && ApiSupport.lookup(ApiSupport.list(ApiSupport.data("ApprovalsService.getApprovalIdEscalated.lookups")), id).isEmpty())) return ApiSupport.fail("approval not found");
    Map<String, Object> data = ApiSupport.map(ApiSupport.data("ApprovalsService.getApprovalIdEscalated.example"));
    data.putAll(ApiSupport.lookup(ApiSupport.list(ApiSupport.data("ApprovalsService.getApprovalIdEscalated.lookups")), id));
    if (id != null) data.put("approvalId", id);
    Map<String, Object> result = ApiSupport.ok(data);
    result.put("mockData", true);
    return result;
  }
}
