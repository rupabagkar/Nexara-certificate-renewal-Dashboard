// agent-studio-fingerprint: a3527c1e1983fe743a2d2008871bd976ed42dcd62356b4a77a4619c009945a9f
package com.nexaracertificaterenewaldashboard.api.persistence;

import com.nexaracertificaterenewaldashboard.api.model.AuditTrailsRecord;
import com.nexaracertificaterenewaldashboard.api.support.InMemoryStore;
import com.nexaracertificaterenewaldashboard.api.support.Store;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** The audit_trails table's records for the services, kept in memory (no database selected - as the Express backend). */
@Component
public class AuditTrailsStore implements Store {
  // registered under the resource key its sample rows (seed-data.json) and lookups (lookups.json) use
  private final Store memory = InMemoryStore.of("audit-trails");

  @Override
  public boolean mockWhenEmpty() {
    return memory.mockWhenEmpty();
  }

  @Override
  public boolean inMemory() {
    return true;
  }

  @Override
  public List<Map<String, Object>> findAll(Map<String, String> filters) {
    return memory.findAll(filters);
  }

  @Override
  public Map<String, Object> findById(String id) {
    return memory.findById(id);
  }

  @Override
  public Map<String, Object> findByField(String field, Object value) {
    return memory.findByField(field, value);
  }

  @Override
  public Map<String, Object> create(Map<String, Object> data) {
    return memory.create(data);
  }

  @Override
  public Map<String, Object> update(String id, Map<String, Object> data) {
    return memory.update(id, data);
  }

  @Override
  public boolean delete(String id) {
    return memory.delete(id);
  }

  /** The records matching the filters, oldest first (typed). */
  public List<AuditTrailsRecord> records(Map<String, String> filters) {
    return findAll(filters).stream().map(AuditTrailsRecord::fromMap).toList();
  }

  /** No database here: the caller pages the whole list (null), as before. */
  public com.nexaracertificaterenewaldashboard.api.support.PageList<AuditTrailsRecord> page(Map<String, String> filters, int page, int size) {
    return null;
  }

  /** One record by id ("singleton": the first). */
  public Optional<AuditTrailsRecord> record(String id) {
    return Optional.ofNullable(findById(id)).map(AuditTrailsRecord::fromMap);
  }

  /** A new record from the request's fields. */
  public AuditTrailsRecord insert(Map<String, Object> data) {
    return AuditTrailsRecord.fromMap(create(data));
  }

  /** The record updated with the request's fields, if it exists. */
  public Optional<AuditTrailsRecord> modify(String id, Map<String, Object> data) {
    return Optional.ofNullable(update(id, data)).map(AuditTrailsRecord::fromMap);
  }
}
