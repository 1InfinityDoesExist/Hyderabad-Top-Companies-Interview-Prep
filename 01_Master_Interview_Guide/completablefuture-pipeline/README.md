# completablefuture-pipeline

`GET /api/dashboard/{userId}` fans out to three simulated downstream services in parallel,
combines their results, and gracefully degrades if one of them fails — the standard shape of a
backend-for-frontend aggregation endpoint.

## Layers

- `controller.DashboardController` — thin, `@Validated` so `@PositiveOrZero` on the `userId`
  path variable rejects negative IDs before the service is even called.
- `service.DashboardService` — all the `CompletableFuture` orchestration:
  - Fires `callProfileService`, `callOrdersService`, and `callRecommendationsService` via
    `CompletableFuture.supplyAsync(supplier, executor)` on a dedicated fixed thread pool
    (`AsyncPipelineConfig.dashboardExecutor`, 4 threads), each simulating latency with
    `Thread.sleep` (120ms / 180ms / 260ms respectively) to stand in for real network calls to a
    profile service, an orders service, and a recommendations service. Because all three start
    before any of them is awaited, total wall-clock time for the endpoint is roughly the
    **slowest** call (~260ms), not the sum of all three (~560ms) — that parallelism is the whole
    point of firing them with `supplyAsync` instead of calling them sequentially.
  - Combines the three futures with two chained `thenCombine` calls: first `profileFuture
    .thenCombine(ordersFuture, ...)` into a private `ProfileAndOrders` holder record, then that
    result `.thenCombine(recommendationsFuture, ...)` into the final `DashboardResponse`. `join()`
    is only called once, on the fully combined future, after all upstream work has already been
    scheduled in parallel.
  - **Failure path**: `callRecommendationsService` deliberately throws a
    `RecommendationsServiceException` when `userId == 0` (a fixed, documented convention for
    triggering the failure branch on demand). The recommendations future has `.exceptionally(ex
    -> fallbackRecommendations(userId))` attached, which supplies an empty
    `RecommendationsResponse` with `available = false` instead of letting the exception propagate.
    The endpoint still returns **200 OK** with `degraded = true` and an empty
    `recommendations` list — the profile and orders data are unaffected because they run on
    independent futures.
- `dto` — `ProfileResponse`, `OrdersResponse`, `RecommendationsResponse` (per-service shapes,
  the last one carries the `available` flag used to compute `degraded`), `DashboardResponse`
  (the combined payload returned to the client), `ErrorResponse` (error body shape).
- `exception.AsyncPipelineExceptionHandler` — `@RestControllerAdvice` mapping
  `ConstraintViolationException` (invalid path variable) to `400`, and any other unexpected
  exception to a generic `500` that never leaks internal details.

## Edge cases covered

- Independent-futures parallelism: a failure in the recommendations call does not affect or
  delay the profile/orders results.
- Graceful degradation instead of a failed request: the client always gets a `200` with a
  `degraded` flag it can act on, rather than a `500` for a non-critical downstream outage.
- Negative `userId` rejected with `400` before any downstream call is even scheduled.

## Run

```bash
mvn spring-boot:run
./curl.sh
```

`curl.sh` hits both `userId=42` (happy path, `degraded: false`, two recommendation items) and
`userId=0` (failure path, `degraded: true`, empty recommendations, profile/orders still
populated).
