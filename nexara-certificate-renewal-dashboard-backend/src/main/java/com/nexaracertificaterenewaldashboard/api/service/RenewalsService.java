package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.RenewalsStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/renewals - generated from the API contracts. */
@Service
public class RenewalsService {
  private static final Logger LOG = LoggerFactory.getLogger(RenewalsService.class);
  private final RenewalsStore renewalsStore;

  public RenewalsService(RenewalsStore renewalsStore) {
    this.renewalsStore = renewalsStore;
  }

  public Map<String, Object> postFailuresFailureIdRetry(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("failureId"));
    LOG.info("renewals retry: id={}", id == null ? null : id.replace('\n', '_').replace('\r', '_'));
    return ApiSupport.recordAction(renewalsStore, id, body, ApiSupport.map(ApiSupport.data("RenewalsService.postFailuresFailureIdRetry.action")), ApiSupport.map(ApiSupport.data("RenewalsService.postFailuresFailureIdRetry.sample")), ApiSupport.list(ApiSupport.data("RenewalsService.postFailuresFailureIdRetry.lookups")), com.nexaracertificaterenewaldashboard.api.support.Stores.of("audit-trails"), "renewal");
  }

  public Map<String, Object> getFailuresFailureId(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    String id = (params == null ? null : params.get("failureId"));
    Map<String, Object> record = renewalsStore.findById(id);
    if (record == null && id != null) record = renewalsStore.findByField("failureId", id);
    if (record != null) return ApiSupport.ok(record);
    // sample data only while the table has no records at all, or for an id the design's rows show: another unknown id among stored records is not found
    if (!renewalsStore.mockWhenEmpty() || (record == null && !renewalsStore.findAll(Map.of()).isEmpty() && ApiSupport.lookup(ApiSupport.list(ApiSupport.data("RenewalsService.getFailuresFailureId.lookups")), id).isEmpty())) return ApiSupport.fail("renewal not found");
    Map<String, Object> data = ApiSupport.map(ApiSupport.data("RenewalsService.getFailuresFailureId.example"));
    data.putAll(ApiSupport.lookup(ApiSupport.list(ApiSupport.data("RenewalsService.getFailuresFailureId.lookups")), id));
    if (id != null) data.put("failureId", id);
    Map<String, Object> result = ApiSupport.ok(data);
    result.put("mockData", true);
    return result;
  }
}
