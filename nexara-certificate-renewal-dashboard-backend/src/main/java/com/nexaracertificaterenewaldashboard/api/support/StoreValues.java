// agent-studio-fingerprint: dab07ff94c26fbe6f083da00a082cffba56de3af99eefef81b55ce10fe81c658
package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Record values to entity fields and back - the same conversions as the JDBC store. */
public final class StoreValues {
  /** Query keys that page / sort / search rather than filter. */
  static final Set<String> NOT_FILTERS = Set.of("page", "limit", "offset", "sort", "order", "sortBy", "sortOrder", "q", "search", "query", "keyword", "term");

  private StoreValues() { }

  /** A record passes the filters a request carries (a field it does not have is not filtered). */
  public static boolean matches(Map<String, Object> record, Map<String, String> filters) {
    if (filters == null) return true;
    for (Map.Entry<String, String> f : filters.entrySet()) {
      if (NOT_FILTERS.contains(f.getKey()) || f.getValue() == null || f.getValue().isEmpty()) continue;
      if (record.containsKey(f.getKey()) && !String.valueOf(record.get(f.getKey())).equals(f.getValue())) return false;
    }
    return true;
  }

  public static String text(Object v) {
    if (v == null) return null;
    if (v instanceof Map<?, ?> || v instanceof List<?>) return json(v);
    return String.valueOf(v);
  }

  public static Double number(Object v) {
    if (v == null) return null;
    try {
      return v instanceof Number n ? n.doubleValue() : Double.valueOf(String.valueOf(v).trim());
    } catch (NumberFormatException e) {
      return null; // not a number: stored empty
    }
  }

  /** A whole number (an existing schema's bigint / integer column); anything else stored empty. */
  public static Long whole(Object v) {
    if (v == null) return null;
    try {
      if (v instanceof Number n) return n.doubleValue() == Math.rint(n.doubleValue()) ? n.longValue() : null;
      return Long.valueOf(String.valueOf(v).trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** An exact amount (an existing schema's numeric / decimal column), parsed from its text - never through a double. */
  public static java.math.BigDecimal decimal(Object v) {
    if (v == null) return null;
    try {
      return v instanceof java.math.BigDecimal d ? d : new java.math.BigDecimal(String.valueOf(v).trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** A calendar date (YYYY-MM-DD; a date-time keeps its UTC date); anything else stored empty. */
  public static java.time.LocalDate localDate(Object v) {
    if (v == null) return null;
    if (v instanceof java.time.LocalDate d) return d;
    String text = String.valueOf(v).trim();
    try {
      if (text.matches("\\d{4}-\\d{2}-\\d{2}")) return java.time.LocalDate.parse(text);
      java.time.Instant at = ApiSupport.toInstant(v);
      return at == null ? null : at.atZone(java.time.ZoneOffset.UTC).toLocalDate();
    } catch (RuntimeException e) {
      return null;
    }
  }

  public static Boolean bool(Object v) {
    return v == null ? null : (v instanceof Boolean b ? b : Boolean.valueOf("true".equalsIgnoreCase(String.valueOf(v))));
  }

  public static Instant instant(Object v) {
    return v == null ? null : ApiSupport.toInstant(v);
  }

  public static String json(Object v) {
    if (v == null) return null;
    try {
      return ApiSupport.JSON.writeValueAsString(v);
    } catch (Exception e) {
      return null;
    }
  }

  public static Object readText(String v) {
    return v;
  }

  public static Object readLocalDate(java.time.LocalDate v) {
    return v == null ? null : v.toString();
  }

  public static Object readDecimal(java.math.BigDecimal v) {
    return v;
  }

  public static Object readWhole(Long v) {
    return v;
  }

  public static Object readNumber(Double v) {
    if (v == null) return null;
    double d = v;
    return d == Math.rint(d) && Math.abs(d) < 1e15 ? (Object) (long) d : d;
  }

  public static Object readBool(Boolean v) {
    return v;
  }

  public static Object readInstant(Instant v) {
    return v == null ? null : DateTimeFormatter.ISO_INSTANT.format(v.truncatedTo(ChronoUnit.MILLIS)).replaceFirst("(\\d{2}:\\d{2}:\\d{2})Z$", "$1.000Z");
  }

  public static Object readJson(String v) {
    if (v == null) return null;
    try {
      return ApiSupport.JSON.readValue(v, Object.class);
    } catch (Exception e) {
      return v;
    }
  }
}
