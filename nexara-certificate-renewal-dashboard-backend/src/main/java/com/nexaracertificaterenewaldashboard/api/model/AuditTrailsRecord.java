// agent-studio-fingerprint: bce6b03453a86128aa9fe408d865ff9c1e428d544f08afa3418096b084b5beef
package com.nexaracertificaterenewaldashboard.api.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.nexaracertificaterenewaldashboard.api.support.ApiRecord;
import com.nexaracertificaterenewaldashboard.api.support.StoreValues;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * A audit_trails record as the API answers it - generated from the API contracts.
 * It answers the fields it was given, in their order (as the Express backend's
 * records): a column never set is left out, one set to null is null.
 */
public final class AuditTrailsRecord implements ApiRecord {
  private String id;
  private String action;
  private String actorType;
  private String actorId;
  private String certificateId;
  private String certificateName;
  private String outcome;
  private String metadata;
  private String timestamp;
  private String approvalId;
  /** Fields the design shows beyond the table's columns (sample rows, response defaults). */
  private final Map<String, Object> extras = new LinkedHashMap<>();
  /** The fields set, in their order: what the record answers. */
  private final Set<String> present = new LinkedHashSet<>();

  /** A record from the store's map (unknown keys kept as extras). */
  public static AuditTrailsRecord fromMap(Map<String, Object> map) {
    AuditTrailsRecord record = new AuditTrailsRecord();
    if (map != null) map.forEach(record::put);
    return record;
  }

  public String getId() {
    return id;
  }

  public String getAction() {
    return action;
  }

  public String getActorType() {
    return actorType;
  }

  public String getActorId() {
    return actorId;
  }

  public String getCertificateId() {
    return certificateId;
  }

  public String getCertificateName() {
    return certificateName;
  }

  public String getOutcome() {
    return outcome;
  }

  public String getMetadata() {
    return metadata;
  }

  public String getTimestamp() {
    return timestamp;
  }

  public String getApprovalId() {
    return approvalId;
  }

  public Map<String, Object> getExtras() {
    return extras;
  }

  /** Does the record carry this field (set, even to null)? */
  @Override
  public boolean has(String key) {
    return present.contains(key);
  }

  /** The value of a field by its JSON name (for filters and design defaults). */
  @Override
  public Object value(String key) {
    return switch (key) {
      case "id" -> id;
      case "action" -> action;
      case "actorType" -> actorType;
      case "actorId" -> actorId;
      case "certificateId" -> certificateId;
      case "certificateName" -> certificateName;
      case "outcome" -> outcome;
      case "metadata" -> metadata;
      case "timestamp" -> timestamp;
      case "approvalId" -> approvalId;
      default -> extras.get(key);
    };
  }

  /** Sets a field by its JSON name: the typed field when the table has it, else an extra. */
  @Override
  public void put(String key, Object value) {
    present.add(key);
    switch (key) {
      case "id" -> id = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "action" -> action = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "actorType" -> actorType = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "actorId" -> actorId = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "certificateId" -> certificateId = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "certificateName" -> certificateName = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "outcome" -> outcome = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "metadata" -> metadata = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "timestamp" -> timestamp = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "approvalId" -> approvalId = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      default -> extras.put(key, value);
    }
  }

  /** The record as the API answers it: the fields set, in their order (also for the query filters). */
  @JsonValue
  public Map<String, Object> toMap() {
    Map<String, Object> map = new LinkedHashMap<>();
    for (String key : present) map.put(key, value(key));
    return map;
  }
}
