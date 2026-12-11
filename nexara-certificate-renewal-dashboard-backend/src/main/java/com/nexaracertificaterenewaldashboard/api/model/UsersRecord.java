// agent-studio-fingerprint: 162e8971e4418f06fec897bfcb6d0e83548cea6fdf45382a3462d34b22b3c338
package com.nexaracertificaterenewaldashboard.api.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.nexaracertificaterenewaldashboard.api.support.ApiRecord;
import com.nexaracertificaterenewaldashboard.api.support.StoreValues;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * A users record as the API answers it - generated from the API contracts.
 * It answers the fields it was given, in their order (as the Express backend's
 * records): a column never set is left out, one set to null is null.
 */
public final class UsersRecord implements ApiRecord {
  private String id;
  private String userId;
  private String email;
  private String role;
  private Object permissions;
  private String hashedPassword;
  private String resetToken;
  private String resetTokenExpiry;
  /** Fields the design shows beyond the table's columns (sample rows, response defaults). */
  private final Map<String, Object> extras = new LinkedHashMap<>();
  /** The fields set, in their order: what the record answers. */
  private final Set<String> present = new LinkedHashSet<>();

  /** A record from the store's map (unknown keys kept as extras). */
  public static UsersRecord fromMap(Map<String, Object> map) {
    UsersRecord record = new UsersRecord();
    if (map != null) map.forEach(record::put);
    return record;
  }

  public String getId() {
    return id;
  }

  public String getUserId() {
    return userId;
  }

  public String getEmail() {
    return email;
  }

  public String getRole() {
    return role;
  }

  public Object getPermissions() {
    return permissions;
  }

  public String getHashedPassword() {
    return hashedPassword;
  }

  public String getResetToken() {
    return resetToken;
  }

  public String getResetTokenExpiry() {
    return resetTokenExpiry;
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
      case "userId" -> userId;
      case "email" -> email;
      case "role" -> role;
      case "permissions" -> permissions;
      case "hashedPassword" -> hashedPassword;
      case "resetToken" -> resetToken;
      case "resetTokenExpiry" -> resetTokenExpiry;
      default -> extras.get(key);
    };
  }

  /** Sets a field by its JSON name: the typed field when the table has it, else an extra. */
  @Override
  public void put(String key, Object value) {
    present.add(key);
    switch (key) {
      case "id" -> id = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "userId" -> userId = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "email" -> email = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "role" -> role = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "permissions" -> permissions = value;
      case "hashedPassword" -> hashedPassword = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "resetToken" -> resetToken = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
      case "resetTokenExpiry" -> resetTokenExpiry = value == null ? null : (value instanceof String s ? s : String.valueOf(value));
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
