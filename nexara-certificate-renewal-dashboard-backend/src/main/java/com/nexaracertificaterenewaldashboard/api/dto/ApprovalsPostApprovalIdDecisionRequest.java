package com.nexaracertificaterenewaldashboard.api.dto;

import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import com.nexaracertificaterenewaldashboard.api.support.RequiredWhen;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;

/** Request body of POST /api/v1/approvals/{approvalId}/decision - generated from the API contract. */
@RequiredWhen(field = "approverComment", other = "decision", value = "Reject", message = "Approver Comment is required")
public record ApprovalsPostApprovalIdDecisionRequest(
    String decision,

    @Size(max = 480, message = "Approver Comment length must be less than or equal to 480 characters long")
    String approverComment
) {
  /** Fields in contract order (JSON name per record component), for error ordering. */
  public static final String[][] FIELDS = { { "decision", "decision" }, { "approverComment", "approverComment" } };

  /** What a value of the wrong JSON type is told, per field. */
  public static final Map<String, String> TYPE_PROBLEMS = Map.ofEntries(Map.entry("decision", "decision must be a string"), Map.entry("approverComment", "Approver Comment must be a string"));

  /** Each field's JSON kind, to find every wrong type in the body as sent ("number!": blank text is not a number). */
  public static final Map<String, String> KINDS = Map.ofEntries(Map.entry("decision", "string"), Map.entry("approverComment", "string"));

  /** The request with no body sent. */
  public static ApprovalsPostApprovalIdDecisionRequest empty() {
    return new ApprovalsPostApprovalIdDecisionRequest(null, null);
  }

  /** The fields sent, as the service's input. */
  public Map<String, Object> toMap() {
    Map<String, Object> body = new LinkedHashMap<>();
    if (decision != null) body.put("decision", decision);
    if (approverComment != null) body.put("approverComment", approverComment);
    return body;
  }
}
