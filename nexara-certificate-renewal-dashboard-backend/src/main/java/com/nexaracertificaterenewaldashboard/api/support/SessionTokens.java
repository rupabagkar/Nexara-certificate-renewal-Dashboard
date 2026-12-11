package com.nexaracertificaterenewaldashboard.api.support;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Passwords and sessions: bcrypt hashes and HS256 JWTs over JWT_SECRET, as the Express backend signs them. */
public final class SessionTokens {
  public static final BCryptPasswordEncoder PASSWORDS = new BCryptPasswordEncoder(10);

  private SessionTokens() {}

  /**
   * The signed-in user of a request ({ id, email, iat, exp } from its
   * "Authorization: Bearer <token>"), or null - the Express backend's
   * authenticate() check, for a route a developer wants to protect:
   *   if (SessionTokens.authenticatedUser(request) == null) return ResponseEntity.status(401).body(...);
   */
  public static Map<String, Object> authenticatedUser(jakarta.servlet.http.HttpServletRequest request) {
    String header = request.getHeader("Authorization");
    return header != null && header.startsWith("Bearer ") ? verifyJwt(header.substring(7).trim()) : null;
  }

  /** The claims of a token this API signed (HS256, JWT_SECRET) that has not expired, else null. */
  @SuppressWarnings("unchecked")
  public static Map<String, Object> verifyJwt(String token) {
    try {
      String[] parts = token.split("\\.");
      if (parts.length != 3) return null;
      byte[] expected = hmac(parts[0] + "." + parts[1]);
      if (!java.security.MessageDigest.isEqual(expected, Base64.getUrlDecoder().decode(parts[2]))) return null;
      Map<String, Object> claims = ContractData.JSON.readValue(Base64.getUrlDecoder().decode(parts[1]), Map.class);
      Object exp = claims.get("exp");
      if (exp instanceof Number n && n.longValue() < Instant.now().getEpochSecond()) return null;
      return claims;
    } catch (Exception e) {
      return null;
    }
  }

  /** n random bytes as hex (reset tokens). */
  public static String randomHex(int bytes) {
    byte[] b = new byte[bytes];
    new java.security.SecureRandom().nextBytes(b);
    StringBuilder out = new StringBuilder();
    for (byte x : b) out.append(String.format("%02x", x));
    return out.toString();
  }

  /** { token, user } for a signed-in user: a 1-hour HS256 JWT over id and email, the password hash left out. */
  public static Map<String, Object> session(Map<String, Object> user) {
    Map<String, Object> safe = new LinkedHashMap<>(user);
    safe.remove("hashedPassword");
    Map<String, Object> out = new LinkedHashMap<>();
    // (a user with a role: the token carries it, for the routes that ask for one)
    Object role = user.get("role");
    out.put("token", signJwt(String.valueOf(user.get("id")), String.valueOf(user.get("email")), 3600, role == null ? null : String.valueOf(role)));
    out.put("user", safe);
    return out;
  }

  public static String signJwt(String id, String email, long seconds) {
    return signJwt(id, email, seconds, null);
  }

  /** A session token; its role claim only when there is one. */
  public static String signJwt(String id, String email, long seconds, String role) {
    try {
      long now = Instant.now().getEpochSecond();
      Map<String, Object> claims = new LinkedHashMap<>();
      claims.put("id", id);
      claims.put("email", email);
      if (role != null) claims.put("role", role);
      claims.put("iat", now);
      claims.put("exp", now + seconds);
      Base64.Encoder b64 = Base64.getUrlEncoder().withoutPadding();
      String header = b64.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
      String payload = b64.encodeToString(ContractData.JSON.writeValueAsBytes(claims));
      return header + "." + payload + "." + b64.encodeToString(hmac(header + "." + payload));
    } catch (Exception e) {
      throw new IllegalStateException("Could not sign the session token", e);
    }
  }

  private static byte[] hmac(String content) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(AppEnvironment.env("JWT_SECRET", "development-only-secret-change-me").getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
    return mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
  }
}
