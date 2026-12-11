package com.nexaracertificaterenewaldashboard.api.support;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * A record's label for an id it stores (lookups.json: per table, the field that
 * shows the label, the field that stores the id, and the table and label field
 * of the records the id points to), filled in when the record is read and the
 * label is not stored. A table another service holds (its "service" and "path"
 * in lookups.json) is read from that service's API, kept 30 s. Sample rows only
 * without a database: a database's labels are its own rows', or none.
 */
public final class Lookups {
  private static final Logger LOG = LoggerFactory.getLogger(Lookups.class);
  private static final Map<String, Object> JOINS = read("/lookups.json");
  /** Per table, the fields the story states hold when the record was created or last changed (record-times.json). */
  private static final Map<String, Object> TIMES = read("/record-times.json");
  private static final Map<String, Store> STORES = new ConcurrentHashMap<>();
  private static final Map<String, Remote> REMOTE = new ConcurrentHashMap<>();
  private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

  /** Another service's records by id, until a time. */
  private record Remote(long until, Map<String, Map<String, Object>> byId) {}

  private Lookups() {}

  private static Map<String, Object> read(String resource) {
    try (InputStream in = Lookups.class.getResourceAsStream(resource)) {
      return in == null ? Map.of() : ApiSupport.JSON.readValue(in, new tools.jackson.core.type.TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      return Map.of();
    }
  }

  /** The store that serves a table's records (each store registers itself). */
  public static void register(String table, Store store) {
    STORES.put(table, store);
  }

  /** The record, with each label it shows for a stored id filled in when it is not stored. */
  public static Map<String, Object> fill(String table, Map<String, Object> record) {
    if (record == null) return null;
    fillAll(table, java.util.Collections.singletonList(record));
    return record;
  }

  /**
   * The records (a list's), each filled in as fill does - the records a lookup points to read once
   * for all of them (Store.findByIds: one query), not once per record.
   */
  public static List<Map<String, Object>> fillAll(String table, List<Map<String, Object>> records) {
    if (records == null || records.isEmpty()) return records;
    // when the record was created or last changed: its own times, set by the system, never sent
    if (TIMES.get(table) instanceof Map<?, ?> times) {
      for (Map<String, Object> record : records) {
        if (record == null) continue;
        for (Map.Entry<?, ?> time : times.entrySet()) {
          Object at = record.get("created".equals(String.valueOf(time.getValue())) ? "createdAt" : "updatedAt");
          if (at != null) record.put(String.valueOf(time.getKey()), at);
        }
      }
    }
    List<Map<String, Object>> joins = ApiSupport.list(JOINS.get(table));
    for (Map<String, Object> join : joins) {
      // a reference with no label to show (only checked, checkReferences): nothing to fill
      if (join.get("label") == null) continue;
      String field = String.valueOf(join.get("field"));
      String idField = String.valueOf(join.get("idField"));
      // the ids whose label is not stored
      java.util.Set<String> ids = new java.util.LinkedHashSet<>();
      for (Map<String, Object> record : records) {
        Object id = record == null ? null : record.get(idField);
        if (record != null && record.get(field) == null && id != null && !String.valueOf(id).isBlank()) ids.add(String.valueOf(id));
      }
      if (ids.isEmpty()) continue;
      String target = String.valueOf(join.get("table"));
      Store store = STORES.get(target);
      Map<String, Map<String, Object>> found = store != null ? store.findByIds(ids) : Map.of();
      for (Map<String, Object> record : records) {
        if (record == null || record.get(field) != null || record.get(idField) == null) continue;
        String id = String.valueOf(record.get(idField));
        Map<String, Object> other = found.get(id);
        if (other == null && store == null && join.get("service") != null) other = remote(join, id);
        if (other == null && true) {
          for (Map<String, Object> row : SampleData.of(target)) if (id.equals(String.valueOf(row.get("id")))) other = row;
        }
        if (other != null && other.get(String.valueOf(join.get("label"))) != null) record.put(field, other.get(String.valueOf(join.get("label"))));
      }
    }
    return records;
  }

  /**
   * A record's ids that point to another service's records (a lookup with its "service"): each must be
   * one of that service's records, else the request is refused (400, the validation answer). Checked
   * against its list, read again once when the id is not in the copy kept (a record just made there).
   * That service not answering: not refused - it cannot be checked - and logged.
   */
  public static void checkReferences(String table, Map<String, Object> data) {
    if (data == null) return;
    List<Map<String, Object>> details = new java.util.ArrayList<>();
    for (Map<String, Object> join : ApiSupport.list(JOINS.get(table))) {
      if (join.get("service") == null || STORES.containsKey(String.valueOf(join.get("table")))) continue;
      String idField = String.valueOf(join.get("idField"));
      Object id = data.get(idField);
      if (id == null || String.valueOf(id).isBlank()) continue;
      if (Boolean.FALSE.equals(knownRemote(join, String.valueOf(id)))) {
        Map<String, Object> problem = new java.util.LinkedHashMap<>();
        problem.put("field", idField);
        problem.put("message", "\"" + idField + "\" is not one of the " + join.get("table") + " records");
        details.add(problem);
      }
    }
    if (details.isEmpty()) return;
    Map<String, Object> body = new java.util.LinkedHashMap<>();
    body.put("success", false);
    body.put("error", "Validation Error");
    body.put("message", String.join("; ", details.stream().map(d -> String.valueOf(d.get("message"))).toList()));
    body.put("details", details);
    throw new RequestValidation.Invalid(org.springframework.http.ResponseEntity.badRequest().body(body));
  }

  /** Whether the id is one of another service's records: null when that service does not answer. */
  private static Boolean knownRemote(Map<String, Object> join, String id) {
    if (remote(join, id) != null) return true;
    Map<String, Map<String, Object>> rows = fetch(join);
    if (rows == null) return null;
    REMOTE.put(join.get("service") + " " + join.get("path"), new Remote(System.currentTimeMillis() + 30_000, rows));
    return rows.containsKey(id);
  }

  /** A record of a table another service holds: its list (the join's path), read again after 30 s (5 s after a failure). */
  private static Map<String, Object> remote(Map<String, Object> join, String id) {
    String key = join.get("service") + " " + join.get("path");
    Remote cached = REMOTE.get(key);
    if (cached == null || cached.until() < System.currentTimeMillis()) {
      Map<String, Map<String, Object>> rows = fetch(join);
      cached = new Remote(System.currentTimeMillis() + (rows == null ? 5_000 : 30_000), rows == null ? Map.of() : rows);
      REMOTE.put(key, cached);
    }
    return cached.byId().get(id);
  }

  /** The service's records by id (<SERVICE>_URL, else the address lookups.json gives); null when it does not answer. */
  @SuppressWarnings("unchecked")
  private static Map<String, Map<String, Object>> fetch(Map<String, Object> join) {
    String service = String.valueOf(join.get("service"));
    String base = ApiSupport.env(service + "_URL", String.valueOf(join.get("url"))).replaceAll("/+$", "");
    try {
      HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(base + join.get("path"))).timeout(Duration.ofSeconds(5)).header("Accept", "application/json").GET();
      // the caller's sign-in, when the other service asks for one
      if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
        String authorization = attributes.getRequest().getHeader("Authorization");
        if (authorization != null) request.header("Authorization", authorization);
      }
      HttpResponse<String> response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() / 100 != 2) {
        LOG.warn("Labels from the {} service not read: {} {} answered {}", service.toLowerCase(), "GET", join.get("path"), response.statusCode());
        return null;
      }
      Map<String, Map<String, Object>> byId = new HashMap<>();
      for (Object row : rows(ApiSupport.JSON.readValue(response.body(), Object.class))) {
        if (row instanceof Map<?, ?> m && m.get("id") != null) byId.put(String.valueOf(m.get("id")), (Map<String, Object>) m);
      }
      return byId;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return null;
    } catch (Exception e) {
      LOG.warn("Labels from the {} service not read ({}) at {}: is it running? ({}_URL)", service.toLowerCase(), e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName(), base, service);
      return null;
    }
  }

  /** The records of a list answer: the list itself, or the first list it holds (items, data, ...). */
  private static List<?> rows(Object body) {
    if (body instanceof List<?> list) return list;
    if (body instanceof Map<?, ?> map) {
      for (Object value : map.values()) if (value instanceof List<?> list) return list;
      for (Object value : map.values()) {
        List<?> inner = rows(value);
        if (!inner.isEmpty()) return inner;
      }
    }
    return List.of();
  }
}
