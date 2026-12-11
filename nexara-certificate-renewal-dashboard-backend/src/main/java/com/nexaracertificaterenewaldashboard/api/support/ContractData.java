package com.nexaracertificaterenewaldashboard.api.support;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** The story's contract data (contract-data.json): each handler's design values, by "Service.method.name". */
public final class ContractData {
  public static final ObjectMapper JSON = new ObjectMapper();
  private static final Map<String, Object> DATA = readContractData();

  private ContractData() {}

  /** A fresh copy of one value of a handler's contract data ("Service.method.name"). */
  public static Object data(String key) {
    int dot = key.lastIndexOf('.');
    Object handler = DATA.get(key.substring(0, dot));
    Object value = handler instanceof Map<?, ?> m ? m.get(key.substring(dot + 1)) : null;
    return value == null ? null : JSON.convertValue(value, Object.class);
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> map(Object value) {
    return value instanceof Map<?, ?> m ? new LinkedHashMap<>((Map<String, Object>) m) : new LinkedHashMap<>();
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> list(Object value) {
    List<Map<String, Object>> out = new ArrayList<>();
    if (value instanceof Collection<?> c) for (Object o : c) if (o instanceof Map<?, ?> m) out.add(new LinkedHashMap<>((Map<String, Object>) m));
    return out;
  }

  public static List<String> strings(Object value) {
    List<String> out = new ArrayList<>();
    if (value instanceof Collection<?> c) for (Object o : c) out.add(String.valueOf(o));
    return out;
  }

  public static Map<String, String> strMap(Object value) {
    Map<String, String> out = new LinkedHashMap<>();
    if (value instanceof Map<?, ?> m) m.forEach((k, v) -> out.put(String.valueOf(k), String.valueOf(v)));
    return out;
  }

  private static Map<String, Object> readContractData() {
    try (InputStream in = ContractData.class.getResourceAsStream("/contract-data.json")) {
      if (in == null) return Map.of();
      return JSON.readValue(in, new TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      throw new IllegalStateException("contract-data.json is not readable", e);
    }
  }
}
