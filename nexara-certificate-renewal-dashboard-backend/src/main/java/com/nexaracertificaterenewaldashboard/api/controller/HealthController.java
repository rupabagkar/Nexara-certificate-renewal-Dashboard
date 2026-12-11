package com.nexaracertificaterenewaldashboard.api.controller;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
  @GetMapping("/api/health")
  public Map<String, Object> health() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", "ok");
    body.put("timestamp", Instant.now().toString());
    body.put("uptime", ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0);
    return body;
  }

  @GetMapping("/")
  public Map<String, Object> root() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("message", "nexara-certificate-renewal-dashboard-frontend API Server");
    body.put("version", "1.0.0");
    body.put("endpoints", Map.of("health", "/api/health", "docs", "/api-docs"));
    return body;
  }
}
