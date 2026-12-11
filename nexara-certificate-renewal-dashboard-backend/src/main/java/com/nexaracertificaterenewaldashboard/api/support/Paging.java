// agent-studio-fingerprint: e4be1c8b7c9ee16a58e55d681c97e3063372028b6d6a736dacc1ba73709d58a2
package com.nexaracertificaterenewaldashboard.api.support;

import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;

/**
 * The page a list request asks for (page - from 1 - and pageSize): that page of the records,
 * its totals in headers (X-Total-Count, X-Page, X-Page-Size, X-Total-Pages). A request that
 * asks for no page gets the whole list exactly as before; design sample data is never paged.
 */
public final class Paging {
  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 500;

  private Paging() {
  }

  /** The page a request asks for: { page (from 1), pageSize or, with a page, size (capped) }, or null when it asks for none. */
  public static int[] wanted(Map<String, String> query) {
    Integer page = number(query, "page");
    Integer size = number(query, "pageSize");
    if (size == null && page != null) size = number(query, "size");
    if (page == null && size == null) return null;
    return new int[] { page == null || page < 1 ? 1 : page, size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE) };
  }

  public static <T> ResponseEntity<ApiResponse<List<T>>> respond(ApiResponse<List<T>> response, Map<String, String> query) {
    int[] wanted = wanted(query);
    if (wanted == null || response == null || response.data() == null || Boolean.TRUE.equals(response.mockData())) {
      return ApiResponse.respond(response, false);
    }
    // a page the database cut (LIMIT / OFFSET) carries its own total
    if (response.data() instanceof PageList<T> page) return withTotals(response, page.total(), page.page(), page.pageSize());
    int p = wanted[0];
    int s = wanted[1];
    List<T> all = response.data();
    int total = all.size();
    int from = (int) Math.min((long) (p - 1) * s, total);
    int to = Math.min(from + s, total);
    return withTotals(new ApiResponse<>(response.success(), all.subList(from, to), response.mockData()), total, p, s);
  }

  private static <T> ResponseEntity<ApiResponse<List<T>>> withTotals(ApiResponse<List<T>> body, long total, int page, int size) {
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(total))
        .header("X-Page", String.valueOf(page))
        .header("X-Page-Size", String.valueOf(size))
        .header("X-Total-Pages", String.valueOf(total == 0 ? 0 : (total + size - 1) / size))
        .body(body);
  }

  private static Integer number(Map<String, String> query, String key) {
    String value = query == null ? null : query.get(key);
    if (value == null || value.isBlank()) return null;
    try {
      return Integer.valueOf(value.trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
