package com.codivora.education.executorasync;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class DashboardLoader {

  private static final long PROFILE_MILLIS = 300;
  private static final long ORDERS_MILLIS = 500;
  private static final long PICKS_MILLIS = 400;

  private final Executor executor;
  private final boolean recommendationsHealthy;

  public DashboardLoader(Executor executor, boolean recommendationsHealthy) {
    this.executor = executor;
    this.recommendationsHealthy = recommendationsHealthy;
  }

  public DashboardView loadDashboard(long userId) {
    CompletableFuture<Profile> profile =
        CompletableFuture.supplyAsync(() -> fetchProfile(userId), executor);
    CompletableFuture<List<String>> orders =
        CompletableFuture.supplyAsync(() -> recentOrders(userId), executor);
    CompletableFuture<List<String>> picks =
        CompletableFuture.supplyAsync(() -> recommendations(userId), executor)
            .exceptionally(
                error -> {
                  System.out.printf(
                      "    recommendation service failed (%s) -> empty fallback%n",
                      error.getCause().getMessage());
                  return List.of();
                });
    return profile
        .thenCombine(orders, DashboardView::new)
        .thenCombine(picks, DashboardView::withRecommendations)
        .join();
  }

  public DashboardView loadDashboardSequentially(long userId) {
    Profile profile = fetchProfile(userId);
    List<String> orders = recentOrders(userId);
    List<String> picks;
    try {
      picks = recommendations(userId);
    } catch (RuntimeException failure) {
      picks = List.of();
    }
    return new DashboardView(profile, orders).withRecommendations(picks);
  }

  public long slowestServiceMillis() {
    return Math.max(PROFILE_MILLIS, Math.max(ORDERS_MILLIS, PICKS_MILLIS));
  }

  public long totalServiceMillis() {
    return PROFILE_MILLIS + ORDERS_MILLIS + PICKS_MILLIS;
  }

  private Profile fetchProfile(long userId) {
    return SlowService.after(PROFILE_MILLIS, new Profile(userId, "Ananya Rao", "Hyderabad"));
  }

  private List<String> recentOrders(long userId) {
    return SlowService.after(ORDERS_MILLIS, List.of("ORD-9001", "ORD-9002", "ORD-9003"));
  }

  private List<String> recommendations(long userId) {
    if (recommendationsHealthy) {
      return SlowService.after(PICKS_MILLIS, List.of("Mechanical Keyboard", "Standing Desk"));
    }
    return SlowService.failAfter(PICKS_MILLIS, "recommendation-service 503");
  }
}
