package com.nexaracertificaterenewaldashboard.api.service;

import com.nexaracertificaterenewaldashboard.api.model.UsersRecord;
import com.nexaracertificaterenewaldashboard.api.persistence.UsersStore;
import com.nexaracertificaterenewaldashboard.api.support.ApiException;
import com.nexaracertificaterenewaldashboard.api.support.ApiResponse;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.PageList;
import com.nexaracertificaterenewaldashboard.api.support.Paging;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic for /api/users - generated from the API contracts. */
@Service
public class UsersService {
  private static final Logger LOG = LoggerFactory.getLogger(UsersService.class);
  private final UsersStore usersStore;

  public UsersService(UsersStore usersStore) {
    this.usersStore = usersStore;
  }

  public ApiResponse<List<UsersRecord>> getMePermissions(Map<String, String> query) {
    List<UsersRecord> items;
    PageList<UsersRecord> paged = null;
    try {
      int[] wanted = Paging.wanted(query);
      paged = wanted == null ? null : usersStore.page(query, wanted[0], wanted[1]);
      items = paged != null ? paged : usersStore.records(query);
    } catch (RuntimeException e) {
      // a real database's failure is reported, never answered with sample rows
      if (ApiSupport.isProduction() || !usersStore.mockWhenEmpty()) throw e;
      items = List.of();
    }
    // sample data only for a table with no records at all - never for a page past the last one
    if ((paged != null ? paged.total() == 0 : items.isEmpty()) && usersStore.mockWhenEmpty()) {
      LOG.info("[MockDataFallback] users: no records stored - serving Response Contract schema mock data");
      return ApiResponse.mock(ApiSupport.filterByQuery(ApiSupport.list(ApiSupport.data("UsersService.getMePermissions.mock")), ApiSupport.queryKeys(query), query).stream().map(UsersRecord::fromMap).toList());
    }
    return ApiResponse.ok(items);
  }
}
