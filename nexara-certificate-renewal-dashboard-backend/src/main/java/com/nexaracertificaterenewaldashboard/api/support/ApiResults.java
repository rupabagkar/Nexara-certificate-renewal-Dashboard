package com.nexaracertificaterenewaldashboard.api.support;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** Handler results - the Express backend's envelopes - and the HTTP response for one. */
public final class ApiResults {
  private ApiResults() {}

  public static Map<String, Object> ok(Object data) {
    Map<String, Object> r = new LinkedHashMap<>();
    r.put("success", true);
    r.put("data", data);
    return r;
  }

  public static Map<String, Object> mock(Object data) {
    Map<String, Object> r = ok(data);
    r.put("mockData", true);
    return r;
  }

  public static Map<String, Object> fail(String error) {
    Map<String, Object> r = new LinkedHashMap<>();
    r.put("success", false);
    r.put("error", error);
    return r;
  }

  /** The story's own collection envelope: its sibling fields plus the collection under its key. */
  public static Map<String, Object> envelope(Map<String, Object> siblings, String key, Object items, boolean mock) {
    Map<String, Object> r = new LinkedHashMap<>(siblings);
    r.put(key, items);
    if (mock) r.put("mockData", true);
    // stored records: a total-count field answers the rows returned (every match, no paging)
    else if (items instanceof java.util.Collection) {
      for (String k : COUNT_KEYS) if (r.containsKey(k)) r.put(k, ((java.util.Collection<?>) items).size());
    }
    return r;
  }

  /** The total of a paged answer with no count field, sent as X-Total-Count and never in the body. */
  static final String TOTAL_HEADER_KEY = "__totalCount";
  private static final String[] COUNT_KEYS = { "totalRecords", "total", "totalCount", "totalItems", "recordCount", "count" };

  /** A paged list answer: its total-count fields hold every matching row, its page fields the page sent (DesignData.page). */
  public static Map<String, Object> paging(Map<String, Object> result, int total, Map<String, Object> spec, Map<String, String> query) {
    if (spec == null || spec.isEmpty() || query == null) return result;
    for (String k : COUNT_KEYS) if (result.containsKey(k)) result.put(k, total);
    // a page cut by the story's own page parameters, in an answer with no count field: the total goes
    // in the X-Total-Count header (respond), so a paged table still knows how many pages there are
    boolean counted = false;
    for (String k : COUNT_KEYS) counted |= result.containsKey(k);
    if (!counted && spec.get("size") != null) result.put(TOTAL_HEADER_KEY, total);
    // the page fields echo the page answered: the one sent, else the first page (its base), all its rows in
    // one page when no size is sent (as DesignData.page answers it)
    int rowsSent = 0;
    for (Object v : result.values()) if (v instanceof java.util.Collection<?> c) { rowsSent = c.size(); break; }
    for (String role : new String[] { "page", "size", "offset" }) {
      Object name = spec.get(role);
      if (name == null || !result.containsKey(String.valueOf(name))) continue;
      String sent = query.get(String.valueOf(name));
      if (sent != null && sent.trim().matches("\\d+")) result.put(String.valueOf(name), Integer.parseInt(sent.trim()));
      else if (role.equals("page")) result.put(String.valueOf(name), spec.get("base") instanceof Number n ? n.intValue() : 1);
      else if (role.equals("size")) result.put(String.valueOf(name), rowsSent);
      else result.put(String.valueOf(name), 0);
    }
    return result;
  }

  /** The HTTP response for a handler result - status codes as the Express controllers set them. */
  public static ResponseEntity<Object> respond(Map<String, Object> result, boolean create) {
    ResponseEntity.BodyBuilder builder;
    Object body = result;
    if (result != null && Boolean.FALSE.equals(result.get("success"))) {
      String message = String.valueOf(result.get("error") != null ? result.get("error") : (result.get("message") != null ? result.get("message") : ""));
      int status = statusOf(result, message);
      String name = reason(status);
      Map<String, Object> failure = new LinkedHashMap<>(result);
      failure.put("success", false);
      if (failure.get("error") == null) failure.put("error", name);
      failure.put("message", message.isEmpty() ? name : message);
      body = failure;
      builder = ResponseEntity.status(HttpStatus.valueOf(status));
    } else {
      builder = ResponseEntity.status(create ? HttpStatus.CREATED : HttpStatus.OK);
      // a create's new record: Location
      if (create && result != null && result.get("data") instanceof Map<?, ?> created && created.get("id") != null) {
        try {
          builder.location(org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequestUri()
              .path("/{id}").buildAndExpand(String.valueOf(created.get("id"))).toUri());
        } catch (IllegalStateException outsideARequest) {
          // called outside an HTTP request (a unit test): no Location
        }
      }
    }
    if (result != null && Boolean.TRUE.equals(result.get("mockData"))) builder.header("X-Data-Source", "mock");
    if (result != null && result.get(TOTAL_HEADER_KEY) instanceof Number total) {
      builder.header("X-Total-Count", String.valueOf(total));
      Map<String, Object> plain = new LinkedHashMap<>(result);
      plain.remove(TOTAL_HEADER_KEY);
      if (body == result) body = plain;
    }
    return builder.body(body);
  }

  /** A failure's status: its own, else the one its message names. */
  private static int statusOf(Map<String, Object> result, String message) {
    if (result.get("status") instanceof Number n) return n.intValue();
    if (message.matches("(?is).*not found.*")) return 404;
    if (message.matches("(?is).*(invalid credentials|unauthori[sz]ed|not authenticated).*")) return 401;
    return message.matches("(?is).*(already|exists|in use|duplicate).*") ? 409 : 400;
  }

  private static String reason(int status) {
    return switch (status) {
      case 400 -> "Bad Request";
      case 401 -> "Unauthorized";
      case 403 -> "Forbidden";
      case 404 -> "Not Found";
      case 409 -> "Conflict";
      default -> "Error";
    };
  }
}
