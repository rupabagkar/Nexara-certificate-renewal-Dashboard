package com.nexaracertificaterenewaldashboard.api.jobs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * The jobs the story runs on a schedule (its "Trigger: ... > Scheduler > <job>" blocks): each calls its
 * endpoints on this server every interval. <JOB>_INTERVAL_MS and <JOB>_FIRST_RUN_MS change a job's
 * timing; SCHEDULED_JOBS=off stops them all. A failed run is logged and retried on the next cycle.
 */
@Configuration
@EnableScheduling
public class ScheduledStoryJobs {
  private static final Logger LOG = LoggerFactory.getLogger(ScheduledStoryJobs.class);
  private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  private final Environment env;
  private final java.util.Map<String, AtomicBoolean> running = new java.util.concurrent.ConcurrentHashMap<>();

  public ScheduledStoryJobs(Environment env) {
    this.env = env;
  }

  private record Call(String method, String path, List<String> timeFields) {}

  /** EscalationJob: GET /api/v1/escalations/config, POST /api/v1/escalations/tier2/trigger, POST /api/v1/escalations/tier1/trigger. */
  @Scheduled(initialDelayString = "${ESCALATION_JOB_FIRST_RUN_MS:60000}", fixedDelayString = "${ESCALATION_JOB_INTERVAL_MS:900000}")
  public void escalationJob() {
    run("EscalationJob", List.of(
        new Call("GET", "/api/v1/escalations/config", List.of()),
        new Call("POST", "/api/v1/escalations/tier2/trigger", List.of("evaluationTimestamp")),
        new Call("POST", "/api/v1/escalations/tier1/trigger", List.of("evaluationTimestamp"))));
  }

  private void run(String job, List<Call> calls) {
    String off = String.valueOf(env.getProperty("SCHEDULED_JOBS", "")).trim();
    if (off.matches("(?i)off|false|0|no")) return;
    AtomicBoolean busy = running.computeIfAbsent(job, k -> new AtomicBoolean(false));
    if (!busy.compareAndSet(false, true)) return;
    try {
      String port = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
      for (Call call : calls) {
        String now = Instant.now().toString();
        String body = call.timeFields().stream().map(f -> "\"" + f + "\":\"" + now + "\"").collect(Collectors.joining(",", "{", "}"));
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + call.path()))
            .timeout(Duration.ofSeconds(60))
            .header("Content-Type", "application/json")
            .header("X-Scheduled-Job", job);
        request = "GET".equals(call.method())
            ? request.GET()
            : request.method(call.method(), HttpRequest.BodyPublishers.ofString(body));
        HttpResponse<String> response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
          throw new IllegalStateException(call.method() + " " + call.path() + " answered " + response.statusCode());
        }
      }
      LOG.info("[jobs] {} ran ({} call{})", job, calls.size(), calls.size() == 1 ? "" : "s");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      LOG.error("[jobs] {} failed: {} - it runs again on its next cycle", job, e.getMessage());
    } finally {
      busy.set(false);
    }
  }
}
