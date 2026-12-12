package com.codivora.education.asyncpipeline.controller;

import com.codivora.education.asyncpipeline.dto.DashboardResponse;
import com.codivora.education.asyncpipeline.service.DashboardService;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Validated
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/{userId}")
  public DashboardResponse getDashboard(@PathVariable @PositiveOrZero long userId) {
    return dashboardService.buildDashboard(userId);
  }
}
