package com.nexaracertificaterenewaldashboard.api.support;

import java.util.List;
import java.util.Map;

/** One table's records: in memory, or in the configured database. */
public interface Store {
  List<Map<String, Object>> findAll(Map<String, String> filters);

  Map<String, Object> findById(String id);

  /** The records of these ids, by id (a list's lookups read them once - Lookups.fillAll); a database store: one query. */
  default Map<String, Map<String, Object>> findByIds(java.util.Collection<String> ids) {
    Map<String, Map<String, Object>> out = new java.util.LinkedHashMap<>();
    for (String id : ids) {
      Map<String, Object> record = findById(id);
      if (record != null) out.put(id, record);
    }
    return out;
  }

  Map<String, Object> findByField(String field, Object value);

  Map<String, Object> create(Map<String, Object> data);

  Map<String, Object> update(String id, Map<String, Object> data);

  boolean delete(String id);

  /** Whether an empty table serves its story / design sample data (always in memory; with a database, in development only - as the Express backend). */
  boolean mockWhenEmpty();

  /** A sample row stored into an empty table (SampleData), kept under its own id when it has one. */
  default Map<String, Object> seed(Map<String, Object> row) {
    return create(row);
  }

  /** Whether the records are kept in memory (no database). */
  default boolean inMemory() {
    return false;
  }
}
