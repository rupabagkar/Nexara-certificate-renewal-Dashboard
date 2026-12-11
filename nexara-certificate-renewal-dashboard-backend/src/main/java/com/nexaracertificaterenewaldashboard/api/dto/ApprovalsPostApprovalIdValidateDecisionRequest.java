package com.nexaracertificaterenewaldashboard.api.dto;

import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import java.util.LinkedHashMap;
import java.util.Map;

/** Request body of POST /api/v1/approvals/{approvalId}/validate-decision - generated from the API contract. */
public record ApprovalsPostApprovalIdValidateDecisionRequest(
    String decisionSource,

    String decision
) {
  /** Fields in contract order (JSON name per record component), for error ordering. */
  public static final String[][] FIELDS = { { "decisionSource", "decisionSource" }, { "decision", "decision" } };

  /** What a value of the wrong JSON type is told, per field. */
  public static final Map<String, String> TYPE_PROBLEMS = Map.ofEntries(Map.entry("decisionSource", "decisionSource must be a string"), Map.entry("decision", "decision must be a string"));

  /** Each field's JSON kind, to find every wrong type in the body as sent ("number!": blank text is not a number). */
  public static final Map<String, String> KINDS = Map.ofEntries(Map.entry("decisionSource", "string"), Map.entry("decision", "string"));

  /** The request with no body sent. */
  public static ApprovalsPostApprovalIdValidateDecisionRequest empty() {
    return new ApprovalsPostApprovalIdValidateDecisionRequest(null, null);
  }

  /** The fields sent, as the service's input. */
  public Map<String, Object> toMap() {
    Map<String, Object> body = new LinkedHashMap<>();
    if (decisionSource != null) body.put("decisionSource", decisionSource);
    if (decision != null) body.put("decision", decision);
    return body;
  }
}
