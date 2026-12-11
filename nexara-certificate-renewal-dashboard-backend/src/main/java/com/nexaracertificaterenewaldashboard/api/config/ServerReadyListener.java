package com.nexaracertificaterenewaldashboard.api.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/** Writes the port to .port for the frontend proxy and logs where the API runs. */
@Component
public class ServerReadyListener implements ApplicationListener<WebServerInitializedEvent> {
  private static final Logger LOG = LoggerFactory.getLogger(ServerReadyListener.class);

  @Override
  public void onApplicationEvent(WebServerInitializedEvent event) {
    int port = event.getWebServer().getPort();
    try {
      Files.writeString(Path.of(".port"), String.valueOf(port), StandardCharsets.UTF_8);
    } catch (Exception e) {
      LOG.warn("Could not write .port: {}", e.getMessage());
    }
    LOG.info("Server running on http://localhost:{}", port);
    LOG.info("API Documentation: http://localhost:{}/api-docs", port);
    LOG.info("Health Check: http://localhost:{}/api/health", port);
  }
}
