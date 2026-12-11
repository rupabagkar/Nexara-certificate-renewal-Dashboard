package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.CertificatesStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/certificates - generated from the API contracts. */
@Service
public class CertificatesService {
  private static final Logger LOG = LoggerFactory.getLogger(CertificatesService.class);
  private final CertificatesStore certificatesStore;

  public CertificatesService(CertificatesStore certificatesStore) {
    this.certificatesStore = certificatesStore;
  }

  public Map<String, Object> get(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    List<Map<String, Object>> items;
    try {
      items = certificatesStore.findAll(ApiSupport.withoutParams(query, ApiSupport.strings(ApiSupport.data("CertificatesService.get.filterParams"))));
    } catch (RuntimeException e) {
      // a real database's failure is reported, never answered with sample rows
      if (ApiSupport.isProduction() || !certificatesStore.mockWhenEmpty()) throw e;
      items = List.of();
    }
    if (items.isEmpty() && certificatesStore.mockWhenEmpty()) {
      LOG.info("[MockDataFallback] certificates: no records stored - serving design sample data mock data");
      List<Map<String, Object>> sample = ApiSupport.sorted(ApiSupport.byStoryFilters(ApiSupport.filterByQuery(ApiSupport.list(ApiSupport.data("CertificatesService.get.mock")), ApiSupport.strings(ApiSupport.data("CertificatesService.get.queryKeys")), query), ApiSupport.data("CertificatesService.get.storyFilters"), query), ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query);
      return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("CertificatesService.get.mockSiblings")), "data", ApiSupport.page(sample, ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query), true), sample.size(), ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query);
    }
    List<Map<String, Object>> rows = ApiSupport.sorted(ApiSupport.byStoryFilters(items, ApiSupport.data("CertificatesService.get.storyFilters"), query), ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query);
    return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("CertificatesService.get.siblings")), "data", ApiSupport.page(rows, ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query), false), rows.size(), ApiSupport.map(ApiSupport.data("CertificatesService.get.listQuery")), query);
  }
}
