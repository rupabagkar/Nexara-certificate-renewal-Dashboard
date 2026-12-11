// agent-studio-fingerprint: 24871c2416da0a3cfb5e4f30a2a8b5120612169ece962d272dcbb53671ab8937
package com.nexaracertificaterenewaldashboard.api.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.nexaracertificaterenewaldashboard.api.support.ApiRecord;
import com.nexaracertificaterenewaldashboard.api.support.StoreValues;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * A notifications record as the API answers it - generated from the API contracts.
 * It answers the fields it was given, in their order (as the Express backend's
 * records): a column never set is left out, one set to null is null.
 */
public final class NotificationsRecord implements ApiRecord {
  private String id;
  private String recipients;
  private String priority;
  private String channel;
  private String message;
  private String source;
  private String recordId;
  private Boolean read;
  /** Fields the design shows beyond the table's columns (sample rows, response defaults). */
  private final Map<String, Object> extras = new LinkedHashMap<>();
  /** The fields set, in their order: what the record answers. */
  private final Set<String> present = new LinkedHashSet<>();

  /** A record from the store's map (unknown keys kept as extras). */
  public static NotificationsRecord fromMap(Map<String, Object> map) {
    NotificationsRecord record = new NotificationsRecord();
    if (map != null) map.forEach(record::put);
    return record;
  }

  public String getId() {
    return id;
  }

  public String getRecipients() {
    return recipients;
  }

  public String getPriority() {
    return priority;
  }

  public String getChannel() {
    return channel;
  }

  public String getMessage() {
    return message;
  }

  public String getSource() {
    return source;
  }

  public String getRecordId() {
    return recordId;
  }

  public Boolean getRead() {
    return read;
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
      case "recipients" -> recipients;
      case "priority" -> priority;
      case "channel" -> channel;
      case "message" -> message;
      case "source" -> source;
      case "recordId" -> recordId;
      case "read" -> read;
      default -> extras.get(key);
    };
  }

  /** Sets a field by its JSON name: the typed field when the table has it, else an extra. */
  @Override
  public void put(String key, Object value) {
    present.add(key);
    switch (key) {
      case "id" -> id = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "recipients" -> recipients = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "priority" -> priority = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "channel" -> channel = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "message" -> message = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "source" -> source = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "recordId" -> recordId = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "read" -> read = value == null ? null : StoreValues.bool(value);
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
