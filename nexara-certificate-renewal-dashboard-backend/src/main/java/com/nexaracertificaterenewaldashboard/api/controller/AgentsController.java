package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.service.AgentsService;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/agents - generated from the API contracts. */
@RestController
public class AgentsController {
  private final AgentsService agentsService;

  public AgentsController(AgentsService agentsService) {
    this.agentsService = agentsService;
  }

  @GetMapping("/api/v1/agents/health")
  public ResponseEntity<Object> getHealth(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(agentsService.getHealth(Map.of(), params, query), false);
  }

  @GetMapping("/api/v1/agents/activity")
  public ResponseEntity<Object> getActivity(@PathVariable Map<String, String> params, @RequestParam Map<String, String> query) {
    return ApiSupport.respond(agentsService.getActivity(Map.of(), params, query), false);
  }
}
