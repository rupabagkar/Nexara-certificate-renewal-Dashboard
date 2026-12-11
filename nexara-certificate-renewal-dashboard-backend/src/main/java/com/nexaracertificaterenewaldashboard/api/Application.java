package com.nexaracertificaterenewaldashboard.api;

import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.io.IOException;
import java.net.ServerSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
  private static final Logger LOG = LoggerFactory.getLogger(Application.class);

  public static void main(String[] args) {
    ApiSupport.checkConfiguration();
    System.setProperty("logging.level.root", rootLogLevel(ApiSupport.env("LOG_LEVEL", "info")));
    int wanted = ApiSupport.envInt("PORT", 3000);
    // Development: move to the next free port when this one is busy (as the
    // Express server does). Production: the platform's port, exactly.
    int port = ApiSupport.isProduction() ? wanted : firstFreePort(wanted);
    if (port != wanted) LOG.warn("Port {} is busy, using port {} instead", wanted, port);
    System.setProperty("server.port", String.valueOf(port));
    SpringApplication.run(Application.class, args);
  }

  /** LOG_LEVEL as the Express backend's winston levels (error / warn / info / http / verbose / debug / silly). */
  static String rootLogLevel(String level) {
    return switch (level.trim().toLowerCase(java.util.Locale.ROOT)) {
      case "error" -> "ERROR";
      case "warn" -> "WARN";
      case "http", "verbose", "debug" -> "DEBUG";
      case "silly", "trace" -> "TRACE";
      default -> "INFO";
    };
  }

  /** The first free port from start (ten tried). */
  static int firstFreePort(int start) {
    for (int p = start; p < start + 10; p++) {
      try (ServerSocket socket = new ServerSocket(p)) {
        return socket.getLocalPort();
      } catch (IOException busy) {
        // try the next one
      }
    }
    throw new IllegalStateException("No available ports found between " + start + " and " + (start + 9));
  }
}
