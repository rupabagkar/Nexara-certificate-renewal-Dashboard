// agent-studio-fingerprint: adebcabd2378246865b746a64b8cdc475863003362921cf5316ffc2dca509da5
package com.nexaracertificaterenewaldashboard.api.support;

/** A record the API answers, by JSON field name (the response-field rules work on any record). */
public interface ApiRecord {
  boolean has(String key);

  Object value(String key);

  void put(String key, Object value);
}
