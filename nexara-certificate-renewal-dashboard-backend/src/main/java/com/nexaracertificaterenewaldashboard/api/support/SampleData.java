package com.nexaracertificaterenewaldashboard.api.support;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The sample rows each table's list shows while nothing is stored
 * (seed-data.json). While a table that serves sample data is empty, a lookup by
 * id answers with its row, and the first write stores them all under their own
 * ids - so a row the list showed can be opened, saved and deleted.
 */
public final class SampleData {
  private static final Map<String, Object> ROWS = read();
  private static final Set<String> STORING = ConcurrentHashMap.newKeySet();

  private SampleData() {}

  private static Map<String, Object> read() {
    try (InputStream in = SampleData.class.getResourceAsStream("/seed-data.json")) {
      return in == null ? Map.of() : ApiSupport.JSON.readValue(in, new tools.jackson.core.type.TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      return Map.of();
    }
  }

  /** A table's sample rows, none when it has no list or no sample data. */
  public static List<Map<String, Object>> of(String table) {
    return ApiSupport.list(ROWS.get(table));
  }

  /** Before a write: an empty table that serves sample data stores its sample rows first. */
  public static void storeInto(Store store, String table) {
    List<Map<String, Object>> rows = of(table);
    if (rows.isEmpty() || !store.mockWhenEmpty() || !STORING.add(table)) return;
    try {
      if (!store.findAll(null).isEmpty()) return;
      for (Map<String, Object> row : rows) store.seed(new LinkedHashMap<>(row));
    } finally {
      STORING.remove(table);
    }
  }

  /** The sample row with this id, while its table is empty and serves sample data. */
  public static Map<String, Object> row(Store store, String table, String id) {
    if (id == null || !store.mockWhenEmpty()) return null;
    List<Map<String, Object>> rows = of(table);
    if (rows.isEmpty() || !store.findAll(null).isEmpty()) return null;
    for (Map<String, Object> row : rows) {
      if (id.equals(String.valueOf(row.get("id")))) return new LinkedHashMap<>(row);
    }
    return null;
  }
}
