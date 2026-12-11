package com.nexaracertificaterenewaldashboard.api.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * One table, kept in memory (resets on restart) - the store the Express
 * backend uses with no database configured. Ids are "1", "2", ...
 */
public final class InMemoryStore implements Store {
  private static final Map<String, InMemoryStore> TABLES = new ConcurrentHashMap<>();
  static final Set<String> NOT_FILTERS = Set.of("page", "limit", "offset", "sort", "order", "sortBy", "sortOrder", "q", "search", "query", "keyword", "term");

  private final Map<String, Map<String, Object>> rows = new LinkedHashMap<>();
  private final AtomicInteger nextId = new AtomicInteger(1);
  private final String table;

  private InMemoryStore(String table) {
    this.table = table;
    Lookups.register(table, this);
  }

  public static InMemoryStore of(String table) {
    return TABLES.computeIfAbsent(table, InMemoryStore::new);
  }

  /** No other data source exists: an empty table serves its sample data. */
  @Override
  public boolean mockWhenEmpty() {
    return true;
  }

  @Override
  public boolean inMemory() {
    return true;
  }

  /** Equality filter on fields a record has; paging / sort / search keys and unknown keys are ignored. */
  static boolean matches(Map<String, Object> row, Map<String, String> filters) {
    if (filters == null) return true;
    for (Map.Entry<String, String> f : filters.entrySet()) {
      if (NOT_FILTERS.contains(f.getKey()) || f.getValue() == null || f.getValue().isEmpty()) continue;
      if (row.containsKey(f.getKey()) && !String.valueOf(row.get(f.getKey())).equals(f.getValue())) return false;
    }
    return true;
  }

  /** Equality filter on fields the records have; paging / sort / search keys and unknown keys are ignored. */
  @Override
  public synchronized List<Map<String, Object>> findAll(Map<String, String> filters) {
    List<Map<String, Object>> out = new ArrayList<>();
    for (Map<String, Object> row : rows.values()) {
      boolean keep = true;
      if (filters != null) {
        for (Map.Entry<String, String> f : filters.entrySet()) {
          if (NOT_FILTERS.contains(f.getKey()) || f.getValue() == null || f.getValue().isEmpty()) continue;
          if (row.containsKey(f.getKey()) && !String.valueOf(row.get(f.getKey())).equals(f.getValue())) {
            keep = false;
            break;
          }
        }
      }
      if (keep) out.add(new LinkedHashMap<>(row));
    }
    return Lookups.fillAll(table, out);
  }

  @Override
  public synchronized Map<String, Object> findById(String id) {
    if ("singleton".equals(id)) return rows.isEmpty() ? null : new LinkedHashMap<>(rows.values().iterator().next());
    Map<String, Object> row = id == null ? null : rows.get(id);
    return Lookups.fill(table, row == null ? SampleData.row(this, table, id) : new LinkedHashMap<>(row));
  }

  @Override
  public synchronized Map<String, Object> findByField(String field, Object value) {
    for (Map<String, Object> row : rows.values()) {
      if (value != null && value.equals(row.get(field))) return new LinkedHashMap<>(row);
    }
    return null;
  }

  @Override
  public synchronized Map<String, Object> create(Map<String, Object> data) {
    Lookups.checkReferences(table, data);
    SampleData.storeInto(this, table);
    String id = String.valueOf(nextId.getAndIncrement());
    while (rows.containsKey(id)) id = String.valueOf(nextId.getAndIncrement()); // past a seeded row's own id
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("id", id);
    ColumnDefaults.of(table).forEach(row::put);
    if (data != null) data.forEach((k, v) -> { if (!"id".equals(k)) row.put(k, v); });
    rows.put(id, row);
    return Lookups.fill(table, new LinkedHashMap<>(row));
  }

  @Override
  public synchronized Map<String, Object> seed(Map<String, Object> data) {
    Object own = data == null ? null : data.get("id");
    if (own == null || String.valueOf(own).isBlank() || rows.containsKey(String.valueOf(own))) return create(data);
    String id = String.valueOf(own);
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("id", id);
    data.forEach((k, v) -> { if (!"id".equals(k)) row.put(k, v); });
    rows.put(id, row);
    return new LinkedHashMap<>(row);
  }

  @Override
  public synchronized Map<String, Object> update(String id, Map<String, Object> data) {
    Lookups.checkReferences(table, data);
    SampleData.storeInto(this, table);
    String key = "singleton".equals(id) ? (rows.isEmpty() ? null : rows.keySet().iterator().next()) : id;
    if (key == null || !rows.containsKey(key)) {
      return "singleton".equals(id) ? create(data) : null;
    }
    Map<String, Object> row = rows.get(key);
    if (data != null) data.forEach((k, v) -> { if (!"id".equals(k)) row.put(k, v); });
    return Lookups.fill(table, new LinkedHashMap<>(row));
  }

  @Override
  public synchronized boolean delete(String id) {
    SampleData.storeInto(this, table);
    String key = "singleton".equals(id) ? (rows.isEmpty() ? null : rows.keySet().iterator().next()) : id;
    return key != null && rows.remove(key) != null;
  }
}
