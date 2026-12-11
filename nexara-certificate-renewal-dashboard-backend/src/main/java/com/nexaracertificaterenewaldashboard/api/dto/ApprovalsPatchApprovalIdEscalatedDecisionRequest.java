package com.nexaracertificaterenewaldashboard.api.dto;

import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import java.util.LinkedHashMap;
import java.util.Map;

/** Request body of PATCH /api/v1/approvals/{approvalId}/escalated-decision - generated from the API contract. */
public record ApprovalsPatchApprovalIdEscalatedDecisionRequest(
    String decision,

    String decidedBy,

    String comment
) {
  /** Fields in contract order (JSON name per record component), for error ordering. */
  public static final String[][] FIELDS = { { "decision", "decision" }, { "decidedBy", "decidedBy" }, { "comment", "comment" } };

  /** What a value of the wrong JSON type is told, per field. */
  public static final Map<String, String> TYPE_PROBLEMS = Map.ofEntries(Map.entry("decision", "decision must be a string"), Map.entry("decidedBy", "decidedBy must be a string"), Map.entry("comment", "comment must be a string"));

  /** Each field's JSON kind, to find every wrong type in the body as sent ("number!": blank text is not a number). */
  public static final Map<String, String> KINDS = Map.ofEntries(Map.entry("decision", "string"), Map.entry("decidedBy", "string"), Map.entry("comment", "string"));

  /** The request with no body sent. */
  public static ApprovalsPatchApprovalIdEscalatedDecisionRequest empty() {
    return new ApprovalsPatchApprovalIdEscalatedDecisionRequest(null, null, null);
  }

  /** The fields sent, as the service's input. */
  public Map<String, Object> toMap() {
    Map<String, Object> body = new LinkedHashMap<>();
    if (decision != null) body.put("decision", decision);
    if (decidedBy != null) body.put("decidedBy", decidedBy);
    if (comment != null) body.put("comment", comment);
    return body;
  }
}
