package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.EscalationsStore;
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

/** Business logic for /api/escalations - generated from the API contracts. */
@Service
public class EscalationsService {
  private static final Logger LOG = LoggerFactory.getLogger(EscalationsService.class);
  private final EscalationsStore escalationsStore;

  public EscalationsService(EscalationsStore escalationsStore) {
    this.escalationsStore = escalationsStore;
  }

  public Map<String, Object> postTier2Trigger(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    SampleData.storeInto(Stores.of("approvals"), "approvals");
    // business rules (story) POST /api/v1/escalations/tier2/trigger - scheduled job EscalationJob: the body of this contract's service method
    Map<String, Object> ruleResult = new LinkedHashMap<>();
    List<Map<String, Object>> ruleItems = new ArrayList<>();
    int ruleEvaluated = 0;
    int ruleFailed = 0;
    // threshold: env TIER2_THRESHOLD_HOURS, else the config's tier2ThresholdHours, else 24 h
    double ruleHours = RuleSupport.thresholdHours("TIER2_THRESHOLD_HOURS", () -> ApiSupport.map(ApiSupport.data("EscalationsService.getConfig.payload")), "tier2ThresholdHours", 24.0, "config retrieval failure");
    Store ruleStore = Stores.of("approvals");
    try {
      for (Map<String, Object> ruleRecord : ruleStore.findAll(new HashMap<>())) {
        String ruleStatusField = RuleSupport.statusField(ruleRecord, "status");
        Object ruleCurrent = ruleRecord.get(ruleStatusField);
        if (!RuleSupport.statusIn(ruleCurrent, List.of("Pending Approval", "Escalated - Tier 1"), true)) continue;
        if (RuleSupport.matches(ruleCurrent, List.of("Escalated - Tier 2"))) continue;
        Double ruleLeft = RuleSupport.hoursUntil(ruleRecord.get("expiryDate"));
        if (ruleLeft == null || ruleLeft > ruleHours) continue; // more than ruleHours before the date (a past date qualifies)
        ruleEvaluated++;
        try {
          String ruleOutcome = null;
          String ruleStatus = "Escalated - Tier 2";
          // state change: the record's status field
          Map<String, Object> ruleChange = new LinkedHashMap<>();
          ruleChange.put(ruleStatusField, ruleStatus);
          ruleStore.update(RuleSupport.idOf(ruleRecord, null), ruleChange);
          ruleRecord.put(ruleStatusField, ruleStatus);
          ruleOutcome = ruleStatus;
          // write "tier-2 escalation record" (POST /api/v1/audit-trail): up to 3 attempts, never dropped silently
          Map<String, Object> ruleWrite1 = new LinkedHashMap<>();
          ruleWrite1.put("action", "tier-2 escalation record");
          ruleWrite1.put("actorType", "System");
          ruleWrite1.put("actorId", "System");
          ruleWrite1.put("certificateId", RuleSupport.value(body, ruleRecord, "certificateId"));
          ruleWrite1.put("certificateName", RuleSupport.value(body, ruleRecord, "certificateName"));
          ruleWrite1.put("outcome", ruleOutcome);
          ruleWrite1.put("metadata", RuleSupport.context("approvalId", RuleSupport.idOf(ruleRecord, "approvalId"), "POST /api/v1/escalations/tier2/trigger"));
          ruleWrite1.put("timestamp", RuleSupport.now());
          RuleSupport.write(Stores.of("audit-trails"), ruleWrite1, 3, "operations", "tier-2 escalation record");
          RuleNotifications.send(List.of("Platform Owner", "IT Operations Lead"), "high", "notification", RuleSupport.message("approval", RuleSupport.idOf(ruleRecord, "approvalId"), ruleOutcome), "POST /api/v1/escalations/tier2/trigger", RuleSupport.idOf(ruleRecord, "approvalId"));
          ruleItems.add(ruleRecord);
        } catch (RuntimeException e) {
          ruleFailed++;
          LOG.error("tier-2 escalation error: {} {}: {}", "approval", RuleSupport.idOf(ruleRecord, "approvalId"), e.getMessage());
        }
      }
    } catch (RuntimeException e) {
      RuleSupport.consecutive("POST /api/v1/escalations/tier2/trigger", true, 3, List.of("operations team"), "EscalationJob");
      LOG.error("tier-2 escalation error: {} - retried on the next scheduled cycle", e.getMessage());
      throw e;
    }
    RuleSupport.consecutive("POST /api/v1/escalations/tier2/trigger", ruleFailed > 0, 3, List.of("operations team"), "EscalationJob");
    ruleResult.put("items", ruleItems);
    ruleResult.put("evaluated", ruleEvaluated);
    ruleResult.put("changed", ruleItems.size());
    ruleResult.put("failed", ruleFailed);
    LOG.info("EscalationJob POST /api/v1/escalations/tier2/trigger: {} evaluated, {} changed, {} failed", ruleEvaluated, ruleItems.size(), ruleFailed);
    Map<String, Object> ruleAnswer = new LinkedHashMap<>();
    List<Map<String, Object>> ruleRows = new ArrayList<>();
    for (Map<String, Object> ruleItem : ruleItems) {
      Map<String, Object> ruleRow = new LinkedHashMap<>();
      ruleRow.put("approvalId", RuleSupport.idOf(ruleItem, "approvalId"));
      ruleRow.put("certificateName", RuleSupport.value(null, ruleItem, "certificateName"));
      ruleRow.put("notifiedRecipients", "Platform Owner, IT Operations Lead");
      ruleRow.put("priority", "HIGH");
      ruleRow.put("escalationTier", 2);
      ruleRow.put("triggeredAt", RuleSupport.now());
      ruleRows.add(ruleRow);
    }
    ruleAnswer.put("escalationsTriggered", ruleRows);
    ruleAnswer.put("totalEvaluated", ruleEvaluated);
    ruleAnswer.put("totalEscalated", ruleItems.size());
    return ApiSupport.ok(ruleAnswer);
  }

  public Map<String, Object> postTier1Trigger(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    SampleData.storeInto(Stores.of("approvals"), "approvals");
    // business rules (story) POST /api/v1/escalations/tier1/trigger - scheduled job EscalationJob: the body of this contract's service method
    Map<String, Object> ruleResult = new LinkedHashMap<>();
    List<Map<String, Object>> ruleItems = new ArrayList<>();
    int ruleEvaluated = 0;
    int ruleFailed = 0;
    // threshold: env TIER1_THRESHOLD_HOURS, else the config's tier1ThresholdHours, else 72 h
    double ruleHours = RuleSupport.thresholdHours("TIER1_THRESHOLD_HOURS", () -> ApiSupport.map(ApiSupport.data("EscalationsService.getConfig.payload")), "tier1ThresholdHours", 72.0, "config retrieval failure");
    Store ruleStore = Stores.of("approvals");
    try {
      for (Map<String, Object> ruleRecord : ruleStore.findAll(new HashMap<>())) {
        String ruleStatusField = RuleSupport.statusField(ruleRecord, "status");
        Object ruleCurrent = ruleRecord.get(ruleStatusField);
        if (!RuleSupport.statusIn(ruleCurrent, List.of("Pending Approval"), true)) continue;
        if (RuleSupport.matches(ruleCurrent, List.of("Escalated - Tier 1"))) continue;
        Double ruleLeft = RuleSupport.hoursUntil(ruleRecord.get("expiryDate"));
        if (ruleLeft == null || ruleLeft > ruleHours) continue; // more than ruleHours before the date (a past date qualifies)
        ruleEvaluated++;
        try {
          String ruleOutcome = null;
          String ruleStatus = "Escalated - Tier 1";
          // state change: the record's status field
          Map<String, Object> ruleChange = new LinkedHashMap<>();
          ruleChange.put(ruleStatusField, ruleStatus);
          ruleStore.update(RuleSupport.idOf(ruleRecord, null), ruleChange);
          ruleRecord.put(ruleStatusField, ruleStatus);
          ruleOutcome = ruleStatus;
          // write "escalation record" (POST /api/v1/audit-trail): up to 3 attempts, never dropped silently
          Map<String, Object> ruleWrite1 = new LinkedHashMap<>();
          ruleWrite1.put("action", "escalation record");
          ruleWrite1.put("actorType", "System");
          ruleWrite1.put("actorId", "System");
          ruleWrite1.put("certificateId", RuleSupport.value(body, ruleRecord, "certificateId"));
          ruleWrite1.put("certificateName", RuleSupport.value(body, ruleRecord, "certificateName"));
          ruleWrite1.put("outcome", ruleOutcome);
          ruleWrite1.put("metadata", RuleSupport.context("approvalId", RuleSupport.idOf(ruleRecord, "approvalId"), "POST /api/v1/escalations/tier1/trigger"));
          ruleWrite1.put("timestamp", RuleSupport.now());
          RuleSupport.write(Stores.of("audit-trails"), ruleWrite1, 3, "operations", "escalation record");
          RuleNotifications.send(List.of("Platform Owner"), "normal", "notification", RuleSupport.message("approval", RuleSupport.idOf(ruleRecord, "approvalId"), ruleOutcome), "POST /api/v1/escalations/tier1/trigger", RuleSupport.idOf(ruleRecord, "approvalId"));
          ruleItems.add(ruleRecord);
        } catch (RuntimeException e) {
          ruleFailed++;
          LOG.error("escalation engine error: {} {}: {}", "approval", RuleSupport.idOf(ruleRecord, "approvalId"), e.getMessage());
        }
      }
    } catch (RuntimeException e) {
      RuleSupport.consecutive("POST /api/v1/escalations/tier1/trigger", true, 3, List.of("operations team"), "EscalationJob");
      LOG.error("escalation engine error: {} - retried on the next scheduled cycle", e.getMessage());
      throw e;
    }
    RuleSupport.consecutive("POST /api/v1/escalations/tier1/trigger", ruleFailed > 0, 3, List.of("operations team"), "EscalationJob");
    ruleResult.put("items", ruleItems);
    ruleResult.put("evaluated", ruleEvaluated);
    ruleResult.put("changed", ruleItems.size());
    ruleResult.put("failed", ruleFailed);
    LOG.info("EscalationJob POST /api/v1/escalations/tier1/trigger: {} evaluated, {} changed, {} failed", ruleEvaluated, ruleItems.size(), ruleFailed);
    Map<String, Object> ruleAnswer = new LinkedHashMap<>();
    List<Map<String, Object>> ruleRows = new ArrayList<>();
    for (Map<String, Object> ruleItem : ruleItems) {
      Map<String, Object> ruleRow = new LinkedHashMap<>();
      ruleRow.put("approvalId", RuleSupport.idOf(ruleItem, "approvalId"));
      ruleRow.put("certificateName", RuleSupport.value(null, ruleItem, "certificateName"));
      ruleRow.put("escalatedTo", "Platform Owner");
      ruleRow.put("escalationTier", RuleSupport.value(null, ruleItem, "escalationTier"));
      ruleRow.put("triggeredAt", RuleSupport.now());
      ruleRows.add(ruleRow);
    }
    ruleAnswer.put("escalationsTriggered", ruleRows);
    ruleAnswer.put("totalEvaluated", ruleEvaluated);
    ruleAnswer.put("totalEscalated", ruleItems.size());
    return ApiSupport.ok(ruleAnswer);
  }

  public Map<String, Object> getConfig(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    return ApiSupport.map(ApiSupport.data("EscalationsService.getConfig.payload"));
  }
}
