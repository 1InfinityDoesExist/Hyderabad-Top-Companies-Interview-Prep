# jpa-n-plus-one

Companion code for the "JPA fetching strategies" chapter. Six orders, three items each, and five
endpoints that load exactly the same data with wildly different SQL. Every response reports the
**real number of SELECTs executed**, counted by a Hibernate `StatementInspector`, so the claims are
measured rather than asserted.

## Entities

The book's model. `Order` has `@OneToMany(mappedBy = "order", fetch = FetchType.LAZY)` on `items`;
`OrderItem` has the owning `@ManyToOne(fetch = LAZY)`. `Order` maps to table `customer_order` —
`ORDER` is an SQL reserved word.

`spring.jpa.open-in-view=false` is deliberate: with OSIV on, the session stays open through view
rendering and lazy loads silently succeed in the controller, which hides the whole problem. Off is
the production setting, and it is what forces the fetch strategy to be a real decision.

## How the SELECTs are counted

`SqlStatementCounter` implements `StatementInspector` and registers itself through
`HibernatePropertiesCustomizer`. Counts are held in a `ThreadLocal`, so one request cannot pollute
another's number. Each service method resets the counter, runs the query, and reads it back into
the `selectsExecuted` field of the response.

## The five endpoints

| endpoint | SELECTs | what happens |
| --- | --- | --- |
| `GET /api/orders/naive` | **7** | `findAll()` then touching `order.getItems()` — 1 + N |
| `GET /api/orders/join-fetch` | **1** | `@Query` with `JOIN FETCH DISTINCT` |
| `GET /api/orders/entity-graph?page=&size=` | **2** | `@EntityGraph` + `Pageable` — data + count |
| `GET /api/orders/join-fetch-paged?page=&size=` | **2** | `JOIN FETCH` + `Pageable` + explicit `countQuery` |
| `GET /api/orders/paged-two-phase?page=&size=` | **3** | page the ids, then fetch those roots |

## Observed SQL

**naive** — 1 + N, exactly as advertised:

```sql
select o1_0.id,o1_0.customer_name from customer_order o1_0
select ... from order_item i1_0 where i1_0.order_id=?      -- x6, one per order
```

The first query is the "1". Each `order.getItems().size()` in `OrderSummary.from` dereferences a
lazy proxy and fires another SELECT — the "N". With 6 orders that is 7 queries; with 500 orders it
is 501, and the endpoint that was fast in dev falls over in production.

**join-fetch** — one query, collections already populated:

```sql
select distinct o1_0.id,o1_0.customer_name,i1_0.* from customer_order o1_0
  join order_item i1_0 on o1_0.id=i1_0.order_id
```

`DISTINCT` is needed because the join multiplies each order row by its item count; without it you
get 18 `Order` references for 6 orders. Note this is an inner `JOIN` — an order with **no** items
would disappear. Use `LEFT JOIN FETCH` when empty collections must survive.

**entity-graph** — data query plus count query, and the `LEFT JOIN` keeps empty collections:

```sql
select o1_0.id,o1_0.customer_name,i1_0.* from customer_order o1_0
  left join order_item i1_0 on o1_0.id=i1_0.order_id order by o1_0.id
select count(o1_0.id) from customer_order o1_0
```

**paged-two-phase** — the only variant where the database does the paging:

```sql
select count(o1_0.id) from customer_order o1_0
select o1_0.id from customer_order o1_0 order by o1_0.id offset ? rows fetch first ? rows only
select distinct o1_0.id,... from customer_order o1_0 join order_item i1_0 on ... where o1_0.id in (?,?)
```

## Counting SELECTs yourself

`spring.jpa.show-sql=true` and `logging.level.org.hibernate.SQL=DEBUG` are both set, so every
statement appears on the console prefixed with `Hibernate:`.

```bash
mvn -o spring-boot:run | tee run.log
# in another shell
curl -s localhost:8722/api/orders/naive       > /dev/null
curl -s localhost:8722/api/orders/join-fetch  > /dev/null
grep -c '^Hibernate:' run.log
```

Easier: watch the console while running `./curl.sh` — the burst of six identical
`select ... from order_item ... where order_id=?` lines after the naive call is the N+1, visible at
a glance. And cross-check against the `selectsExecuted` field in each JSON response.

## Pagination: the honest version

The common claim is "`JOIN FETCH` breaks pagination, `@EntityGraph` fixes it." **That is only half
true, and this module proves it.** Run `./curl.sh` and grep the console:

```
HHH90003004: firstResult/maxResults specified with collection fetch; applying in memory
```

That warning fires **three times** on a full `curl.sh` run — twice for the two `entity-graph` calls
and once for `join-fetch-paged`. Look at the SQL those endpoints emit: there is **no `LIMIT` and no
`OFFSET`**. Hibernate loaded every matching row and sliced the page in Java.

What is actually true:

- **`JOIN FETCH` + `Pageable` does not even compile cleanly by default.** Spring Data cannot derive
  a count query from a fetch join, so `findPageWithJoinFetch` needs an explicit
  `countQuery = "SELECT COUNT(o) FROM Order o"`. That is the "breaks pagination" people remember.
- **`@EntityGraph` + `Pageable` removes that friction** — Spring Data derives the count query,
  because the JPQL (`SELECT o FROM Order o`) has no fetch join in it; the graph is applied
  afterwards as a fetch hint. The API is clean and the returned page is correct.
- **Neither pushes the `LIMIT` into SQL for a to-many fetch.** You cannot: `LIMIT 2` on a joined
  result set would cut through the middle of an order's items and return a half-populated entity.
  Hibernate's only correct options are to load everything and page in memory (what it does, with a
  warning) or to refuse.

So `@EntityGraph` fixes the *ergonomics*, not the *memory profile*. On six orders nobody notices.
On a million-row table it is an OOM with a warning nobody read.

**The fix that actually works** is `paged-two-phase`: page the root ids with a plain query — no
collection in the select list, so the database applies a real
`offset ? rows fetch first ? rows only` — then fetch the full graph for exactly those ids with a
second `WHERE id IN (...)` query. Three queries, bounded memory, no warning, correct page. Setting
`hibernate.default_batch_fetch_size` achieves something similar by turning the N lazy loads into
`N / batchSize` `IN` queries.

## Edge cases demonstrated

- **1 + N is counted, not estimated** — `selectsExecuted: 7` for 6 orders.
- **`DISTINCT` is load-bearing** in the `JOIN FETCH` query; the inner join produces 18 rows.
- **Inner vs left join** — `join-fetch` uses an inner join and would silently drop item-less
  orders; `@EntityGraph` generates a `LEFT JOIN`.
- **Pagination is real** — `?page=1&size=2` returns orders 3 and 4, not 1 and 2, on all three paged
  endpoints, with `totalOrders: 6`.
- **In-memory paging is exposed**, not hidden, by pointing at `HHH90003004` and the missing `LIMIT`.
- **Page size is validated** — `size=0` returns 400 `BAD_REQUEST` from the `@RestControllerAdvice`,
  and size is capped at 50 so a caller cannot ask for the whole table.
- **`open-in-view=false`** — the lazy loads happen inside the `@Transactional(readOnly = true)`
  service method. Move the `OrderSummary` mapping into the controller and the naive endpoint throws
  `LazyInitializationException` instead, which is the other half of this lesson.

## Run

```bash
mvn -q -o compile
mvn -o spring-boot:run
./curl.sh
```

App runs on port 8722 with H2 in memory; `SeedData` inserts 6 orders x 3 items at startup
(configurable via `app.seed.orders` and `app.seed.items-per-order`).
