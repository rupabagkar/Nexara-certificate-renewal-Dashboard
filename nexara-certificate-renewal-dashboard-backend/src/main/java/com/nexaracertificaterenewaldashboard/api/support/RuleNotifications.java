package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The story's notifications ("Send ... notification to A AND B", alerts after failures): one record each in the
 * "notifications" store - { recipients, priority, channel, message, source, recordId, createdAt, read }.
 * Storing one never fails the action that sends it: a failure is logged.
 */
public final class RuleNotifications {
  private static final Logger LOG = LoggerFactory.getLogger(RuleNotifications.class);

  private RuleNotifications() {}

  public static Store store() {
    return Stores.of("notifications");
  }

  public static Map<String, Object> send(List<String> recipients, String priority, String channel, String message, String source, Object recordId) {
    Map<String, Object> notification = new LinkedHashMap<>();
    notification.put("recipients", String.join(", ", recipients));
    notification.put("priority", priority == null ? "normal" : priority);
    notification.put("channel", channel == null ? "notification" : channel);
    notification.put("message", message);
    notification.put("source", source);
    notification.put("recordId", recordId == null ? null : String.valueOf(recordId));
    notification.put("createdAt", Instant.now().toString());
    notification.put("read", false);
    try {
      Map<String, Object> created = store().create(notification);
      LOG.info("[notify] {} to {} ({}): {}", notification.get("channel"), recipients, notification.get("priority"), message);
      return created;
    } catch (RuntimeException e) {
      LOG.error("[notify] could not store the notification to {} ({}): {}", recipients, message, e.getMessage());
      return null;
    }
  }

  /** Every stored notification, oldest first. */
  public static List<Map<String, Object>> all() {
    return store().findAll(new HashMap<>());
  }
}
