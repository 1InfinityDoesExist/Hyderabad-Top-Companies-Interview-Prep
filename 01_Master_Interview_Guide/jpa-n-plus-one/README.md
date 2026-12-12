# jpa-n-plus-one

Side by side: the exact same data, served two ways, one triggering the N+1 select problem and
one avoiding it with a single fetch-joined query.

## Domain

- `domain.Order` — `id`, `customerName`, `@OneToMany(mappedBy = "order", fetch =
  FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true) List<OrderItem> items`.
  `addItem(OrderItem)` keeps both sides of the bidirectional association in sync (mirrors how a
  real domain model should manage a `@OneToMany`/`@ManyToOne` pair).
- `domain.OrderItem` — `@ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id") Order
  order`, plus `productName` and `quantity`.
- `config.OrderSeedDataLoader` — a `CommandLineRunner` that seeds 5 orders with 3 items each on
  startup (skipped if data already exists), via `OrderRepository`.

## The two endpoints

- `repository.OrderRepository.findAll()` (inherited from `JpaRepository`) fetches only `Order`
  rows; `items` stays an uninitialized lazy proxy until something calls `.getItems()`.
- `repository.OrderRepository.findAllWithItems()` — `@Query("SELECT DISTINCT o FROM Order o
  LEFT JOIN FETCH o.items")` fetches every order **and** its items in one round trip. `DISTINCT`
  is required here: without it, the one-to-many join multiplies each `Order` row once per item,
  and Hibernate would otherwise need to de-duplicate the resulting Java objects itself.
- `service.OrderQueryService.getOrdersNaive()` calls `findAll()`, then maps each `Order` to an
  `OrderSummary` — and that mapping step calls `order.getItems()`, which is exactly where the
  N+1 problem fires: for 5 orders, that's 1 query for the orders plus 1 more query **per order**
  to lazily load its items = 6 queries total (in general, N+1 for N orders).
- `service.OrderQueryService.getOrdersOptimized()` calls `findAllWithItems()` instead — the
  items are already populated by the JOIN FETCH, so the identical mapping code triggers **zero**
  extra queries; total = 1 query.
- Both service methods are `@Transactional(readOnly = true)` and `spring.jpa.open-in-view` is
  explicitly set to `false` in `application.properties` — lazy loading only happens inside the
  service's own transaction boundary, not silently during view/JSON serialization via the
  Open-Session-in-View anti-pattern. This makes the query count fully attributable to the code
  in `OrderQueryService`, not a Spring Boot default users often don't know is active.

## How to observe the difference

`spring.jpa.show-sql=true` and `logging.level.org.hibernate.SQL=DEBUG` are both set, so every
SQL statement Hibernate issues is printed to the console.

```bash
mvn spring-boot:run
```

In another terminal, hit each endpoint and count the `select` statements printed in the first
terminal between the request and the response:

```bash
curl -s http://localhost:8703/api/orders/naive       # expect 1 (orders) + 5 (one per order) = 6 selects
curl -s http://localhost:8703/api/orders/optimized    # expect exactly 1 select
```

`curl.sh` hits both endpoints; the response *bodies* are intentionally identical for both
routes — the difference is only visible in the SQL logged to the running application's console,
which is the whole point of this module.

## Edge cases covered

- `DISTINCT` in the fetch-join query prevents duplicate `Order` entries in the result list.
- `open-in-view=false` plus explicit `@Transactional` means lazy loading failures would surface
  immediately during development rather than being masked until production traffic hits an
  endpoint that doesn't happen to keep the session open.
