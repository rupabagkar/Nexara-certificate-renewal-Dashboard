package com.nexaracertificaterenewaldashboard.api.dto;

import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import java.util.LinkedHashMap;
import java.util.Map;

/** Request body of POST /api/v1/escalations/tier1/trigger - generated from the API contract. */
public record EscalationsPostTier1TriggerRequest(
    String evaluationTimestamp
) {
  /** Fields in contract order (JSON name per record component), for error ordering. */
  public static final String[][] FIELDS = { { "evaluationTimestamp", "evaluationTimestamp" } };

  /** What a value of the wrong JSON type is told, per field. */
  public static final Map<String, String> TYPE_PROBLEMS = Map.ofEntries(Map.entry("evaluationTimestamp", "evaluationTimestamp must be a string"));

  /** Each field's JSON kind, to find every wrong type in the body as sent ("number!": blank text is not a number). */
  public static final Map<String, String> KINDS = Map.ofEntries(Map.entry("evaluationTimestamp", "string"));

  /** The request with no body sent. */
  public static EscalationsPostTier1TriggerRequest empty() {
    return new EscalationsPostTier1TriggerRequest(null);
  }

  /** The fields sent, as the service's input. */
  public Map<String, Object> toMap() {
    Map<String, Object> body = new LinkedHashMap<>();
    if (evaluationTimestamp != null) body.put("evaluationTimestamp", evaluationTimestamp);
    return body;
  }
}
