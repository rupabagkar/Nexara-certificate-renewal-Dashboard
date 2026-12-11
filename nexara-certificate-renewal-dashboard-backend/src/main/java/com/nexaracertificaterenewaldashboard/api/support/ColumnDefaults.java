package com.nexaracertificaterenewaldashboard.api.support;

import java.util.Map;

/**
 * Per table, the value a record created without these fields has - the field a list keeps the
 * story's value of. The database column's DEFAULT holds it there; the in-memory store reads it here.
 */
public final class ColumnDefaults {
  private static final Map<String, Map<String, Object>> TABLES = Map.ofEntries();

  private ColumnDefaults() {}

  public static Map<String, Object> of(String table) {
    return TABLES.getOrDefault(table, Map.of());
  }
}
