package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The story's business rules at run time: conditions, state changes, retried writes, thresholds, failure counts. */
public final class RuleSupport {
  private static final Logger LOG = LoggerFactory.getLogger(RuleSupport.class);
  private static final Map<String, Integer> FAILED_RUNS = new ConcurrentHashMap<>();
  private static final Pattern ACTOR = Pattern.compile("(?i)^(?:actor|user|performer|initiator|operator)(?:_?(?:id|name))?$|.*by$");

  private RuleSupport() {}

  public static String now() {
    return Instant.now().toString();
  }

  /** The path's record: by id, else by its id field; null when there is none. */
  public static Map<String, Object> load(Store store, String id, String idField) {
    if (store == null || id == null || id.isBlank()) return null;
    Map<String, Object> found = store.findById(id);
    if (found == null && idField != null) found = store.findByField(idField, id);
    return found == null ? null : new LinkedHashMap<>(found);
  }

  public static String idOf(Map<String, Object> record, String idField) {
    if (record == null) return null;
    Object v = idField == null ? null : record.get(idField);
    if (v == null) v = record.get("id");
    return v == null ? null : String.valueOf(v);
  }

  /** A field's value: the record's, else the request's. */
  public static Object value(Map<String, Object> body, Map<String, Object> record, String field) {
    if (record != null && record.get(field) != null) return record.get(field);
    return body == null ? null : body.get(field);
  }

  /** A field's value: the request's, else the record's. */
  public static Object requestValue(Map<String, Object> body, Map<String, Object> record, String field) {
    if (body != null && body.get(field) != null) return body.get(field);
    return record == null ? null : record.get(field);
  }

  /** Whether the value is one of the values (trimmed, any case). */
  public static boolean matches(Object value, List<String> values) {
    if (value == null || values == null) return false;
    String v = String.valueOf(value).trim();
    for (String s : values) if (s.trim().equalsIgnoreCase(v)) return true;
    return false;
  }

  /** A status among the stated ones: exact values (any case), or status words the value contains. */
  public static boolean statusIn(Object value, List<String> values, boolean exact) {
    if (values == null || values.isEmpty()) return true;
    if (value == null) return false;
    if (exact) return matches(value, values);
    String v = String.valueOf(value);
    for (String s : values) {
      if (Pattern.compile("(?<![A-Za-z0-9])" + Pattern.quote(s.trim()) + "(?![A-Za-z0-9])", Pattern.CASE_INSENSITIVE).matcher(v).find()) return true;
    }
    return false;
  }

  /** The record's status field: the stated one when the record has it, else "status", else its current / first *status field. */
  public static String statusField(Map<String, Object> record, String preferred) {
    if (record == null) return preferred == null ? "status" : preferred;
    if (preferred != null && record.containsKey(preferred)) return preferred;
    if (record.containsKey("status")) return "status";
    for (String k : record.keySet()) if (k.matches("(?i)current_?status")) return k;
    for (String k : record.keySet()) if (k.toLowerCase(Locale.ROOT).endsWith("status")) return k;
    return preferred == null ? "status" : preferred;
  }

  public static String pastTense(String word) {
    String w = word == null ? "" : word.trim();
    String lower = w.toLowerCase(Locale.ROOT);
    if (w.isEmpty() || lower.endsWith("ed")) return w;
    if (lower.endsWith("e")) return w + "d";
    if (lower.matches(".*[^aeiou]y")) return w.substring(0, w.length() - 1) + "ied";
    return w + "ed";
  }

  private static String capitalize(String s) {
    return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
  }

  /**
   * The stated value the request's choice means: by position among the choices, else the stated value it
   * names (as is, past tense, or its stem); else the choice's past tense. Null when the request makes no choice.
   */
  public static String choice(Map<String, Object> body, String field, List<String> stated, List<String> choices) {
    List<Object> candidates = new ArrayList<>();
    if (field != null) candidates.add(body == null ? null : body.get(field));
    else if (body != null) candidates.addAll(body.values());
    for (Object c : candidates) {
      if (!(c instanceof String)) continue;
      String s = ((String) c).trim();
      if (s.isEmpty()) continue;
      for (int i = 0; i < choices.size() && i < stated.size(); i++) if (choices.get(i).equalsIgnoreCase(s)) return stated.get(i);
      String stem = s.toLowerCase(Locale.ROOT).replaceAll("e$", "");
      for (String v : stated) {
        if (v.equalsIgnoreCase(s) || v.equalsIgnoreCase(pastTense(s))) return v;
        if (stem.length() >= 3 && v.toLowerCase(Locale.ROOT).startsWith(stem)) return v;
      }
    }
    Object given = field == null || body == null ? null : body.get(field);
    if (given instanceof String && !((String) given).isBlank()) return capitalize(pastTense((String) given));
    return null;
  }

  /** Who acts: the request's actor / *By field, else "System". */
  public static String actor(Map<String, Object> body) {
    if (body != null) {
      for (Map.Entry<String, Object> e : body.entrySet()) {
        if (e.getValue() != null && !String.valueOf(e.getValue()).isBlank() && ACTOR.matcher(e.getKey()).matches()) return String.valueOf(e.getValue());
      }
    }
    return "System";
  }

  public static String actorType(Map<String, Object> body) {
    return "System".equals(actor(body)) ? "System" : "User";
  }

  /** A written record's context map: the record's id and the rule's contract. */
  public static Map<String, Object> context(String idKey, String id, String source) {
    Map<String, Object> context = new LinkedHashMap<>();
    context.put(idKey, id);
    context.put("source", source);
    return context;
  }

  public static String message(String label, String id, String outcome) {
    return label + (id == null ? "" : " " + id) + (outcome == null ? "" : " is now " + outcome);
  }

  static Instant instant(Object value) {
    if (value == null) return null;
    if (value instanceof Instant) return (Instant) value;
    if (value instanceof java.util.Date) return ((java.util.Date) value).toInstant();
    if (value instanceof OffsetDateTime) return ((OffsetDateTime) value).toInstant();
    if (value instanceof LocalDateTime) return ((LocalDateTime) value).toInstant(ZoneOffset.UTC);
    if (value instanceof LocalDate) return ((LocalDate) value).atStartOfDay(ZoneOffset.UTC).toInstant();
    String s = String.valueOf(value).trim();
    try { return Instant.parse(s); } catch (RuntimeException ignored) { }
    try { return OffsetDateTime.parse(s).toInstant(); } catch (RuntimeException ignored) { }
    try { return LocalDateTime.parse(s).toInstant(ZoneOffset.UTC); } catch (RuntimeException ignored) { }
    try { return LocalDate.parse(s.length() > 10 ? s.substring(0, 10) : s).atStartOfDay(ZoneOffset.UTC).toInstant(); } catch (RuntimeException ignored) { }
    return null;
  }

  /** Hours from now until the date (negative once it has passed); null when it is not a date. */
  public static Double hoursUntil(Object value) {
    Instant at = instant(value);
    return at == null ? null : (at.toEpochMilli() - System.currentTimeMillis()) / 3_600_000d;
  }

  /** The first stored record (a configuration row), or null. */
  public static Map<String, Object> firstRecord(Store store) {
    List<Map<String, Object>> rows = store.findAll(new HashMap<>());
    return rows.isEmpty() ? null : rows.get(0);
  }

  /** A threshold in hours: the environment variable, else the config's field (or its data envelope's), else the fallback. */
  public static double thresholdHours(String envKey, Supplier<Map<String, Object>> config, String field, double fallback, String failureLog) {
    String env = envKey == null ? null : System.getenv(envKey);
    if (env != null && !env.isBlank()) {
      try {
        return Double.parseDouble(env.trim());
      } catch (NumberFormatException e) {
        LOG.warn("{} is not a number ({}) - ignored", envKey, env);
      }
    }
    if (config != null && field != null) {
      try {
        Map<String, Object> c = config.get();
        Object v = c == null ? null : c.get(field);
        if (v == null && c != null && c.get("data") instanceof Map) v = ((Map<?, ?>) c.get("data")).get(field);
        if (v != null) return Double.parseDouble(String.valueOf(v).trim());
      } catch (RuntimeException e) {
        LOG.error("{}: {} - falling back to {} h", failureLog, e.getMessage(), fallback);
      }
    }
    return fallback;
  }

  /** A record written to another store: retried, then a critical log line and an alert - never dropped silently. */
  public static Map<String, Object> write(Store store, Map<String, Object> entry, int attempts, String alertTo, String label) {
    int tries = Math.max(1, attempts);
    String error = null;
    for (int attempt = 1; attempt <= tries; attempt++) {
      try {
        return store.create(new LinkedHashMap<>(entry));
      } catch (RuntimeException e) {
        error = e.getMessage();
        LOG.warn("{}: write attempt {}/{} failed: {}", label, attempt, tries, error);
      }
    }
    LOG.error("CRITICAL: {} could not be written after {} attempt(s): {} - record: {}", label, tries, error, entry);
    if (alertTo != null) RuleNotifications.send(List.of(alertTo), "high", "alert", label + " could not be written after " + tries + " attempt(s): " + error, label, null);
    return null;
  }

  /** The contract's own record stored with retries; when every attempt fails: a critical log line, an alert, and the request fails. */
  public static Map<String, Object> persist(Supplier<Map<String, Object>> create, int attempts, String alertTo, boolean neverDrop, String label) {
    int tries = Math.max(1, attempts);
    RuntimeException last = null;
    for (int attempt = 1; attempt <= tries; attempt++) {
      try {
        return create.get();
      } catch (ApiException e) {
        throw e;
      } catch (RuntimeException e) {
        last = e;
        LOG.warn("{}: write attempt {}/{} failed: {}", label, attempt, tries, e.getMessage());
      }
    }
    LOG.error("CRITICAL: {} could not be written after {} attempt(s): {}", label, tries, last.getMessage());
    if (alertTo != null) RuleNotifications.send(List.of(alertTo), "high", "alert", label + " could not be written after " + tries + " attempt(s): " + last.getMessage(), label, null);
    if (neverDrop) throw new ApiException(503, "Service Unavailable", label + " could not be stored - please try again");
    throw last;
  }

  /** Consecutive failed runs of a scheduled rule: reset by a clean run; every alertAfter-th failure in a row alerts. */
  public static int consecutive(String key, boolean failed, int alertAfter, List<String> alertTo, String label) {
    if (!failed) {
      FAILED_RUNS.remove(key);
      return 0;
    }
    int n = FAILED_RUNS.merge(key, 1, Integer::sum);
    if (alertAfter > 0 && n % alertAfter == 0) {
      LOG.error("{} ({}): {} consecutive failed runs", label, key, n);
      if (alertTo != null && !alertTo.isEmpty()) RuleNotifications.send(alertTo, "high", "alert", label + " failed " + n + " consecutive runs", key, null);
    }
    return n;
  }
}
