package com.nexaracertificaterenewaldashboard.api.support;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import tools.jackson.databind.ObjectMapper;

/**
 * The generated handlers' shared behaviour, in one place to call it from:
 * each method delegates to the focused class that owns it (AppEnvironment,
 * ContractData, ApiResults, RequestFields, ContractValidation, DesignData,
 * SessionTokens). New code may call those classes directly.
 */
public final class ApiSupport {
  public static final ObjectMapper JSON = ContractData.JSON;
  public static final BCryptPasswordEncoder PASSWORDS = SessionTokens.PASSWORDS;

  private ApiSupport() {}

  // ---- configuration
  public static String env(String key, String fallback) { return AppEnvironment.env(key, fallback); }
  public static int envInt(String key, int fallback) { return AppEnvironment.envInt(key, fallback); }
  public static boolean isProduction() { return AppEnvironment.isProduction(); }
  public static void checkConfiguration() { AppEnvironment.checkConfiguration(); }

  // ---- contract data
  public static Object data(String key) { return ContractData.data(key); }
  public static Map<String, Object> map(Object value) { return ContractData.map(value); }
  public static List<Map<String, Object>> list(Object value) { return ContractData.list(value); }
  public static List<String> strings(Object value) { return ContractData.strings(value); }
  public static Map<String, String> strMap(Object value) { return ContractData.strMap(value); }

  // ---- results
  public static Map<String, Object> ok(Object data) { return ApiResults.ok(data); }
  public static Map<String, Object> mock(Object data) { return ApiResults.mock(data); }
  public static Map<String, Object> fail(String error) { return ApiResults.fail(error); }
  /** A value as an exact decimal (a number, or text holding one), else null - a calculation's operand. */
  public static java.math.BigDecimal decimal(Object v) {
    if (v == null) return null;
    if (v instanceof java.math.BigDecimal d) return d;
    try { return new java.math.BigDecimal(String.valueOf(v).trim()); } catch (NumberFormatException e) { return null; }
  }
  public static Map<String, Object> envelope(Map<String, Object> siblings, String key, Object items, boolean mock) { return ApiResults.envelope(siblings, key, items, mock); }
  public static ResponseEntity<Object> respond(Map<String, Object> result, boolean create) { return ApiResults.respond(result, create); }

  // ---- requests
  public static Map<String, Object> pick(Map<String, Object> body, List<String> allowed) { return RequestFields.pick(body, allowed); }
  public static Map<String, Object> pickPresent(Map<String, Object> body, List<String> allowed) { return RequestFields.pickPresent(body, allowed); }
  public static void derive(Map<String, Object> payload, Map<String, Object> body, List<Map<String, Object>> rules) { RequestFields.derive(payload, body, rules); }
  public static void assign(Map<String, Object> payload, List<Map<String, Object>> records, List<Map<String, Object>> rules) { RequestFields.assign(payload, records, rules); }
  public static String lowerTrim(Object value) { return RequestFields.lowerTrim(value); }
  public static Map<String, Object> multipartBody(MultipartHttpServletRequest request, String fileField, boolean multiple) { return RequestFields.multipartBody(request, fileField, multiple); }
  public static ResponseEntity<Object> validateTypes(Map<String, Object> body, Map<String, String> types) { return ContractValidation.validateTypes(body, types); }
  public static ResponseEntity<Object> validateRules(Map<String, Object> body, List<Map<String, Object>> fields) { return ContractValidation.validateRules(body, fields); }
  static Instant toInstant(Object v) { return ContractValidation.toInstant(v); }

  // ---- design-shown data
  public static List<Map<String, Object>> filterByQuery(List<Map<String, Object>> rows, List<String> keys, Map<String, String> query) { return DesignData.filterByQuery(rows, keys, query); }
  public static List<Map<String, Object>> byDateRange(List<Map<String, Object>> rows, Map<String, Object> ranges, Map<String, String> query) { return DesignData.byDateRange(rows, ranges, query); }
  public static boolean dateRangeAsked(Map<String, Object> ranges, Map<String, String> query) { return DesignData.dateRangeAsked(ranges, query); }
  public static List<Map<String, Object>> byStoryFilters(List<Map<String, Object>> rows, Object filters, Map<String, String> query) { return StoryRules.byStoryFilters(rows, filters, query); }
  public static Map<String, Object> recordAction(Store store, String id, Map<String, Object> body, Map<String, Object> spec, Map<String, Object> sample, List<Map<String, Object>> lookups, Store audit, String label) { return StoryRules.recordAction(store, id, body, spec, sample, lookups, audit, label); }
  public static boolean storyFilterAsked(Object filters, Map<String, String> query) { return StoryRules.storyFilterAsked(filters, query); }
  public static Map<String, String> withoutParams(Map<String, String> query, List<String> params) { return StoryRules.withoutParams(query, params); }
  public static List<String> queryKeys(Map<String, String> query) { return DesignData.queryKeys(query); }
  public static List<Map<String, Object>> search(List<Map<String, Object>> rows, List<String> keys, Map<String, String> query) { return DesignData.search(rows, keys, query); }
  public static List<Map<String, Object>> sorted(List<Map<String, Object>> rows, Map<String, Object> spec, Map<String, String> query) { return DesignData.sorted(rows, spec, query); }
  public static List<Map<String, Object>> page(List<Map<String, Object>> rows, Map<String, Object> spec, Map<String, String> query) { return DesignData.page(rows, spec, query); }
  public static Map<String, Object> paging(Map<String, Object> result, int total, Map<String, Object> spec, Map<String, String> query) { return ApiResults.paging(result, total, spec, query); }
  public static boolean searchMatches(Map<String, Object> row, List<String> keys, Map<String, String> query) { return DesignData.searchMatches(row, keys, query); }
  public static Map<String, Object> lookup(List<Map<String, Object>> records, String id) { return DesignData.lookup(records, id); }
  public static Map<String, Object> shownReturn(Map<String, Object> record, Map<String, Object> shown, boolean fresh) { return DesignData.shownReturn(record, shown, fresh); }
  public static Map<String, Object> ensureFields(Map<String, Object> result, List<String> fields) { return DesignData.ensureFields(result, fields); }
  static Object fresh(String key, Object value) { return DesignData.fresh(key, value); }

  // ---- sessions
  public static Map<String, Object> authenticatedUser(jakarta.servlet.http.HttpServletRequest request) { return SessionTokens.authenticatedUser(request); }
  public static Map<String, Object> verifyJwt(String token) { return SessionTokens.verifyJwt(token); }
  public static String randomHex(int bytes) { return SessionTokens.randomHex(bytes); }
  public static Map<String, Object> session(Map<String, Object> user) { return SessionTokens.session(user); }
  public static String signJwt(String id, String email, long seconds) { return SessionTokens.signJwt(id, email, seconds); }
}
