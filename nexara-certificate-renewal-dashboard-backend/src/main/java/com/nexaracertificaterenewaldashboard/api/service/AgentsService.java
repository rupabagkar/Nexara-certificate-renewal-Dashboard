package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.persistence.AgentsStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/agents - generated from the API contracts. */
@Service
public class AgentsService {
  private static final Logger LOG = LoggerFactory.getLogger(AgentsService.class);
  private final AgentsStore agentsStore;

  public AgentsService(AgentsStore agentsStore) {
    this.agentsStore = agentsStore;
  }

  public Map<String, Object> getHealth(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    List<Map<String, Object>> items;
    try {
      items = agentsStore.findAll(query);
    } catch (RuntimeException e) {
      // a real database's failure is reported, never answered with sample rows
      if (ApiSupport.isProduction() || !agentsStore.mockWhenEmpty()) throw e;
      items = List.of();
    }
    if (items.isEmpty() && agentsStore.mockWhenEmpty()) {
      LOG.info("[MockDataFallback] agents: no records stored - serving design sample data mock data");
      return ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AgentsService.getHealth.mockSiblings")), "agents", ApiSupport.filterByQuery(ApiSupport.list(ApiSupport.data("AgentsService.getHealth.mock")), ApiSupport.queryKeys(query), query), true);
    }
    return ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AgentsService.getHealth.siblings")), "agents", items, false);
  }

  public Map<String, Object> getActivity(Map<String, Object> body, Map<String, String> params, Map<String, String> query) {
    List<Map<String, Object>> items;
    try {
      items = agentsStore.findAll(query);
    } catch (RuntimeException e) {
      // a real database's failure is reported, never answered with sample rows
      if (ApiSupport.isProduction() || !agentsStore.mockWhenEmpty()) throw e;
      items = List.of();
    }
    if (items.isEmpty() && agentsStore.mockWhenEmpty()) {
      LOG.info("[MockDataFallback] agents: no records stored - serving design sample data mock data");
      List<Map<String, Object>> sample = ApiSupport.sorted(ApiSupport.filterByQuery(ApiSupport.list(ApiSupport.data("AgentsService.getActivity.mock")), ApiSupport.strings(ApiSupport.data("AgentsService.getActivity.queryKeys")), query), ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query);
      return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AgentsService.getActivity.mockSiblings")), "data", ApiSupport.page(sample, ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query), true), sample.size(), ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query);
    }
    List<Map<String, Object>> rows = ApiSupport.sorted(items, ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query);
    return ApiSupport.paging(ApiSupport.envelope(ApiSupport.map(ApiSupport.data("AgentsService.getActivity.siblings")), "data", ApiSupport.page(rows, ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query), false), rows.size(), ApiSupport.map(ApiSupport.data("AgentsService.getActivity.listQuery")), query);
  }
}
