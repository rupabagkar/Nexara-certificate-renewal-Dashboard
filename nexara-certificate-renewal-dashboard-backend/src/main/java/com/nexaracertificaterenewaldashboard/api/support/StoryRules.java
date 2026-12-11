package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The story's own rules on records: a list's Filter Values, and actions on one record. */
public final class StoryRules {
  private StoryRules() {}

  /**
   * The story's own Filter Values (storyListFilters.mjs): [{ param, values: { value: rule } }]. A value
   * whose rule is "all" keeps every row; a span keeps the rows whose date field is in it (from the start
   * of today to n units ahead, or the n units before now for a "last" value); a category keeps the rows
   * whose field holds its words (a stem match: "approvals" ~ "Approval" ~ "approved"). A value with no
   * rule is matched as text. Several values sent comma-separated keep a row any of them keeps.
   */
  public static List<Map<String, Object>> byStoryFilters(List<Map<String, Object>> rows, Object filters, Map<String, String> query) {
    if (rows == null || filters == null || query == null) return rows;
    List<Map<String, Object>> out = rows;
    for (Map<String, Object> filter : ContractData.list(filters)) {
      String sent = query.get(String.valueOf(filter.get("param")));
      if (sent == null || sent.isBlank()) continue;
      Map<String, Object> values = ContractData.map(filter.get("values"));
      String lower = sent.trim().toLowerCase(Locale.ROOT);
      List<String> chosen = new ArrayList<>();
      if (values.containsKey(lower)) chosen.add(lower);
      else for (String part : lower.split(",")) if (!part.isBlank()) chosen.add(part.trim());
      boolean all = false;
      for (String c : chosen) if (values.get(c) != null && Boolean.TRUE.equals(ContractData.map(values.get(c)).get("all"))) all = true;
      if (all) continue;
      List<Map<String, Object>> kept = new ArrayList<>();
      for (Map<String, Object> row : out) {
        for (String c : chosen) {
          if (keepsStoryValue(row, values.get(c) == null ? null : ContractData.map(values.get(c)), c)) { kept.add(row); break; }
        }
      }
      out = kept;
    }
    return out;
  }

  /** Whether the request sends a value for any of the story's filters (a page is then cut after them). */
  public static boolean storyFilterAsked(Object filters, Map<String, String> query) {
    if (filters == null || query == null) return false;
    for (Map<String, Object> f : ContractData.list(filters)) {
      String sent = query.get(String.valueOf(f.get("param")));
      if (sent != null && !sent.isBlank()) return true;
    }
    return false;
  }

  /** The query without these parameters (the store never matches a story filter's value as a field). */
  public static Map<String, String> withoutParams(Map<String, String> query, List<String> params) {
    if (query == null || params == null || params.isEmpty()) return query;
    Map<String, String> out = new LinkedHashMap<>(query);
    for (String p : params) out.remove(p);
    return out;
  }

  private static boolean keepsStoryValue(Map<String, Object> row, Map<String, Object> rule, String text) {
    if (rule == null) {
      StringBuilder all = new StringBuilder();
      for (Object v : row.values()) all.append(v == null ? "" : String.valueOf(v)).append(' ');
      String joined = all.toString().toLowerCase(Locale.ROOT);
      for (String t : text.split("\\s+")) if (!t.isEmpty() && !joined.contains(t)) return false;
      return true;
    }
    Object value = row.get(String.valueOf(rule.get("field")));
    if (rule.get("span") != null) {
      Map<String, Object> span = ContractData.map(rule.get("span"));
      Instant at = instantOf(value);
      if (at == null) return false;
      long n = span.get("n") instanceof Number num ? num.longValue() : 0;
      String unit = String.valueOf(span.get("unit"));
      Instant now = Instant.now();
      if (Boolean.TRUE.equals(span.get("back"))) return !at.isBefore(shift(now, -n, unit)) && !at.isAfter(now);
      Instant today = now.truncatedTo(java.time.temporal.ChronoUnit.DAYS);
      return !at.isBefore(today) && !at.isAfter(shift(now, n, unit));
    }
    List<String> own = new ArrayList<>();
    for (String w : String.valueOf(value == null ? "" : value).replaceAll("([a-z0-9])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
      if (!w.isEmpty()) own.add(filterStem(w));
    }
    Object stems = rule.get("stems");
    if (!(stems instanceof Collection<?> list)) return false;
    for (Object s : list) {
      String want = String.valueOf(s);
      boolean found = false;
      for (String w : own) {
        if (Math.min(w.length(), want.length()) >= 4 ? (w.startsWith(want) || want.startsWith(w)) : w.equals(want)) { found = true; break; }
      }
      if (!found) return false;
    }
    return true;
  }

  private static final String[] STEM_SUFFIXES = { "ations", "ation", "ions", "ion", "ings", "ing", "als", "al", "ed", "es", "s" };

  static String filterStem(String word) {
    for (String suffix : STEM_SUFFIXES) {
      if (word.endsWith(suffix) && word.length() - suffix.length() >= 4) return word.substring(0, word.length() - suffix.length());
    }
    return word;
  }

  private static Instant shift(Instant from, long n, String unit) {
    java.time.ZonedDateTime z = from.atZone(java.time.ZoneOffset.UTC);
    return switch (unit) {
      case "hour" -> from.plusSeconds(n * 3600);
      case "week" -> from.plusSeconds(n * 7 * 86400);
      case "month" -> z.plusMonths(n).toInstant();
      case "year" -> z.plusYears(n).toInstant();
      default -> from.plusSeconds(n * 86400);
    };
  }

  /** A stored date or date-time as an instant (a date alone is its start, UTC); null when it is neither. */
  static Instant instantOf(Object value) {
    String s = value == null ? "" : String.valueOf(value).trim();
    try {
      if (s.matches("\\d{4}-\\d{2}-\\d{2}")) return LocalDate.parse(s).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
      if (s.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2}(\\.\\d+)?)?")) return LocalDateTime.parse(s).toInstant(java.time.ZoneOffset.UTC);
      if (s.matches("\\d{4}-\\d{2}-\\d{2}T.+")) return java.time.OffsetDateTime.parse(s).toInstant();
    } catch (java.time.DateTimeException e) {
      return null;
    }
    return null;
  }

  /**
   * An action on one record (POST /{resource}/{id}/<action>, storyRecordActions.mjs): the record of the id
   * (by its id, else by the field the path names; while the table holds none, the sample its read by id
   * answers, stored), the request's fields onto it, its status the state the request's choice stands for,
   * its moments now, its actors the request's (else "System"); a record of the action added to the table the
   * story writes it to; the answer the response's fields from the record. No record: "not found" (404).
   */
  public static Map<String, Object> recordAction(Store store, String id, Map<String, Object> body, Map<String, Object> spec,
      Map<String, Object> sample, List<Map<String, Object>> lookups, Store audit, String label) {
    String keyField = String.valueOf(spec.get("keyField"));
    Map<String, Object> existing = id == null ? null : store.findById(id);
    if (existing == null && id != null) existing = store.findByField(keyField, id);
    // the table's sample rows (seed data) are its records once anything acts on them: the id may be one of them
    if (existing == null && id != null && spec.get("table") != null && store.mockWhenEmpty() && store.findAll(Map.of()).isEmpty()) {
      SampleData.storeInto(store, String.valueOf(spec.get("table")));
      existing = store.findById(id);
      if (existing == null) existing = store.findByField(keyField, id);
    }
    // (an id the design's rows show is a sample record too, once others are stored)
    if (existing == null && id != null && sample != null && !sample.isEmpty() && store.mockWhenEmpty()
        && (store.findAll(Map.of()).isEmpty() || !DesignData.lookup(lookups == null ? List.of() : lookups, id).isEmpty())) {
      Map<String, Object> seed = new LinkedHashMap<>(sample);
      seed.putAll(DesignData.lookup(lookups == null ? List.of() : lookups, id));
      seed.remove("id");
      seed.put(keyField, id);
      existing = store.create(seed);
    }
    if (existing == null) return ApiResults.fail(label + " not found");
    Map<String, Object> in = body == null ? Map.of() : body;
    String now = Instant.now().toString();
    Map<String, Object> change = new LinkedHashMap<>();
    for (String f : ContractData.strings(spec.get("allowed"))) if (sent(in, f) != null) change.put(f, in.get(f));
    Map<String, Object> status = ContractData.map(spec.get("status"));
    Object choice = status.get("choiceField") == null ? null : sent(in, String.valueOf(status.get("choiceField")));
    String state = null;
    if (!status.isEmpty()) {
      Map<String, Object> map = ContractData.map(status.get("map"));
      String key = choice == null ? "" : String.valueOf(choice).trim().toLowerCase(Locale.ROOT);
      state = map.get(key) != null ? String.valueOf(map.get(key)) : (status.get("fixed") == null ? null : String.valueOf(status.get("fixed")));
      if (state != null) for (String f : ContractData.strings(status.get("fields"))) change.put(f, state);
    }
    for (String f : ContractData.strings(spec.get("now"))) change.put(f, now);
    for (Map<String, Object> a : ContractData.list(spec.get("actors"))) {
      Object from = a.get("from") == null ? null : sent(in, String.valueOf(a.get("from")));
      change.put(String.valueOf(a.get("field")), from != null ? from : "System");
    }
    Map<String, Object> updated = store.update(String.valueOf(existing.get("id")), change);
    if (updated == null) return ApiResults.fail(label + " not found");
    // the rows of other tables that carry this record's key show its new status (their sample rows stored first)
    Object ownKey = updated.get(keyField) != null ? updated.get(keyField) : id;
    if (state != null && ownKey != null) for (Map<String, Object> m : ContractData.list(spec.get("mirrors"))) {
      String table = String.valueOf(m.get("table"));
      Store other = Stores.of(table);
      if (other.mockWhenEmpty() && other.findAll(Map.of()).isEmpty()) SampleData.storeInto(other, table);
      for (Map<String, Object> r : other.findAll(Map.of())) {
        if (String.valueOf(ownKey).equals(String.valueOf(r.get(keyField)))) other.update(String.valueOf(r.get("id")), new LinkedHashMap<>(Map.of(String.valueOf(m.get("field")), state)));
      }
    }
    Map<String, Object> auditSpec = ContractData.map(spec.get("audit"));
    if (!auditSpec.isEmpty() && audit != null) {
      Map<String, Object> entry = new LinkedHashMap<>();
      for (Map<String, Object> p : ContractData.list(auditSpec.get("fields"))) {
        String f = String.valueOf(p.get("field"));
        Object actor = p.get("actor") == null ? null : sent(in, String.valueOf(p.get("actor")));
        switch (String.valueOf(p.get("from"))) {
          case "record" -> { if (updated.get(f) != null) entry.put(f, updated.get(f)); }
          case "key" -> entry.put(f, updated.get(keyField) != null ? updated.get(keyField) : id);
          case "request" -> { if (sent(in, f) != null) entry.put(f, in.get(f)); }
          case "now" -> entry.put(f, now);
          case "actor" -> entry.put(f, actor != null ? actor : "System");
          case "actorType" -> {
            Object given = p.get("request") == null ? null : sent(in, String.valueOf(p.get("request")));
            entry.put(f, given != null ? given : (actor != null ? "Human" : "System"));
          }
          case "action" -> entry.put(f, choice != null ? String.valueOf(choice) : String.valueOf(auditSpec.get("actionLabel")));
          case "outcome" -> entry.put(f, state != null ? state : (choice != null ? String.valueOf(choice) : "Success"));
          default -> { }
        }
      }
      Map<String, Object> written = audit.create(entry);
      Map<String, Object> ownId = ContractData.map(auditSpec.get("ownId"));
      if (written != null && ownId.get("field") != null && ownId.get("template") != null && written.get(String.valueOf(ownId.get("field"))) == null) {
        String field = String.valueOf(ownId.get("field"));
        List<Object> taken = new ArrayList<>();
        for (Map<String, Object> r : audit.findAll(Map.of())) taken.add(r.get(field));
        String next = nextOwnId(String.valueOf(ownId.get("template")), taken);
        if (next != null) audit.update(String.valueOf(written.get("id")), new LinkedHashMap<>(Map.of(field, next)));
      }
    }
    Map<String, Object> answer = new LinkedHashMap<>();
    for (String f : ContractData.strings(spec.get("answer"))) answer.put(f, updated.get(f));
    if (answer.containsKey(keyField) && answer.get(keyField) == null) answer.put(keyField, updated.get(keyField) != null ? updated.get(keyField) : id);
    return ApiResults.ok(answer.isEmpty() ? updated : answer);
  }

  private static Object sent(Map<String, Object> body, String field) {
    Object v = body.get(field);
    return v == null || String.valueOf(v).isBlank() ? null : v;
  }

  /** The next own id in a sample's format ("AUD-2026-004815" -> "AUD-2026-004816"), after the highest taken. */
  static String nextOwnId(String template, List<Object> taken) {
    Matcher m = Pattern.compile("(\\d+)(?!.*\\d)").matcher(template);
    if (!m.find()) return null;
    String head = template.substring(0, m.start());
    String tail = template.substring(m.end());
    long top = Long.parseLong(m.group(1));
    for (Object v : taken) {
      String s = v == null ? "" : String.valueOf(v);
      if (!s.startsWith(head) || !s.endsWith(tail) || s.length() <= head.length() + tail.length()) continue;
      String digits = s.substring(head.length(), s.length() - tail.length());
      if (digits.matches("\\d{1,18}")) top = Math.max(top, Long.parseLong(digits));
    }
    return head + String.format("%0" + m.group(1).length() + "d", top + 1) + tail;
  }
}
