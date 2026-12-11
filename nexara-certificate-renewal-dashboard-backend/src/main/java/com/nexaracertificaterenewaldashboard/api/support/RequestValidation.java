package com.nexaracertificaterenewaldashboard.api.support;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Request validation in the Express (Joi) format: 400 { success: false,
 * error: "Validation Error", message, details: [{ field, message }] }, the
 * problems in field order, a field's base check (empty text, unreadable date)
 * reported alone - so every backend answers an invalid request alike.
 */
public final class RequestValidation {
  /** Marks a field's base check: when it fails, the field's other checks are not reported. */
  public interface Base extends jakarta.validation.Payload { }

  private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
  private static final Validator VALIDATOR = FACTORY.getValidator();
  private static final JsonMapper MAPPER = JsonMapper.builder().build();
  /** The request attribute holding the body as sent (RequestBodyCapture). */
  public static final String RAW_BODY = RequestValidation.class.getName() + ".body";

  private RequestValidation() { }

  /** The request sent, or - no body sent - the empty request, validated as one. */
  public static <T> T present(T request, Supplier<T> empty) {
    if (request != null) {
      ResponseEntity<Object> whole = wholeBody(request.getClass(), null);
      if (whole != null) throw new Invalid(whole);
      return request;
    }
    T none = empty.get();
    List<ConstraintViolation<?>> violations = new ArrayList<>(VALIDATOR.validate(none));
    if (!violations.isEmpty()) throw new Invalid(response(none.getClass(), violations));
    return none;
  }

  /** The 400 response for these violations of one request record. */
  public static ResponseEntity<Object> response(Class<?> dto, Collection<ConstraintViolation<?>> violations) {
    return response(dto, violations, Map.of());
  }

  /** The 400 response for these violations and wrong types (by JSON name: a field's type problem is its only one). */
  static ResponseEntity<Object> response(Class<?> dto, Collection<ConstraintViolation<?>> violations, Map<String, String> wrongTypes) {
    String[][] fields = fieldsOf(dto);
    List<String> order = Arrays.stream(fields).map(f -> f[0]).toList();
    Map<String, List<ConstraintViolation<?>>> byField = new LinkedHashMap<>();
    for (String f : order) byField.put(f, new ArrayList<>());
    for (ConstraintViolation<?> v : violations) byField.computeIfAbsent(fieldOf(v), k -> new ArrayList<>()).add(v);
    List<Map<String, Object>> details = new ArrayList<>();
    for (Map.Entry<String, List<ConstraintViolation<?>>> e : byField.entrySet()) {
      String wrongType = wrongTypes.get(jsonName(fields, e.getKey()));
      if (wrongType != null) {
        details.add(problem(jsonName(fields, e.getKey()), wrongType));
        continue;
      }
      List<ConstraintViolation<?>> list = new ArrayList<>(e.getValue());
      if (list.isEmpty()) continue;
      List<Annotation> declared = declaredConstraints(dto, e.getKey());
      list.sort(Comparator.comparingInt(v -> {
        int i = declared.indexOf(v.getConstraintDescriptor().getAnnotation());
        return i < 0 ? Integer.MAX_VALUE : i;
      }));
      List<ConstraintViolation<?>> base = list.stream().filter(v -> v.getConstraintDescriptor().getPayload().contains(Base.class)).toList();
      for (ConstraintViolation<?> v : base.isEmpty() ? list : base.subList(0, 1)) details.add(problem(jsonName(fields, e.getKey()), v.getMessage()));
    }
    return badRequest(details);
  }

  /** A value of the wrong JSON type for a record field (Jackson stopped binding), as that field's type problem; else null. */
  public static ResponseEntity<Object> typeProblem(Throwable error) {
    for (Throwable t = error; t != null; t = t.getCause()) {
      // the body itself is not an object (an array, a string, a number): the
      // Express / ASP.NET answer, without the internal class name Jackson names
      if (t instanceof MismatchedInputException m && m.getPath().isEmpty()) {
        return badRequest(List.of(problem("", "value must be of type object")));
      }
      if (t instanceof MismatchedInputException m && !m.getPath().isEmpty()) {
        var ref = m.getPath().get(0);
        Object from = ref.from(); // Jackson 3
        Class<?> dto = from instanceof Class<?> c ? c : (from == null ? null : from.getClass());
        String field = ref.getPropertyName();
        String message = dto == null || field == null ? null : typeProblems(dto).get(field);
        ResponseEntity<Object> whole = message == null ? null : wholeBody(dto, field);
        if (whole != null) return whole;
        if (message != null) return badRequest(List.of(problem(field, message)));
      }
    }
    return null;
  }

  /**
   * The body as sent, when a field holds a value of the wrong JSON type: the
   * 400 with every field's problem - wrong types, and the other fields'
   * checks - in field order, as Joi answers. Null when every type is right
   * (or the body is not at hand).
   */
  public static ResponseEntity<Object> wholeBody(Class<?> dto, String alsoWrong) {
    Map<String, Object> sent = rawBody();
    if (sent == null) return null;
    Map<String, String> kinds = kindsOf(dto);
    Map<String, String> messages = typeProblems(dto);
    Map<String, String> wrong = new LinkedHashMap<>();
    for (Map.Entry<String, String> k : kinds.entrySet()) {
      String field = k.getKey();
      if (sent.containsKey(field) && (field.equals(alsoWrong) || !ofKind(k.getValue(), sent.get(field))) && messages.containsKey(field)) wrong.put(field, messages.get(field));
    }
    if (wrong.isEmpty()) return null;
    Map<String, Object> rest = new LinkedHashMap<>();
    for (String[] f : fieldsOf(dto)) if (sent.containsKey(f[1]) && !wrong.containsKey(f[1])) rest.put(f[1], sent.get(f[1]));
    Set<? extends ConstraintViolation<?>> violations;
    try {
      violations = VALIDATOR.validate(MAPPER.convertValue(rest, dto));
    } catch (RuntimeException e) {
      return null;
    }
    return response(dto, new ArrayList<>(violations), wrong);
  }

  /** Is this JSON value of the kind (absent / null: the field's other checks decide)? */
  static boolean ofKind(String kind, Object v) {
    if (v == null) return true;
    return switch (kind) {
      case "number!" -> v instanceof Number || v instanceof String s && !s.isBlank() && numeric(s);
      case "number" -> v instanceof Number || v instanceof String s && (s.isEmpty() || numeric(s));
      case "boolean" -> v instanceof Boolean || "true".equals(v) || "false".equals(v);
      case "array" -> v instanceof Collection<?>;
      case "object" -> v instanceof Map<?, ?>;
      case "string", "email", "date" -> v instanceof String;
      default -> true;
    };
  }

  private static boolean numeric(String s) {
    String t = s.trim();
    if (t.isEmpty() || !t.chars().allMatch(c -> Character.isDigit(c) || c == '.' || c == '-' || c == '+' || c == 'e' || c == 'E')) return false;
    try {
      Double.parseDouble(t);
      return true;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> rawBody() {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    Object bytes = attributes == null ? null : attributes.getAttribute(RAW_BODY, RequestAttributes.SCOPE_REQUEST);
    if (!(bytes instanceof byte[] b) || b.length == 0) return null;
    try {
      Object body = MAPPER.readValue(b, Object.class);
      return body instanceof Map<?, ?> m ? (Map<String, Object>) m : null;
    } catch (Exception unreadable) {
      return null;
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, String> kindsOf(Class<?> dto) {
    try {
      return (Map<String, String>) dto.getField("KINDS").get(null);
    } catch (ReflectiveOperationException | ClassCastException e) {
      return Map.of();
    }
  }

  /** A date as the Joi schema converts it: ISO-8601 UTC with milliseconds. */
  public static String isoDate(String value) {
    Instant d = toInstant(value);
    return d == null ? value
        : DateTimeFormatter.ISO_INSTANT.format(d.truncatedTo(ChronoUnit.MILLIS)).replaceFirst("(\\d{2}:\\d{2}:\\d{2})Z$", "$1.000Z");
  }

  /** A number as the Joi schema converts it: whole numbers as integers. */
  public static Object number(Number n) {
    double d = n.doubleValue();
    return d == Math.rint(d) && Math.abs(d) < 1e15 ? (Object) (long) d : n;
  }

  /** A date / date-time value, or null when it is not one. */
  public static Instant toInstant(Object v) {
    if (!(v instanceof String s) || s.isBlank()) return null;
    String t = s.trim();
    try {
      if (t.matches("^\\d{4}-\\d{2}-\\d{2}$")) return LocalDate.parse(t).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
      if (t.matches(".*([zZ]|[+-]\\d{2}:?\\d{2})$")) return java.time.OffsetDateTime.parse(t.replaceFirst("([+-]\\d{2})(\\d{2})$", "$1:$2")).toInstant();
      return LocalDateTime.parse(t).atZone(java.time.ZoneId.systemDefault()).toInstant();
    } catch (RuntimeException e) {
      return null;
    }
  }

  /** An empty body that fails validation: answered by the exception handler. */
  public static final class Invalid extends RuntimeException {
    private final transient ResponseEntity<Object> response;

    Invalid(ResponseEntity<Object> response) {
      super("Validation Error", null, false, false);
      this.response = response;
    }

    public ResponseEntity<Object> response() {
      return response;
    }
  }

  private static String fieldOf(ConstraintViolation<?> v) {
    String path = String.valueOf(v.getPropertyPath());
    int dot = path.indexOf('.');
    return dot < 0 ? path : path.substring(0, dot);
  }

  private static String[][] fieldsOf(Class<?> dto) {
    try {
      return (String[][]) dto.getField("FIELDS").get(null);
    } catch (ReflectiveOperationException | ClassCastException e) {
      return new String[0][];
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, String> typeProblems(Class<?> dto) {
    try {
      return (Map<String, String>) dto.getField("TYPE_PROBLEMS").get(null);
    } catch (ReflectiveOperationException | ClassCastException e) {
      return Map.of();
    }
  }

  private static String jsonName(String[][] fields, String javaName) {
    for (String[] f : fields) if (f[0].equals(javaName)) return f[1];
    return javaName;
  }

  /** The field's constraints in declaration order (repeated ones unwrapped), then the record's own. */
  private static List<Annotation> declaredConstraints(Class<?> dto, String field) {
    List<Annotation> out = new ArrayList<>();
    try {
      Field f = dto.getDeclaredField(field);
      for (Annotation a : f.getAnnotations()) out.addAll(unwrap(a));
    } catch (NoSuchFieldException e) {
      // a class-level check reported on this field
    }
    for (Annotation a : dto.getAnnotations()) out.addAll(unwrap(a));
    return out;
  }

  private static List<Annotation> unwrap(Annotation a) {
    try {
      var value = a.annotationType().getMethod("value");
      if (value.getReturnType().isArray() && Annotation.class.isAssignableFrom(value.getReturnType().getComponentType())) {
        return Arrays.asList((Annotation[]) value.invoke(a));
      }
    } catch (ReflectiveOperationException e) {
      // not a container
    }
    return List.of(a);
  }

  private static Map<String, Object> problem(String field, String message) {
    Map<String, Object> d = new LinkedHashMap<>();
    d.put("field", field);
    d.put("message", message);
    return d;
  }

  private static ResponseEntity<Object> badRequest(List<Map<String, Object>> details) {
    Map<String, Object> r = new LinkedHashMap<>();
    r.put("success", false);
    r.put("error", "Validation Error");
    r.put("message", String.join("; ", details.stream().map(d -> String.valueOf(d.get("message"))).toList()));
    r.put("details", details);
    return ResponseEntity.badRequest().body(r);
  }
}
