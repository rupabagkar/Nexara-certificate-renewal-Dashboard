package com.nexaracertificaterenewaldashboard.api.config;

import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Per-IP request limits, as the Express backend's express-rate-limit: a fixed
 * window (RATE_LIMIT_WINDOW_MS, 15 min) of RATE_LIMIT_MAX (300 in production,
 * 1000 in development, where every call comes through one dev proxy) requests on
 * /api and AUTH_RATE_LIMIT_MAX (20) on /api/auth; over it a 429
 * { success: false, error: "Too Many Requests", message }. RateLimit /
 * RateLimit-Policy headers (draft-7). TRUST_PROXY: the client IP comes from
 * X-Forwarded-For.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {
  private final long windowMs = ApiSupport.envInt("RATE_LIMIT_WINDOW_MS", 15 * 60 * 1000);
  private final Limiter auth = new Limiter(ApiSupport.envInt("AUTH_RATE_LIMIT_MAX", 20), "Too many attempts, please try again later.");
  private final Limiter api = new Limiter(ApiSupport.envInt("RATE_LIMIT_MAX", ApiSupport.isProduction() ? 300 : 1000), "Too many requests, please try again later.");

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    // A CORS preflight is answered before the Express limiters run, and its
    // health route is registered before them; /api-docs is not under /api.
    String uri = request.getRequestURI();
    return "OPTIONS".equalsIgnoreCase(request.getMethod()) || !under(uri, "/api") || "/api/health".equals(uri.replaceAll("/+$", ""));
  }

  /** Express's app.use(prefix) match: the prefix as whole path segments (/api/auth, /api/auth/..., not /api/authors). */
  private static boolean under(String uri, String prefix) {
    return uri.equals(prefix) || uri.startsWith(prefix + "/");
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
    String client = clientIp(request);
    if (under(request.getRequestURI(), "/api/auth") && !auth.allow(client, response)) return;
    if (!api.allow(client, response)) return;
    chain.doFilter(request, response);
  }

  private static String clientIp(HttpServletRequest request) {
    String forwarded = request.getHeader("X-Forwarded-For");
    if (!ApiSupport.env("TRUST_PROXY", "").isEmpty() && forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
    return request.getRemoteAddr();
  }

  private final class Limiter {
    private final int limit;
    private final String message;
    private final Map<String, long[]> hits = new ConcurrentHashMap<>(); // client -> { window start, count }

    Limiter(int limit, String message) {
      this.limit = limit;
      this.message = message;
    }

    boolean allow(String client, HttpServletResponse response) throws IOException {
      long now = System.currentTimeMillis();
      long[] w = hits.compute(client, (k, v) -> v == null || now - v[0] >= windowMs ? new long[] { now, 1 } : new long[] { v[0], v[1] + 1 });
      long reset = Math.max(0, (w[0] + windowMs - now + 999) / 1000);
      response.setHeader("RateLimit-Policy", limit + ";w=" + (windowMs / 1000));
      response.setHeader("RateLimit", "limit=" + limit + ", remaining=" + Math.max(0, limit - w[1]) + ", reset=" + reset);
      if (w[1] <= limit) return true;
      response.setHeader("Retry-After", String.valueOf(reset));
      response.setStatus(429);
      response.setContentType("application/json");
      Map<String, Object> body = new LinkedHashMap<>();
      body.put("success", false);
      body.put("error", "Too Many Requests");
      body.put("message", message);
      response.getWriter().write(ApiSupport.JSON.writeValueAsString(body));
      return false;
    }
  }
}
