// agent-studio-fingerprint: 151ad78506887fa44c5dfd155da3e771886d6c629728ffc30d7827bc06da0d14
package com.nexaracertificaterenewaldashboard.api.support;

/** A failed request: its HTTP status and message, answered as { success: false, error, message }. */
public class ApiException extends RuntimeException {
  private final int status;
  private final String error;

  public ApiException(int status, String error, String message) {
    super(message);
    this.status = status;
    this.error = error;
  }

  /** "<Resource> not found" - 404. */
  public static ApiException notFound(String message) {
    return new ApiException(404, message, message);
  }

  /** A request the engine answers with no message of its own - 400 Bad Request. */
  public static ApiException badRequest() {
    return new ApiException(400, "Bad Request", "Bad Request");
  }

  public int status() {
    return status;
  }

  public String error() {
    return error;
  }
}
