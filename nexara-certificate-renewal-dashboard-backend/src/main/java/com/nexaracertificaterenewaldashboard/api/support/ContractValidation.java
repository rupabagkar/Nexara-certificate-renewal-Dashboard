package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.ResponseEntity;

/** The request checks the Express route validation runs (Joi), with Joi's wording. */
public final class ContractValidation {
  private ContractValidation() {}

  /** Request field types: a 400 response, or null when valid. */
  public static ResponseEntity<Object> validateTypes(Map<String, Object> body, Map<String, String> types) {
    if (body == null || types.isEmpty()) return null;
    List<Map<String, Object>> details = new ArrayList<>();
    for (Map.Entry<String, String> t : types.entrySet()) {
      if (!body.containsKey(t.getKey())) continue;
      String problem = typeProblem(t.getValue(), body.get(t.getKey()));
      if (problem != null) details.add(problem(t.getKey(), t.getKey() + " " + problem));
    }
    return details.isEmpty() ? null : badRequest(details);
  }

  private static String typeProblem(String type, Object v) {
    return switch (type) {
      case "number" -> v == null || "".equals(v) || v instanceof Number || isNumeric(v) ? null : "must be a number";
      case "boolean" -> v instanceof Boolean || "true".equals(v) || "false".equals(v) ? null : "must be a boolean";
      case "array" -> v instanceof Collection<?> ? null : "must be an array";
      case "object" -> v instanceof Map<?, ?> ? null : "must be of type object";
      case "date" -> v instanceof String ? null : "must be a valid date";
      // Joi's order: the type first (Joi.string().email().allow('')), then the format.
      case "email" -> !(v instanceof String s) ? "must be a string" : (s.isEmpty() || s.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") ? null : "must be a valid email");
      case "string" -> v instanceof String ? null : "must be a string";
      default -> null;
    };
  }

  /**
   * Accepted story rules (the Express Joi schema's rules, as data): every
   * problem is reported, with Joi's wording; on success the ruled fields are
   * converted (numbers and dates, as Joi's convert) and every other field is
   * kept as sent. A 400 response, or null when valid.
   */
  public static ResponseEntity<Object> validateRules(Map<String, Object> body, List<Map<String, Object>> fields) {
    Map<String, List<Map<String, Object>>> byField = new LinkedHashMap<>();
    for (Map<String, Object> f : fields) byField.put(str(f.get("name")), new ArrayList<>());
    Map<String, Object> converted = new LinkedHashMap<>();
    Set<String> blank = new HashSet<>();
    for (Map<String, Object> f : fields) {
      String name = str(f.get("name"));
      String label = f.get("label") == null ? name : str(f.get("label"));
      boolean required = ContractData.list(f.get("checks")).stream().anyMatch(c -> "required".equals(c.get("type")));
      // "required when <field> is <value>": required, blank counting as missing, while that field holds the value
      List<Map<String, Object>> whens = ContractData.list(f.get("checks")).stream().filter(c -> "requiredWhen".equals(c.get("type"))).toList();
      boolean requiredNow = whens.stream().anyMatch(c -> body.get(str(c.get("field"))) instanceof String s && s.equalsIgnoreCase(str(c.get("value"))));
      if (requiredNow && (body.get(name) == null || "".equals(body.get(name)))) {
        byField.get(name).add(problem(name, label + " is required"));
        continue;
      }
      if (!body.containsKey(name)) {
        if (required) byField.get(name).add(problem(name, label + " is required"));
        continue;
      }
      Object v = body.get(name);
      // a text field not required may be left blank (or null): kept, its rules skipped
      if (!required && (("string".equals(str(f.get("base"))) || !whens.isEmpty()) && !requiredNow) && (v == null || "".equals(v))) {
        blank.add(name);
        converted.put(name, v);
        continue;
      }
      Object value = converted(str(f.get("base")), v);
      String baseProblem = baseProblem(str(f.get("base")), v, value, label);
      if (baseProblem != null) byField.get(name).add(problem(name, baseProblem));
      else converted.put(name, value);
    }
    Map<String, Object> cleaned = new LinkedHashMap<>();
    for (Map<String, Object> f : fields) {
      String name = str(f.get("name"));
      if (!converted.containsKey(name)) continue;
      String label = f.get("label") == null ? name : str(f.get("label"));
      Object value = converted.get(name);
      if (blank.contains(name)) {
        cleaned.put(name, value);
        continue;
      }
      for (Map<String, Object> c : ContractData.list(f.get("checks"))) {
        String p = ruleProblem(str(c.get("type")), c.get("value"), value, label, converted);
        if (p != null) byField.get(name).add(problem(name, p));
      }
      cleaned.put(name, value instanceof Instant d ? java.time.format.DateTimeFormatter.ISO_INSTANT.format(d.truncatedTo(java.time.temporal.ChronoUnit.MILLIS)).replaceFirst("(\\d{2}:\\d{2}:\\d{2})Z$", "$1.000Z") : value);
    }
    List<Map<String, Object>> details = new ArrayList<>();
    byField.values().forEach(details::addAll);
    if (!details.isEmpty()) return badRequest(details);
    // A field with no rule is kept as sent (the service then keeps its contract's fields).
    body.forEach((k, v) -> { if (!byField.containsKey(k)) cleaned.put(k, v); });
    body.clear();
    body.putAll(cleaned);
    return null;
  }

  /** The value Joi's convert leaves: numbers and dates read, else the value itself (null when unreadable). */
  private static Object converted(String base, Object v) {
    return switch (base) {
      case "number" -> {
        Double n = v instanceof Number num ? num.doubleValue() : (v instanceof String s && !s.isBlank() && isNumeric(s) ? Double.valueOf(s.trim()) : null);
        yield n == null ? null : (n == Math.rint(n) && Math.abs(n) < 1e15 ? (Object) n.longValue() : n);
      }
      case "date" -> toInstant(v);
      default -> v;
    };
  }

  private static String baseProblem(String base, Object v, Object value, String label) {
    return switch (base) {
      case "string" -> !(v instanceof String s) ? label + " must be a string" : (s.isEmpty() ? label + " is not allowed to be empty" : null);
      case "number" -> value == null ? label + " must be a number" : null;
      case "date" -> value == null ? label + " must be a valid date (YYYY-MM-DD)" : null;
      default -> null;
    };
  }

  private static String ruleProblem(String type, Object limit, Object value, String label, Map<String, Object> converted) {
    return switch (type) {
      case "minLength" -> value instanceof String s && s.length() < num(limit) ? label + " length must be at least " + fmt(limit) + " characters long" : null;
      case "maxLength" -> value instanceof String s && s.length() > num(limit) ? label + " length must be less than or equal to " + fmt(limit) + " characters long" : null;
      case "minValue" -> value instanceof Number n && n.doubleValue() < num(limit) ? label + " must be greater than or equal to " + fmt(limit) : null;
      case "maxValue" -> value instanceof Number n && n.doubleValue() > num(limit) ? label + " must be less than or equal to " + fmt(limit) : null;
      case "greaterThan" -> value instanceof Number n && n.doubleValue() <= num(limit) ? label + " must be greater than " + fmt(limit) : null;
      case "email" -> value instanceof String s && !s.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") ? label + " must be a valid email" : null;
      case "url" -> value instanceof String s && !s.matches("(?i)[a-z][a-z0-9+.-]*:[^\\s]+") ? label + " must be a valid uri" : null;
      case "notBeforeField", "notAfterField" -> {
        // The other date unreadable: Joi reports the reference itself.
        if (!(converted.get(str(limit)) instanceof Instant other)) yield label + " date references ref:" + limit + " which must have a valid date format";
        boolean before = "notBeforeField".equals(type);
        yield value instanceof Instant d && (before ? d.isBefore(other) : d.isAfter(other))
            ? label + (before ? " must be greater than or equal to ref:" : " must be less than or equal to ref:") + limit : null;
      }
      default -> null;
    };
  }

  private static ResponseEntity<Object> badRequest(List<Map<String, Object>> details) {
    Map<String, Object> r = new LinkedHashMap<>();
    r.put("success", false);
    r.put("error", "Validation Error");
    r.put("message", String.join("; ", details.stream().map(d -> String.valueOf(d.get("message"))).toList()));
    r.put("details", details);
    return ResponseEntity.badRequest().body(r);
  }

  private static String str(Object o) {
    return String.valueOf(o);
  }

  private static Map<String, Object> problem(String field, String message) {
    Map<String, Object> d = new LinkedHashMap<>();
    d.put("field", field);
    d.put("message", message);
    return d;
  }

  private static double num(Object v) {
    return v instanceof Number n ? n.doubleValue() : Double.parseDouble(String.valueOf(v));
  }

  private static String fmt(Object v) {
    double d = num(v);
    return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
  }

  /** A date as Joi reads one: an ISO date / date-time string or a millisecond timestamp. */
  public static Instant toInstant(Object v) {
    try {
      if (v instanceof Number n) return Instant.ofEpochMilli(n.longValue());
      if (!(v instanceof String s) || s.isBlank()) return null;
      String t = s.trim();
      if (t.matches("^-?\\d+$")) return Instant.ofEpochMilli(Long.parseLong(t));
      if (t.matches("^\\d{4}-\\d{2}-\\d{2}$")) return LocalDate.parse(t).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
      if (t.matches(".*([zZ]|[+-]\\d{2}:?\\d{2})$")) return java.time.OffsetDateTime.parse(t.replaceFirst("([+-]\\d{2})(\\d{2})$", "$1:$2")).toInstant();
      return LocalDateTime.parse(t).atZone(java.time.ZoneId.systemDefault()).toInstant();
    } catch (Exception e) {
      return null;
    }
  }

  private static boolean isNumeric(Object v) {
    try {
      Double.parseDouble(String.valueOf(v));
      return true;
    } catch (NumberFormatException e) {
      return false;
    }
  }
}
