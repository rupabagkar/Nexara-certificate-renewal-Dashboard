package com.nexaracertificaterenewaldashboard.api.support;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Configuration: the environment first, then .env (the Express backend reads .env through dotenv). */
public final class AppEnvironment {
  private static final Logger LOG = LoggerFactory.getLogger(AppEnvironment.class);
  private static final Map<String, String> DOTENV = readDotEnv();

  private AppEnvironment() {}

  /** The environment, then <KEY>_FILE, then .env, else the fallback. */
  public static String env(String key, String fallback) {
    String v = environment(key);
    if (v == null || v.isEmpty()) v = fromFile(key);
    if (v == null || v.isEmpty()) v = DOTENV.get(key);
    return v == null || v.isEmpty() ? fallback : v;
  }

  private static String environment(String key) {
    String v = System.getProperty(key);
    return v == null || v.isEmpty() ? System.getenv(key) : v;
  }

  private static String given(String key) {
    String v = environment(key);
    return v == null || v.isEmpty() ? DOTENV.get(key) : v;
  }

  /**
   * <KEY>_FILE (in the environment or .env): the value is the content of that file (a Docker or
   * Kubernetes secret, a file outside the project) - so a password such as DB_PASSWORD need not be
   * written in .env; it wins over .env's own <KEY>. A file that cannot be read stops the start; its
   * content is never logged.
   */
  private static String fromFile(String key) {
    String file = given(key + "_FILE");
    if (file == null || file.isEmpty()) return null;
    try {
      return Files.readString(Path.of(file), StandardCharsets.UTF_8).strip();
    } catch (Exception e) {
      throw new IllegalStateException(key + "_FILE names a file that cannot be read: " + file, e);
    }
  }

  public static int envInt(String key, int fallback) {
    try {
      return Integer.parseInt(env(key, String.valueOf(fallback)).trim());
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  public static boolean isProduction() {
    return "production".equalsIgnoreCase(env("APP_ENV", env("NODE_ENV", "development")));
  }

  /** Production refuses to start with a placeholder secret; development warns. */
  public static void checkConfiguration() {
    String secret = env("JWT_SECRET", "");
    if (secret.length() >= 16 && !secret.matches("(?i).*(change|your-secret|secret-key|placeholder).*")) return;
    String problem = "JWT_SECRET must be a strong secret of at least 16 characters (not the template value)";
    if (isProduction()) {
      LOG.error("Configuration error: {}", problem);
      System.exit(1);
    }
    LOG.warn("Configuration: {}", problem);
  }

  /**
   * .env, then the backend's own .env when this is one of its services (services/<name>, the
   * backend folder holding mvnw): a setting given once there, such as DB_PASSWORD, reaches every
   * service. The nearest file wins; an empty value is taken as not given.
   */
  private static Map<String, String> readDotEnv() {
    Map<String, String> out = new HashMap<>();
    Path dir = Path.of("").toAbsolutePath();
    for (int up = 0; dir != null && up < 3; up++, dir = dir.getParent()) {
      readDotEnvInto(dir.resolve(".env"), out);
      if (Files.exists(dir.resolve("mvnw")) || Files.exists(dir.resolve("mvnw.cmd"))) break;
    }
    return out;
  }

  private static void readDotEnvInto(Path file, Map<String, String> out) {
    try {
      for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
        String t = line.trim();
        if (t.isEmpty() || t.startsWith("#") || !t.contains("=")) continue;
        int i = t.indexOf('=');
        String value = t.substring(i + 1).trim();
        if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"))) {
          value = value.substring(1, value.length() - 1);
        }
        String key = t.substring(0, i).trim();
        if (out.getOrDefault(key, "").isEmpty()) out.put(key, value);
      }
    } catch (Exception noDotEnv) {
      // no .env here: the environment only
    }
  }
}
