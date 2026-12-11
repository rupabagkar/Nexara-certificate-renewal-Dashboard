package com.nexaracertificaterenewaldashboard.api.dto;

import com.nexaracertificaterenewaldashboard.api.support.RequestValidation;
import java.util.LinkedHashMap;
import java.util.Map;

/** Request body of POST /api/v1/audit-trail - generated from the API contract. */
public record AuditTrailPostRequest(
    String action,

    String actorType,

    String actorId,

    String certificateId,

    String certificateName,

    String outcome,

    String metadata,

    String timestamp
) {
  /** Fields in contract order (JSON name per record component), for error ordering. */
  public static final String[][] FIELDS = { { "action", "action" }, { "actorType", "actorType" }, { "actorId", "actorId" }, { "certificateId", "certificateId" }, { "certificateName", "certificateName" }, { "outcome", "outcome" }, { "metadata", "metadata" }, { "timestamp", "timestamp" } };

  /** What a value of the wrong JSON type is told, per field. */
  public static final Map<String, String> TYPE_PROBLEMS = Map.ofEntries(Map.entry("action", "action must be a string"), Map.entry("actorType", "actorType must be a string"), Map.entry("actorId", "actorId must be a string"), Map.entry("certificateId", "certificateId must be a string"), Map.entry("certificateName", "certificateName must be a string"), Map.entry("outcome", "outcome must be a string"), Map.entry("metadata", "metadata must be a string"), Map.entry("timestamp", "timestamp must be a string"));

  /** Each field's JSON kind, to find every wrong type in the body as sent ("number!": blank text is not a number). */
  public static final Map<String, String> KINDS = Map.ofEntries(Map.entry("action", "string"), Map.entry("actorType", "string"), Map.entry("actorId", "string"), Map.entry("certificateId", "string"), Map.entry("certificateName", "string"), Map.entry("outcome", "string"), Map.entry("metadata", "string"), Map.entry("timestamp", "string"));

  /** The request with no body sent. */
  public static AuditTrailPostRequest empty() {
    return new AuditTrailPostRequest(null, null, null, null, null, null, null, null);
  }

  /** The fields sent, as the service's input. */
  public Map<String, Object> toMap() {
    Map<String, Object> body = new LinkedHashMap<>();
    if (action != null) body.put("action", action);
    if (actorType != null) body.put("actorType", actorType);
    if (actorId != null) body.put("actorId", actorId);
    if (certificateId != null) body.put("certificateId", certificateId);
    if (certificateName != null) body.put("certificateName", certificateName);
    if (outcome != null) body.put("outcome", outcome);
    if (metadata != null) body.put("metadata", metadata);
    if (timestamp != null) body.put("timestamp", timestamp);
    return body;
  }
}
