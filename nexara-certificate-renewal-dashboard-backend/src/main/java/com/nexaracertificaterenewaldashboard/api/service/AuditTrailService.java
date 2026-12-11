package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.AuditTrailsStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiException;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.RuleNotifications;
import com.nexaracertificaterenewaldashboard.api.support.RuleSupport;
import com.nexaracertificaterenewaldashboard.api.support.SampleData;
import com.nexaracertificaterenewaldashboard.api.support.Store;
import com.nexaracertificaterenewaldashboard.api.support.Stores;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/audit-trail - generated from the API contracts. */
@Service
public class AuditTrailService {
  private static final Logger LOG = LoggerFactory.getLogger(AuditTrailService.class);
  private final AuditTrailsStore auditTrailsStore;

  public AuditTrailService(AuditTrailsStore auditTrailsStore) {
    this.auditTrailsStore = auditTrailsStore;
  }

  public Map<String, Object> post(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    Map<String, Object> payload = ApiSupport.pick(body, ApiSupport.strings(ApiSupport.data("AuditTrailService.post.allowed")));
    ApiSupport.derive(payload, body, ApiSupport.list(ApiSupport.data("AuditTrailService.post.derived")));
    Map<String, Object> created = RuleSupport.persist(() -> auditTrailsStore.create(payload), 3, "operations", true, "audit record");
    return ApiSupport.shownReturn(created, ApiSupport.map(ApiSupport.data("AuditTrailService.post.shown")), true);
  }

  public Map<String, Object> get(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    List<Map<String, Object>> items;
    try {
      items = auditTrailsStore.findAll(ApiSupport.withoutParams(query, ApiSupport.strings(ApiSupport.data("AuditTrailService.get.filterParams"))));
    } catch (RuntimeException e) {
      // a real database's failure is reported, never answered with sample rows
      if (ApiSupport.isProduction() || !auditTrailsStore.mockWhenEmpty()) throw e;
      items = List.of();
    }
    if (items.isEmpty() && auditTrailsStore.mockWhenEmpty()) {
      LOG.info("[MockDataFallback] audit-trails: no records stored - serving design sample data mock data");
      List<Map<String, Object>> sample = ApiSupport.sorted(ApiSupport.byStoryFilters(ApiSupport.filterByQuery(ApiSupport.list(ApiSupport.data("AuditTrailService.get.mock")), ApiSupport.strings(ApiSupport.data("AuditTrailService.get.queryKeys")), query), ApiSupport.data("AuditTrailService.get.storyFilters"), query), ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query);
      return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AuditTrailService.get.mockSiblings")), "data", ApiSupport.page(sample, ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query), true), sample.size(), ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query);
    }
    List<Map<String, Object>> rows = ApiSupport.sorted(ApiSupport.byStoryFilters(items, ApiSupport.data("AuditTrailService.get.storyFilters"), query), ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query);
    return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AuditTrailService.get.siblings")), "data", ApiSupport.page(rows, ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query), false), rows.size(), ApiSupport.map(ApiSupport.data("AuditTrailService.get.listQuery")), query);
  }
}
