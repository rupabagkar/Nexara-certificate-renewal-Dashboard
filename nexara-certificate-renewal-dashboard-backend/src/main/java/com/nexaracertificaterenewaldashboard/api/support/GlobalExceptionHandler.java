package com.nexaracertificaterenewaldashboard.api.support;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

/** One error format for every response: { success: false, error, message } - as the Express backend. */
@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler({NoHandlerFoundException.class, HttpRequestMethodNotSupportedException.class})
  public ResponseEntity<Object> notFound(Exception e, HttpServletRequest request) {
    Map<String, Object> body = error("Not Found", request.getMethod() + " " + request.getRequestURI() + " is not a valid endpoint");
    body.put("availableEndpoints", "/api-docs");
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, HttpMediaTypeNotSupportedException.class})
  public ResponseEntity<Object> badRequest(Exception e) {
    // The Express body parser reports a malformed body as a SyntaxError.
    String detail = e.getMessage() == null ? "" : e.getMessage().split("\\R")[0];
    return ResponseEntity.badRequest().body(error(e instanceof HttpMessageNotReadableException ? "SyntaxError" : "Bad Request",
        detail.isEmpty() ? "The request body is not valid JSON for this endpoint" : detail));
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  public ResponseEntity<Object> tooLarge(Exception e) {
    return ResponseEntity.badRequest().body(error("Upload Error", e.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> serverError(Exception e) {
    ResponseEntity<Object> refused = databaseRefusal(e, deleting());
    if (refused != null) {
      LOG.warn("The database refused the request: {}", refused.getBody());
      return refused;
    }
    LOG.error("Error occurred", e);
    String message = ApiSupport.isProduction() ? "Internal Server Error" : String.valueOf(e.getMessage());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error("Internal Server Error", message));
  }

  /** Whether the request being answered is a DELETE (a foreign key refusing it: the record is in use). */
  private static boolean deleting() {
    return org.springframework.web.context.request.RequestContextHolder.getRequestAttributes() instanceof org.springframework.web.context.request.ServletRequestAttributes attributes
        && "DELETE".equalsIgnoreCase(attributes.getRequest().getMethod());
  }

  /**
   * A database refusal the request caused (SQLSTATE): a duplicate (409), a record
   * others point to that a delete would leave them pointing to nothing (409), a
   * missing related record, a missing value, or a value its column does not take
   * (400) - never the SQL itself. Null for anything else.
   */
  private static ResponseEntity<Object> databaseRefusal(Throwable e, boolean deleting) {
    for (Throwable t = e; t != null && t.getCause() != t; t = t.getCause()) {
      // a row someone changed since it was read (@Version): the update is refused, never lost
      if (t.getClass().getName().contains("OptimisticLock")) return ResponseEntity.status(HttpStatus.CONFLICT).body(error("Conflict", "The record was changed by someone else - read it again and retry"));
      if (!(t instanceof java.sql.SQLException sql) || sql.getSQLState() == null) continue;
      String state = sql.getSQLState();
      if (state.equals("23505")) return ResponseEntity.status(HttpStatus.CONFLICT).body(error("Conflict", "A record with the same unique values already exists"));
      if (state.equals("23P01")) return ResponseEntity.status(HttpStatus.CONFLICT).body(error("Conflict", "The record overlaps an existing one"));
      // a foreign key: PostgreSQL's and H2's 23503 (H2's 23506 a missing parent), MySQL's 1451 / 1452
      boolean foreignKey = state.equals("23503") || state.equals("23506") || sql.getErrorCode() == 1451 || sql.getErrorCode() == 1452;
      if (foreignKey && deleting) return ResponseEntity.status(HttpStatus.CONFLICT).body(error("Conflict", "The record is in use by other records and cannot be deleted"));
      if (foreignKey) return ResponseEntity.badRequest().body(error("Bad Request", "A related record does not exist"));
      if (state.equals("23502")) return ResponseEntity.badRequest().body(error("Bad Request", "A required value is missing"));
      if (state.equals("23514") || state.startsWith("22")) return ResponseEntity.badRequest().body(error("Bad Request", "A value is not valid for its field"));
      return null;
    }
    return null;
  }

  private static Map<String, Object> error(String error, String message) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("success", false);
    body.put("error", error);
    body.put("message", message);
    return body;
  }
}
