package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What the design shows: its sample rows narrowed by the query, and the fields a response must carry. */
public final class DesignData {
  private static final Pattern DIGITS_AT_END = Pattern.compile("\\d+(?=\\D*$)");
  private static final Pattern MONTH_WORD = Pattern.compile("\\b(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\.?");
  private static final Pattern DAY_WORD = Pattern.compile("\\b(?:Sun|Mon|Tue|Wed|Thu|Fri|Sat)[a-z]*\\.?");

  private DesignData() {}

  /** The story's query values narrow the sample rows as a real search would. */
  public static List<Map<String, Object>> filterByQuery(List<Map<String, Object>> rows, List<String> keys, Map<String, String> query) {
    List<Map<String, Object>> out = new ArrayList<>();
    for (Map<String, Object> row : rows) if (matches(row, keys, query)) out.add(row);
    return out;
  }

  private static final Pattern DATE_SPAN = Pattern.compile("(\\d+)\\s*(day|week|month)s?", Pattern.CASE_INSENSITIVE);
  private static final Pattern LOOKS_BACK = Pattern.compile("\\b(?:last|past|ago|previous|since|older)\\b", Pattern.CASE_INSENSITIVE);

  /**
   * A filter on a span of days ({ parameter: date field }): the rows whose date is in the span its
   * value selects - "Expiring in 7 days" from today to 7 days ahead, "Last 2 weeks" the 14 days
   * before today. A value with no number ("All") keeps every row.
   */
  public static List<Map<String, Object>> byDateRange(List<Map<String, Object>> rows, Map<String, Object> ranges, Map<String, String> query) {
    if (rows == null || ranges == null || ranges.isEmpty() || query == null) return rows;
    List<Map<String, Object>> out = rows;
    for (Map.Entry<String, Object> range : ranges.entrySet()) {
      java.time.LocalDate[] span = dateSpan(query.get(range.getKey()));
      if (span == null) continue;
      String field = String.valueOf(range.getValue());
      List<Map<String, Object>> kept = new ArrayList<>();
      for (Map<String, Object> row : out) {
        java.time.LocalDate date = isoDate(row.get(field));
        if (date != null && !date.isBefore(span[0]) && !date.isAfter(span[1])) kept.add(row);
      }
      out = kept;
    }
    return out;
  }

  /** Whether the request selects a span of days for any of these filters (a page is then cut after it). */
  public static boolean dateRangeAsked(Map<String, Object> ranges, Map<String, String> query) {
    if (ranges == null || query == null) return false;
    for (String parameter : ranges.keySet()) if (dateSpan(query.get(parameter)) != null) return true;
    return false;
  }

  /** The [first, last] day a value selects, or null when it names no span. */
  static java.time.LocalDate[] dateSpan(String value) {
    if (value == null) return null;
    java.util.regex.Matcher m = DATE_SPAN.matcher(value);
    if (!m.find()) return null;
    long n = Long.parseLong(m.group(1));
    String unit = m.group(2).toLowerCase(java.util.Locale.ROOT);
    boolean back = LOOKS_BACK.matcher(value).find();
    java.time.LocalDate today = java.time.LocalDate.now();
    long signed = back ? -n : n;
    java.time.LocalDate other = unit.startsWith("month") ? today.plusMonths(signed) : today.plusDays(signed * (unit.startsWith("week") ? 7 : 1));
    return back ? new java.time.LocalDate[] { other, today } : new java.time.LocalDate[] { today, other };
  }

  private static java.time.LocalDate isoDate(Object value) {
    String s = value == null ? "" : String.valueOf(value);
    if (s.length() < 10) return null;
    try {
      return java.time.LocalDate.parse(s.substring(0, 10));
    } catch (java.time.DateTimeException e) {
      return null;
    }
  }

  /** The values a request actually sent, paging and sorting aside: the filter when the story names none. */
  public static List<String> queryKeys(Map<String, String> query) {
    List<String> out = new ArrayList<>();
    if (query == null) return out;
    for (String k : query.keySet()) {
      if (!k.matches("(?i)page|pagesize|page_size|perpage|per_page|limit|offset|size|skip|take|sort\\w*|order\\w*")) out.add(k);
    }
    return out;
  }

  private static boolean matches(Map<String, Object> row, List<String> keys, Map<String, String> query) {
    for (String k : keys) {
      String want = query == null || query.get(k) == null ? "" : query.get(k).trim().toLowerCase(Locale.ROOT);
      if (want.isEmpty()) continue;
      String field = row.keySet().stream().filter(f -> f.equalsIgnoreCase(k)).findFirst().orElse(null);
      if (field != null) {
        if (!String.valueOf(row.get(field) == null ? "" : row.get(field)).toLowerCase(Locale.ROOT).equals(want)) return false;
      } else if (!searchMatches(row, List.of(k), query)) return false;
    }
    return true;
  }

  /** The rows in the order the story's sort parameters ask: numbers as numbers, text ignoring case, empty values last. */
  public static List<Map<String, Object>> sorted(List<Map<String, Object>> rows, Map<String, Object> spec, Map<String, String> query) {
    Object byKey = spec == null ? null : spec.get("sortBy");
    String by = byKey == null || query == null ? null : query.get(String.valueOf(byKey));
    if (by == null || by.isBlank()) return rows;
    Object orderKey = spec.get("sortOrder");
    String order = orderKey == null ? null : query.get(String.valueOf(orderKey));
    boolean desc = order != null && order.trim().toLowerCase(Locale.ROOT).startsWith("desc");
    List<Map<String, Object>> out = new ArrayList<>(rows);
    out.sort((a, b) -> {
      Object x = fieldOf(a, by.trim());
      Object y = fieldOf(b, by.trim());
      boolean xe = x == null || String.valueOf(x).isEmpty();
      boolean ye = y == null || String.valueOf(y).isEmpty();
      if (xe || ye) return xe == ye ? 0 : (xe ? 1 : -1);
      int c = compareValues(x, y);
      return desc ? -c : c;
    });
    return out;
  }

  /** One page of the rows when the request sends the story's page size (page / size or offset / size); every row otherwise. */
  public static List<Map<String, Object>> page(List<Map<String, Object>> rows, Map<String, Object> spec, Map<String, String> query) {
    if (spec == null || spec.get("size") == null || query == null) return rows;
    Integer size = intOf(query.get(String.valueOf(spec.get("size"))));
    if (size == null || size <= 0) return rows;
    long from;
    if (spec.get("offset") != null) {
      Integer offset = intOf(query.get(String.valueOf(spec.get("offset"))));
      from = offset == null ? 0 : Math.max(0, offset);
    } else {
      int base = spec.get("base") instanceof Number n ? n.intValue() : 1;
      Integer p = spec.get("page") == null ? null : intOf(query.get(String.valueOf(spec.get("page"))));
      from = (long) Math.max(0, (p == null ? base : p) - base) * size;
    }
    int start = (int) Math.min(from, rows.size());
    return new ArrayList<>(rows.subList(start, (int) Math.min(rows.size(), (long) start + size)));
  }

  private static Object fieldOf(Map<String, Object> row, String name) {
    for (Map.Entry<String, Object> e : row.entrySet()) if (e.getKey().equalsIgnoreCase(name)) return e.getValue();
    return null;
  }

  private static int compareValues(Object x, Object y) {
    String a = String.valueOf(x).trim();
    String b = String.valueOf(y).trim();
    Double na = numberOf(a);
    Double nb = numberOf(b);
    if (na != null && nb != null) return Double.compare(na, nb);
    // numbers before text: one order for a column mixing both (numeric ids and generated ones) -
    // comparing a pair by whichever rule fits it breaks the sort's contract
    if ((na == null) != (nb == null)) return na != null ? -1 : 1;
    return a.compareToIgnoreCase(b);
  }

  private static Double numberOf(String value) {
    try {
      return Double.parseDouble(value);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private static Integer intOf(String value) {
    if (value == null || !value.trim().matches("-?\\d{1,9}")) return null;
    return Integer.parseInt(value.trim());
  }

  /** The rows a story's free-text search keeps: see searchMatches. */
  public static List<Map<String, Object>> search(List<Map<String, Object>> rows, List<String> keys, Map<String, String> query) {
    List<Map<String, Object>> out = new ArrayList<>();
    for (Map<String, Object> row : rows) if (searchMatches(row, keys, query)) out.add(row);
    return out;
  }

  /** Every term of each search value (split on commas and spaces) is in one of the row's fields, ignoring case. */
  public static boolean searchMatches(Map<String, Object> row, List<String> keys, Map<String, String> query) {
    String all = null;
    for (String k : keys) {
      String want = query == null || query.get(k) == null ? "" : query.get(k).trim().toLowerCase(Locale.ROOT);
      if (want.isEmpty()) continue;
      if (all == null) all = String.join(" ", row.values().stream().map(v -> String.valueOf(v == null ? "" : v)).toList()).toLowerCase(Locale.ROOT);
      for (String term : want.split("[,\\s]+")) if (!term.isEmpty() && !all.contains(term)) return false;
    }
    return true;
  }

  /** The design's own list row for the requested id (its "match" values hold the id). */
  public static Map<String, Object> lookup(List<Map<String, Object>> records, String id) {
    for (Map<String, Object> r : records) {
      if (r.get("match") instanceof Collection<?> match && id != null && match.stream().anyMatch(m -> id.equals(String.valueOf(m)))) {
        return ContractData.map(r.get("record"));
      }
    }
    return Map.of();
  }

  /** The record, plus each design-declared field it lacks as a flagged mock example. */
  public static Map<String, Object> shownReturn(Map<String, Object> record, Map<String, Object> shown, boolean fresh) {
    List<String> missing = shown.keySet().stream().filter(k -> record.get(k) == null).toList();
    if (missing.isEmpty()) return ApiResults.ok(record);
    Map<String, Object> data = new LinkedHashMap<>();
    for (String k : missing) data.put(k, fresh ? fresh(k, shown.get(k)) : shown.get(k));
    data.putAll(record);
    return ApiResults.mock(data);
  }

  /**
   * Response fields the acceptance criteria require are always present (as
   * the Express backend's brownfield patch): on every record of the data, a
   * missing field takes its "...Years" variant's value, else null.
   */
  @SuppressWarnings("unchecked")
  public static Map<String, Object> ensureFields(Map<String, Object> result, List<String> fields) {
    if (result == null) return null;
    Object data = result.get("data");
    List<Object> targets = data instanceof List<?> l ? (List<Object>) l : List.of(data instanceof Map<?, ?> ? data : result);
    for (Object t : targets) {
      if (!(t instanceof Map<?, ?>)) continue;
      Map<String, Object> item = (Map<String, Object>) t;
      for (String field : fields) {
        if (item.containsKey(field)) continue;
        String years = field.endsWith("Years") ? field.substring(0, field.length() - 5) : field + "Years";
        item.put(field, item.get(years));
      }
    }
    return result;
  }

  /** A new record's own number and time, in the format the design shows them. */
  public static Object fresh(String key, Object value) {
    if (!(value instanceof String v)) return value;
    if (key.matches("(?i).*(?:id|number|no|code)$") && v.matches(".*\\d.*") && !v.matches(".*\\s.*")) return freshNumber(v);
    if (!key.matches("(?i).*(?:time|timestamp|date|at|on)$")) return v;
    LocalDateTime now = LocalDateTime.now();
    if (v.matches("^\\d{4}-\\d{2}-\\d{2}T.*")) return Instant.now().toString();
    if (v.matches("^\\d{4}-\\d{2}-\\d{2}$")) return LocalDate.now().toString();
    if (!MONTH_WORD.matcher(v).find()) return v;
    String out = v.replaceFirst("\\b\\d{1,2}:\\d{2}(?::\\d{2})?", String.format(v.matches(".*\\b\\d{1,2}:\\d{2}:\\d{2}.*") ? "%02d:%02d:%02d" : "%02d:%02d", now.getHour(), now.getMinute(), now.getSecond()));
    out = replaceWord(out, DAY_WORD, now.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
    out = replaceWord(out, MONTH_WORD, now.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
    out = out.replaceFirst("\\b\\d{4}\\b", String.valueOf(now.getYear()));
    return out.replaceFirst("\\b\\d{1,2}\\b(?!:)", String.valueOf(now.getDayOfMonth()));
  }

  private static String freshNumber(String v) {
    Matcher m = DIGITS_AT_END.matcher(v);
    if (!m.find()) return v;
    int len = m.group().length();
    long mod = (long) Math.pow(10, Math.min(len, 18));
    long n = Math.floorMod(System.currentTimeMillis() + ThreadLocalRandom.current().nextInt(1000), mod);
    return v.substring(0, m.start()) + String.format("%0" + len + "d", n) + v.substring(m.end());
  }

  private static String replaceWord(String text, Pattern word, String name) {
    Matcher m = word.matcher(text);
    if (!m.find()) return text;
    String w = m.group();
    boolean dot = w.endsWith(".");
    return text.substring(0, m.start()) + (w.replaceAll("\\.$", "").length() <= 4 ? name.substring(0, 3) + (dot ? "." : "") : name) + text.substring(m.end());
  }
}
