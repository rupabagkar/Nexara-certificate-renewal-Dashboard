// agent-studio-fingerprint: 46b473d1dfbbd85a00b9bd93bd38db93e098955616b5b6626c442fadd478aef1
package com.nexaracertificaterenewaldashboard.api.support;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** The API's success envelope: { success: true, data, mockData? } - the engine's ok() / mock() as a type. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, @JsonInclude(JsonInclude.Include.ALWAYS) T data, Boolean mockData) {
  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, data, null);
  }

  /** Data the design / story supplied (no stored record yet): flagged, as the engine flags it. */
  public static <T> ApiResponse<T> mock(T data) {
    return new ApiResponse<>(true, data, true);
  }

  /** The engine's ok() / mock() result as a typed response (its data mapped by as). */
  @SuppressWarnings("unchecked")
  public static <T> ApiResponse<T> of(java.util.Map<String, Object> result, java.util.function.Function<java.util.Map<String, Object>, T> as) {
    Object d = result == null ? null : result.get("data");
    T data = d instanceof java.util.Map<?, ?> m ? as.apply((java.util.Map<String, Object>) m) : null;
    return new ApiResponse<>(true, data, result != null && Boolean.TRUE.equals(result.get("mockData")) ? Boolean.TRUE : null);
  }

  /** The response fields the acceptance criteria name, on every record of the data (the engine's ensureFields). */
  public ApiResponse<T> ensureFields(java.util.List<String> fields) {
    java.util.List<?> targets = data instanceof java.util.List<?> l ? l : java.util.Collections.singletonList(data);
    for (Object t : targets) {
      if (!(t instanceof ApiRecord r)) continue;
      for (String field : fields) {
        if (r.has(field)) continue;
        String years = field.endsWith("Years") ? field.substring(0, field.length() - 5) : field + "Years";
        r.put(field, r.value(years));
      }
    }
    return this;
  }

  /** A result with no data: { success } (a delete). */
  public record Status(boolean success) {
    public static ResponseEntity<Status> respond(Status status) {
      return ResponseEntity.ok(status);
    }
  }

  /** The HTTP response: 201 for a create (Location: the new record), 200 otherwise, X-Data-Source: mock for design data. */
  public static <T> ResponseEntity<ApiResponse<T>> respond(ApiResponse<T> response, boolean create) {
    ResponseEntity.BodyBuilder builder = ResponseEntity.status(create ? HttpStatus.CREATED : HttpStatus.OK);
    if (Boolean.TRUE.equals(response.mockData())) builder.header("X-Data-Source", "mock");
    if (create && response.data() instanceof ApiRecord r && r.value("id") != null) {
      try {
        builder.location(org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{id}").buildAndExpand(String.valueOf(r.value("id"))).toUri());
      } catch (IllegalStateException outsideARequest) {
        // called outside an HTTP request (a unit test): no Location
      }
    }
    return builder.body(response);
  }
}
