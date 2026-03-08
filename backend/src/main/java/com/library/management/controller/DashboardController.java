package com.library.management.controller;

import com.library.management.ApiResponse;
import com.library.management.model.AppModels;
import com.library.management.service.AdminService;
import com.library.management.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public ResponseEntity<ApiResponse<AppModels.DashboardSummary>> getSummary() {
    return ResponseEntity.ok(ApiResponse.success("\u9996\u9875\u6982\u89c8\u52a0\u8f7d\u6210\u529f\u3002", dashboardService.getSummary()));
  }

  @GetMapping("/recent-borrows")
  public ResponseEntity<ApiResponse<List<AppModels.DashboardRecentBorrow>>> getRecentBorrows() {
    return ResponseEntity.ok(ApiResponse.success("\u6700\u8fd1\u501f\u9605\u8bb0\u5f55\u52a0\u8f7d\u6210\u529f\u3002", dashboardService.getRecentBorrows()));
  }
}

@RestController
@RequestMapping("/api/admin")
class AdminController {

  private final AdminService adminService;

  AdminController(AdminService adminService) {
    this.adminService = adminService;
  }

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<AppModels.LoginResponse>> login(@Valid @RequestBody AppModels.LoginRequest request) {
    AppModels.LoginResponse response = adminService.login(request);
    return ResponseEntity.ok(ApiResponse.success("\u767b\u5f55\u6210\u529f\u3002", response));
  }
}
