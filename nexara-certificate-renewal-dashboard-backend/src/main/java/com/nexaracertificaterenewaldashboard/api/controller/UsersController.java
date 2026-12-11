package com.nexaracertificaterenewaldashboard.api.controller;

import com.nexaracertificaterenewaldashboard.api.model.UsersRecord;
import com.nexaracertificaterenewaldashboard.api.service.UsersService;
import com.nexaracertificaterenewaldashboard.api.support.ApiResponse;
import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import com.nexaracertificaterenewaldashboard.api.support.Paging;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

/** HTTP routes for /api/users - generated from the API contracts. */
@RestController
public class UsersController {
  private final UsersService usersService;

  public UsersController(UsersService usersService) {
    this.usersService = usersService;
  }

  @GetMapping("/api/v1/users/me/permissions")
  public ResponseEntity<ApiResponse<List<UsersRecord>>> getMePermissions(@RequestParam Map<String, String> query) {
    return Paging.respond(usersService.getMePermissions(query), query);
  }
}
