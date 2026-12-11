// agent-studio-fingerprint: 2b155808d52fd44eeb24db5447b463c75afcb78e276f930a225fc6acf3cf7aed
package com.nexaracertificaterenewaldashboard.api.persistence;

import com.nexaracertificaterenewaldashboard.api.model.ApprovalsRecord;
import com.nexaracertificaterenewaldashboard.api.support.InMemoryStore;
import com.nexaracertificaterenewaldashboard.api.support.Store;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** The approvals table's records for the services, kept in memory (no database selected - as the Express backend). */
@Component
public class ApprovalsStore implements Store {
  // registered under the resource key its sample rows (seed-data.json) and lookups (lookups.json) use
  private final Store memory = InMemoryStore.of("approvals");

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
  public List<ApprovalsRecord> records(Map<String, String> filters) {
    return findAll(filters).stream().map(ApprovalsRecord::fromMap).toList();
  }

  /** No database here: the caller pages the whole list (null), as before. */
  public com.nexaracertificaterenewaldashboard.api.support.PageList<ApprovalsRecord> page(Map<String, String> filters, int page, int size) {
    return null;
  }

  /** One record by id ("singleton": the first). */
  public Optional<ApprovalsRecord> record(String id) {
    return Optional.ofNullable(findById(id)).map(ApprovalsRecord::fromMap);
  }

  /** A new record from the request's fields. */
  public ApprovalsRecord insert(Map<String, Object> data) {
    return ApprovalsRecord.fromMap(create(data));
  }

  /** The record updated with the request's fields, if it exists. */
  public Optional<ApprovalsRecord> modify(String id, Map<String, Object> data) {
    return Optional.ofNullable(update(id, data)).map(ApprovalsRecord::fromMap);
  }
}
