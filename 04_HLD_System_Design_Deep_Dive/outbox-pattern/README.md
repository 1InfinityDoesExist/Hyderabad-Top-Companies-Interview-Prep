# outbox-pattern

Companion code for the "Transactional Outbox" chapter. It shows why a naive *dual write*
(save the row, then call the broker) can never be made atomic, and how writing the event into
the **same database transaction** as the business row — then relaying it asynchronously — fixes
it permanently.

## The problem this solves

A service that does this:

```
orderRepository.save(order);     // transaction commits here
broker.publish(orderPlaced);     // network call - can fail AFTER the commit
```

has two independent failure domains. If the broker call fails (or the JVM dies between the two
lines) the order exists and the event never will. There is no retry that helps: the transaction
is already gone. Distributed transactions (XA) would fix it, at a latency and operability cost
nobody wants.

## The fix

One local transaction writes both the `customer_order` row **and** an `outbox_event` row. Since
they are in the same database, they commit or roll back together — no partial state is possible.
A separate scheduled relay then reads `PENDING` outbox rows and publishes them, marking each
`SENT`. Delivery becomes *at-least-once* (a crash after publish but before the status update
republishes the event), which consumers handle by being idempotent.

## Key classes

| Class | Role |
| --- | --- |
| `OrderService.placeOrder` | `@Transactional`; saves `CustomerOrder` and `OutboxEvent` in ONE transaction — the correct path. |
| `OrderService.placeOrderWithBrokenDualWrite` | The anti-pattern. Delegates the row insert to `OrderWriter`, then throws as if the broker rejected the message. |
| `OrderWriter.persistOrderOnly` | `@Transactional(propagation = REQUIRES_NEW)` so the order row **commits independently**. This is what makes the broken demo genuinely broken rather than merely rolled back. |
| `OutboxRelay.relayPendingEvents` | `@Scheduled(fixedDelay)` poller. Reads a bounded batch (`Limit.of(batchSize)`) of `PENDING` rows ordered by id, publishes each, and calls `markSent()` inside the transaction so the status flip is atomic with the read. |
| `MessageBrokerGateway` | Stand-in for Kafka/RabbitMQ. Logs the publish and appends to `PublishedEventLog`. |
| `PublishedEventLog` | In-memory record of what the "broker" actually received, so the demo can prove delivery. |
| `OutboxEvent` | `aggregateType`, `aggregateId`, `eventType`, JSON `payload`, `status`, `createdAt`, `publishedAt`, `attemptCount`. |
| `OutboxExceptionHandler` | `@RestControllerAdvice` mapping `MessageBrokerUnavailableException` to 502 and bean-validation failures to 400 with per-field messages. |

Ordering is preserved per aggregate because the relay reads `ORDER BY id ASC` and the batch is
processed sequentially.

## Edge cases demonstrated

- **Broken dual write leaves permanent inconsistency** — order 2 exists in `/api/orders` forever,
  with no outbox row and no published event. Re-polling never fixes it.
- **Relay latency is visible** — right after the POST the outbox shows `pending=1, sent=0` and
  `/api/published` is empty; ~1s later the same event is `SENT` with `publishedAt` set and
  `attemptCount=1`.
- **Bounded batches** — `app.outbox.batch-size` caps how many events one poll drains, so a backlog
  cannot produce an unbounded transaction.
- **Validation** — blank `customerId`, non-positive `quantity`/`amount` return 400 with
  `fieldErrors`, not a 500.

## Run

```bash
mvn -q -o compile
mvn -o spring-boot:run
./curl.sh
```

App runs on port 8711 with an in-memory H2 database (`ddl-auto=create-drop`). `curl.sh` walks
all 11 steps: correct path, outbox before/after the relay fires, the broken dual write, and the
validation failure. Watch the app console for the `PUBLISH topic=orders ...` line and the
`outbox relay published 1 event(s)` line.
