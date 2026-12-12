package com.codivora.education.executorasync;

import java.util.List;

public record DashboardView(Profile profile, List<String> recentOrders, List<String> picks) {

  public DashboardView(Profile profile, List<String> recentOrders) {
    this(profile, recentOrders, List.of());
  }

  public DashboardView withRecommendations(List<String> recommendations) {
    return new DashboardView(profile, recentOrders, recommendations);
  }
}
