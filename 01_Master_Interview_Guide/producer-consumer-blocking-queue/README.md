# producer-consumer-blocking-queue

The classic producer/consumer coordination problem solved with a bounded
`ArrayBlockingQueue<Integer>` instead of hand-rolled `wait()`/`notify()`.

## Key class

- `ProducerConsumerDemo` — `main()` wires one producer `Thread` and one consumer `Thread`
  around a shared `ArrayBlockingQueue<Integer>` of capacity 5:
  - `producer(queue)` puts the integers `1..20` one at a time via `queue.put(i)`. `put()` blocks
    the producer thread whenever the queue already holds 5 items, so the producer can never run
    more than 5 items ahead of the consumer — this is what makes the queue "bounded" rather than
    an unbounded buffer.
  - `consumer(queue)` calls `queue.take()` in a loop, which blocks whenever the queue is empty
    instead of busy-spinning, and prints every value it consumes.
  - **Clean shutdown**: after the 20th item, the producer enqueues a sentinel `POISON_PILL`
    (`Integer.MIN_VALUE`). The consumer's loop condition checks for that sentinel and exits its
    loop without printing it, so the consumer thread terminates on its own instead of needing to
    be interrupted. `main()` then calls `join()` on both threads so the program only prints its
    final summary line once both have actually finished.

## Edge cases covered

- Producer running faster than the consumer: `put()` naturally throttles it via blocking, no
  manual capacity checks needed.
- Consumer running faster than the producer (queue momentarily empty): `take()` blocks instead
  of spinning or returning `null`.
- Deterministic, hang-free termination via a sentinel value plus `join()`, rather than a fixed
  sleep or an infinite consumer loop.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.producerconsumer.ProducerConsumerDemo
```

Output interleaving between `produced` and `consumed` lines will vary run to run (that is
expected — it is exactly what a blocking-queue-mediated handoff between independent threads
looks like), but the program always terminates and always processes all 20 items exactly once.
