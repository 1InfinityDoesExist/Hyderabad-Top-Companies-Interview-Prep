# producer-consumer

Companion code for the "Producer–Consumer" chapter. The interesting variant — the one reported at
Intuit — is the **hard** one: build a bounded buffer with nothing but `synchronized`, `wait()` and
`notifyAll()`. No `BlockingQueue`, no `Executor`, no `Lock`/`Condition`. The module implements that
first, then the three-line modern equivalent for contrast, and proves both move every item.

## Key classes

### `BoundedBuffer<T>` — the hard variant
The book's class, verbatim in behaviour:

```java
public synchronized void put(T item) throws InterruptedException {
  while (items.size() == capacity) wait();
  items.add(item);
  notifyAll();
}

public synchronized T take() throws InterruptedException {
  while (items.isEmpty()) wait();
  T item = items.poll();
  notifyAll();
  return item;
}
```

Four details carry the entire correctness argument:

1. **`while`, never `if`.** `wait()` may return without any matching `notify` (a spurious wakeup),
   and even a legitimate wakeup does not mean the condition still holds — `notifyAll()` wakes
   *every* waiter, and another producer may have taken the free slot before this one reacquired
   the monitor. With `if`, that producer would fall through and add to a full buffer.
2. **`notifyAll()`, not `notify()`.** Producers and consumers wait on the *same* monitor. A single
   `notify()` might wake a producer when only consumers can make progress, and the system stalls
   with work still queued.
3. **Everything under `synchronized`.** `wait()` releases the monitor and reacquires it on wake, so
   the state check and the state mutation are always inside the same critical section.
4. **`InterruptedException` is propagated**, not swallowed — cancellation still works.

The buffer also records `maxObservedSize`, `producerWaits` and `consumerWaits` so the demo can
show backpressure actually happening rather than claiming it.

### `WaitNotifyPipeline`
Runs `BoundedBuffer` with **raw `Thread` objects only** — no executor anywhere. Clean shutdown is
by **poison pill**: after every producer thread has been `join`ed, the main thread puts exactly one
`WorkItem.poison()` per consumer. Each consumer returns on seeing one, so no consumer is left
blocked in `take()` and no `interrupt()` or `stop()` is needed.

### `BlockingQueuePipeline`
The same workload on `ArrayBlockingQueue<WorkItem>` driven by an `ExecutorService`. Internally
`ArrayBlockingQueue` is a `ReentrantLock` plus two `Condition`s (`notEmpty`, `notFull`) — the exact
same design, written once, correctly, in the JDK.

### Correctness check
Producer *p* emits ids `p * itemsPerProducer + i`, so the ids across all producers are exactly
`0 .. total-1`. Consumers sum what they receive. If the sum equals `total * (total - 1) / 2` and
the counts match, then **nothing was lost and nothing was delivered twice** — a stronger claim
than "the counts look right".

## Observed output

```
--- synchronized/wait/notifyAll ---
  produced=1000 consumed=1000 elapsed=14 ms
  checksum=499500 expected=499500 -> nothing lost or duplicated: true
  buffer high-water mark=5 of capacity 5
  producer waits=526, consumer waits=464, items left in buffer=0

--- ArrayBlockingQueue ---
  produced=1000 consumed=1000 elapsed=17 ms
  checksum=499500 expected=499500 -> nothing lost or duplicated: true
  buffer high-water mark=5 of capacity 5
  items left in queue=0
```

4 producers x 250 items through a capacity-5 buffer to 3 consumers.

## Edge cases demonstrated

- **Backpressure is real, not theoretical.** 526 producer waits and 464 consumer waits on the
  reference run, with the buffer never exceeding its capacity of 5. A fast producer physically
  cannot outrun a slow consumer into an OOM.
- **Clean termination with multiple consumers.** One poison pill per consumer, injected only after
  all producers have finished. Injecting early would strand unprocessed items; injecting one pill
  for three consumers would leave two blocked forever.
- **No lost or duplicated items**, verified by checksum, not by eyeballing counts.
- **The buffer drains** — `items left in buffer=0` on both pipelines.
- **Wait counts vary per run.** The exact numbers (526/464) depend on scheduling. What is
  deterministic is `produced == consumed == 1000` and the matching checksum.

## Note on the spurious-wakeup guard

The `while` loop cannot be *demonstrated* firing on demand — spurious wakeups are rare and
unforceable, and the `notifyAll()` race that makes the guard necessary is timing-dependent. What
the demo shows is that the correct form works under heavy contention; the README is where the
reason lives. Changing `while` to `if` will very likely still pass this demo, which is exactly why
the rule is memorised rather than tested.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.producerconsumer.ProducerConsumerDemo
```

Both pipelines finish in well under a second and the JVM exits on its own.
