package com.codivora.education.asyncpipeline.service;

import com.codivora.education.asyncpipeline.dto.DashboardResponse;
import com.codivora.education.asyncpipeline.dto.OrdersResponse;
import com.codivora.education.asyncpipeline.dto.ProfileResponse;
import com.codivora.education.asyncpipeline.dto.RecommendationsResponse;
import com.codivora.education.asyncpipeline.exception.RecommendationsServiceException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  private static final long PROFILE_LATENCY_MILLIS = 120;
  private static final long ORDERS_LATENCY_MILLIS = 180;
  private static final long RECOMMENDATIONS_LATENCY_MILLIS = 260;

  private final Executor executor;

  public DashboardService(Executor dashboardExecutor) {
    this.executor = dashboardExecutor;
  }

  public DashboardResponse buildDashboard(long userId) {
    CompletableFuture<ProfileResponse> profileFuture =
        CompletableFuture.supplyAsync(() -> callProfileService(userId), executor);
    CompletableFuture<OrdersResponse> ordersFuture =
        CompletableFuture.supplyAsync(() -> callOrdersService(userId), executor);
    CompletableFuture<RecommendationsResponse> recommendationsFuture =
        CompletableFuture.supplyAsync(() -> callRecommendationsService(userId), executor)
            .exceptionally(ex -> fallbackRecommendations(userId));

    CompletableFuture<ProfileAndOrders> profileAndOrders =
        profileFuture.thenCombine(ordersFuture, ProfileAndOrders::new);

    CompletableFuture<DashboardResponse> combined =
        profileAndOrders.thenCombine(
            recommendationsFuture,
            (po, recommendations) ->
                new DashboardResponse(
                    userId,
                    po.profile().name(),
                    po.orders().orderCount(),
                    recommendations.items(),
                    !recommendations.available()));

    return combined.join();
  }

  private ProfileResponse callProfileService(long userId) {
    sleepQuietly(PROFILE_LATENCY_MILLIS);
    return new ProfileResponse(userId, "user-" + userId);
  }

  private OrdersResponse callOrdersService(long userId) {
    sleepQuietly(ORDERS_LATENCY_MILLIS);
    int orderCount = (int) (userId % 5) + 3;
    return new OrdersResponse(userId, orderCount);
  }

  private RecommendationsResponse callRecommendationsService(long userId) {
    sleepQuietly(RECOMMENDATIONS_LATENCY_MILLIS);
    if (userId == 0) {
      throw new RecommendationsServiceException("recommendations service unavailable for userId=0");
    }
    return new RecommendationsResponse(
        userId, List.of("item-" + userId + "-a", "item-" + userId + "-b"), true);
  }

  private RecommendationsResponse fallbackRecommendations(long userId) {
    return new RecommendationsResponse(userId, List.of(), false);
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private record ProfileAndOrders(ProfileResponse profile, OrdersResponse orders) {}
}
