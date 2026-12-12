# url-shortener

The canonical HLD warm-up problem, built end to end: a monotonic database id turned into a
**Base62** short code, a **302 redirect** on resolve, and a **cache-aside** layer whose hit /
miss counters are exposed over HTTP so the caching effect is measurable rather than asserted.

Runs on port **8710**.

## Layers

### `domain.ShortUrl`
`@Entity` with a sequence-backed `Long id` starting at **100,000,000**
(`@SequenceGenerator(initialValue = 100_000_000, allocationSize = 1)`), plus `longUrl` and
`createdAt`. The high starting value matters for the demo: id `1` would Base62-encode to the
useless code `"1"`, whereas id `100000000` encodes to `6LAze` — a realistic 5-character code,
and it makes the point that short-code length is driven by the id range, not by the URL.

### `service.Base62Codec`
`encode(long)` repeatedly divides by 62, mapping each remainder to a character of
`0-9a-zA-Z`, building least-significant digit first and reversing at the end. `decode(String)`
runs the inverse accumulation `decoded = decoded * 62 + digit`. Both stay imperative — this is
digit-extraction index arithmetic, the case the coding standard explicitly exempts from the
prefer-streams rule. Negative ids and blank codes are rejected up front; an out-of-alphabet
character throws `IllegalArgumentException`.

### `service.UrlShortenerService`
- `shorten(longUrl)` persists the row and encodes the database-assigned id. It deliberately
  does **not** write to the cache. That keeps this a true *cache-aside* (lazy) cache rather
  than a write-through one, which is what makes the first `GET` a visible miss.
- `resolve(code)` is the cache-aside read path: check `ConcurrentHashMap` → hit, return;
  otherwise count a miss, Base62-decode (an undecodable code short-circuits to
  `Optional.empty()` without touching the database), load from the repository, and populate
  the cache before returning.
- Three `AtomicLong`s track `cacheHits`, `cacheMisses` and `databaseLookups`. The third is the
  one that actually proves the cache is working — hits are only meaningful next to the number
  of database round-trips they avoided.
- `stats()` returns those counters plus the live cache size and a formatted hit ratio.

### `controller.UrlShortenerController`
- `POST /api/shorten` → `201 Created`, `Location` header pointing at the new short URL.
- `GET /api/{code}` → `302 Found` with a `Location` header (a real redirect, not JSON), or
  `404 Not Found`.
- `GET /api/stats` → the cache counters. Spring resolves the literal `/api/stats` ahead of the
  `/api/{code}` template, so `stats` is never mistaken for a short code.

### `exception.UrlShortenerExceptionHandler`
`@RestControllerAdvice` mapping `MethodArgumentNotValidException` → `400` with a
`fieldErrors` map, `HttpMessageNotReadableException` → `400 MALFORMED_BODY`, and anything
else → `500` with a non-leaking generic message.

## Observed `curl.sh` run

```
1) {"code":"6LAze","shortUrl":"http://localhost:8710/api/6LAze","id":100000000}
2) first resolve   -> HTTP/1.1 302 + Location: https://www.codivora.com/...
3) second resolve  -> HTTP/1.1 302 (served from cache)
5) stats           -> {"cacheHits":4,"cacheMisses":1,"databaseLookups":1,"hitRatio":"80.0%"}
6) GET /api/zzzzzz         -> HTTP/1.1 404
7) GET /api/no_such_code   -> HTTP/1.1 404
8) POST {"longUrl":"not-a-url"} -> {"code":"VALIDATION_FAILED",...,"longUrl":"must be a valid URL"}
9) stats           -> {"cacheHits":4,"cacheMisses":3,"databaseLookups":2,"hitRatio":"57.1%"}
```

Read step 9 carefully: five resolves of a real code cost **one** database lookup. The two 404
probes added two misses but only **one** extra database lookup — `zzzzzz` is valid Base62 so it
reached the repository, while `no_such_code` contains `_`, failed to decode, and was rejected
before any query. That asymmetry is the cheap input-validation win the HLD chapter calls out.

## Edge cases covered

- **Syntactically valid, semantically unknown code** (`zzzzzz`): decodes to a huge id, misses
  in the database, returns `404` — not a 500.
- **Out-of-alphabet code** (`no_such_code`): `decode` throws, the service converts it to
  `Optional.empty()`, still a `404`, and importantly *no database round-trip*.
- **Cache never caches a negative result.** A 404 leaves `cachedEntries` unchanged, so an
  attacker enumerating codes cannot inflate the cache.
- **Validation** rejects blank, non-URL and over-2048-character inputs before persistence.
- `spring.jpa.open-in-view=false` so no lazy loading happens outside the transaction.

## Run

```bash
mvn -o spring-boot:run
./curl.sh
```

`spring.jpa.show-sql=true` is on, so the application console shows exactly one `select` for
the first resolve and none for the four cached ones.
