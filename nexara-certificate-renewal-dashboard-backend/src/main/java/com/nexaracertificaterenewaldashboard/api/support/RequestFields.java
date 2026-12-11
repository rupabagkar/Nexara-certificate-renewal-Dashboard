package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** A request's fields as the contract takes them: picked, derived, and multipart bodies. */
public final class RequestFields {
  private RequestFields() {}

  /** The request fields the contract names (all of the body when it names none). */
  public static Map<String, Object> pick(Map<String, Object> body, List<String> allowed) {
    if (allowed.isEmpty()) return body == null ? new LinkedHashMap<>() : new LinkedHashMap<>(body);
    return pickPresent(body, allowed);
  }

  public static Map<String, Object> pickPresent(Map<String, Object> body, List<String> allowed) {
    Map<String, Object> out = new LinkedHashMap<>();
    if (body != null) for (String f : allowed) if (body.containsKey(f)) out.put(f, body.get(f));
    return out;
  }

  /** Display fields of the resource's list a narrower create request does not carry. */
  public static void derive(Map<String, Object> payload, Map<String, Object> body, List<Map<String, Object>> rules) {
    for (Map<String, Object> rule : rules) {
      String field = String.valueOf(rule.get("field"));
      Object value = null;
      if (rule.get("from") != null) value = payload.get(String.valueOf(rule.get("from")));
      else if (rule.get("fileNameOf") != null && body != null && body.get(String.valueOf(rule.get("fileNameOf"))) instanceof Map<?, ?> file) value = file.get("originalname");
      else if (Boolean.TRUE.equals(rule.get("now"))) value = Instant.now().toString();
      if (value != null) payload.put(field, value);
    }
  }

  /**
   * The values the system assigns in the story's format (assignedValues.mjs): its date parts today
   * (UTC), its digits the next number after the highest one the records hold under the same prefix -
   * every record its own, whatever the request sent.
   */
  public static void assign(Map<String, Object> payload, List<Map<String, Object>> records, List<Map<String, Object>> rules) {
    java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneOffset.UTC);
    for (Map<String, Object> rule : rules) {
      String field = String.valueOf(rule.get("field"));
      StringBuilder head = new StringBuilder();
      StringBuilder tail = new StringBuilder();
      int digits = 1;
      boolean afterDigits = false;
      for (Object o : rule.get("parts") instanceof List<?> l ? l : List.of()) {
        if (!(o instanceof Map<?, ?> part)) continue;
        StringBuilder to = afterDigits ? tail : head;
        if (part.get("digits") instanceof Number n) { digits = Math.max(1, n.intValue()); afterDigits = true; }
        else if (part.get("text") != null) to.append(part.get("text"));
        else switch (String.valueOf(part.get("date"))) {
          case "YYYY" -> to.append(String.format("%04d", today.getYear()));
          case "YY" -> to.append(String.format("%02d", today.getYear() % 100));
          case "MM" -> to.append(String.format("%02d", today.getMonthValue()));
          case "DD" -> to.append(String.format("%02d", today.getDayOfMonth()));
          default -> { }
        }
      }
      java.util.regex.Pattern own = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(head.toString()) + "(\\d+)" + java.util.regex.Pattern.quote(tail.toString()));
      long last = 0;
      for (Map<String, Object> r : records == null ? List.<Map<String, Object>>of() : records) {
        java.util.regex.Matcher m = own.matcher(String.valueOf(r.get(field)));
        if (m.matches() && m.group(1).length() < 19) last = Math.max(last, Long.parseLong(m.group(1)));
      }
      payload.put(field, head + String.format("%0" + digits + "d", last + 1) + tail);
    }
  }

  public static String lowerTrim(Object value) {
    return value == null ? null : String.valueOf(value).toLowerCase(Locale.ROOT).trim();
  }

  /** A multipart request as one body: its fields plus the file(s) under the contract's file field. */
  public static Map<String, Object> multipartBody(MultipartHttpServletRequest request, String fileField, boolean multiple) {
    Map<String, Object> body = new LinkedHashMap<>();
    request.getParameterMap().forEach((k, v) -> body.put(k, v.length == 1 ? v[0] : List.of(v)));
    List<Map<String, Object>> files = new ArrayList<>();
    for (MultipartFile f : request.getFiles(fileField)) {
      // multer's file description (Express), without the bytes.
      Map<String, Object> info = new LinkedHashMap<>();
      info.put("fieldname", fileField);
      info.put("originalname", f.getOriginalFilename());
      info.put("encoding", "7bit");
      info.put("mimetype", f.getContentType());
      info.put("size", f.getSize());
      files.add(info);
    }
    if (multiple) body.put(fileField, files);
    else if (!files.isEmpty()) body.put(fileField, files.get(0));
    return body;
  }
}
