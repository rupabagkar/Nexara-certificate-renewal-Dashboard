package com.nexaracertificaterenewaldashboard.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * The security headers the Express backend sends (helmet's defaults, with a
 * cross-origin resource policy so the frontend dev server can read the API),
 * and one access log line per request in the Apache "combined" format, as
 * its morgan('combined') logger.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityHeadersFilter extends OncePerRequestFilter {
  private static final Logger LOG = LoggerFactory.getLogger("http");
  private static final DateTimeFormatter CLF = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
    response.setHeader("Content-Security-Policy", "default-src 'self';base-uri 'self';font-src 'self' https: data:;form-action 'self';frame-ancestors 'self';img-src 'self' data:;object-src 'none';script-src 'self';script-src-attr 'none';style-src 'self' https: 'unsafe-inline';upgrade-insecure-requests");
    response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
    response.setHeader("Cross-Origin-Resource-Policy", "cross-origin");
    response.setHeader("Origin-Agent-Cluster", "?1");
    response.setHeader("Referrer-Policy", "no-referrer");
    response.setHeader("Strict-Transport-Security", "max-age=15552000; includeSubDomains");
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-DNS-Prefetch-Control", "off");
    response.setHeader("X-Download-Options", "noopen");
    response.setHeader("X-Frame-Options", "SAMEORIGIN");
    response.setHeader("X-Permitted-Cross-Domain-Policies", "none");
    response.setHeader("X-XSS-Protection", "0");
    try {
      chain.doFilter(request, response);
    } finally {
      String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
      String length = response.getHeader("Content-Length");
      String remote = "0:0:0:0:0:0:0:1".equals(request.getRemoteAddr()) ? "::1" : request.getRemoteAddr();
      LOG.info("{} - - [{}] \"{} {}{} {}\" {} {} \"{}\" \"{}\"", remote, ZonedDateTime.now(ZoneOffset.UTC).format(CLF),
          request.getMethod(), request.getRequestURI(), query, request.getProtocol(), response.getStatus(), length == null ? "-" : length,
          header(request, "Referer"), header(request, "User-Agent"));
    }
  }

  private static String header(HttpServletRequest request, String name) {
    String v = request.getHeader(name);
    return v == null ? "-" : v;
  }
}
