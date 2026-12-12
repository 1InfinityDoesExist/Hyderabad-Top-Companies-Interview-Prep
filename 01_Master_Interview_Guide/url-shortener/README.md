# url-shortener

`POST /api/shorten` + `GET /api/{code}`, backed by an auto-increment JPA id turned into a
Base62 short code, with a cache-aside layer in front of the database read path.

## Layers

- `domain.ShortUrl` — `@Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id`, plus
  `longUrl`. The database-assigned numeric id is never exposed directly to clients; it is only
  ever seen encoded as a short code.
- `repository.ShortUrlRepository` — a plain `JpaRepository<ShortUrl, Long>`; no custom queries
  needed.
- `service.Base62Codec` — package-private static utility, not a Spring bean. `encode(long)`
  repeatedly divides by 62 and maps each remainder to a character in the alphabet
  `0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ` (digits, then lowercase, then
  uppercase, 62 symbols total), building the code least-significant-digit-first and reversing at
  the end. `decode(String)` runs the inverse: `result = result * 62 + digitValue` for each
  character, left to right. Both methods stay intentionally imperative (mutating an accumulator
  across loop iterations, classic base-conversion digit extraction) rather than being forced into
  a stream — this is the kind of index-arithmetic kernel the coding standard carves out as
  clearer as a loop.
- `service.UrlShortenerService`:
  - `shorten(longUrl)` saves a new `ShortUrl` row (the numeric id comes from the database
    identity column), Base62-encodes that id into the short code, **writes through to the
    cache**, and returns a `ShortenResponse` with the code, the full short URL, and the original
    long URL.
  - `resolve(code)` implements **cache-aside**: check the in-memory
    `ConcurrentHashMap<String, String> codeToLongUrlCache` first; on a hit, return immediately
    with no database access at all. On a miss, Base62-decode the code back to a numeric id
    (an invalid/garbage code that doesn't decode cleanly is treated as "not found" rather than
    throwing), look it up via the repository, and if found, populate the cache before returning
    it — so the *next* request for the same code is served from memory.
- `controller.UrlShortenerController`:
  - `POST /api/shorten` validates the request body (`@NotBlank` and Hibernate Validator's
    `@URL` on `longUrl`) and returns `201 Created` with the generated code.
  - `GET /api/{code}` resolves the code; on success it returns **`302 Found`** with a
    `Location` header pointing at the original long URL (a real HTTP redirect, not just the URL
    in a JSON body); on failure it returns **`404 Not Found`** with an empty body.
- `exception.UrlShortenerExceptionHandler` — `@RestControllerAdvice` turning
  `MethodArgumentNotValidException` into a `400` with a `fieldErrors` map, and anything else
  unexpected into a generic `500`.

## Edge cases covered

- A code that is syntactically valid Base62 but does not correspond to any stored id: decodes
  fine but the repository lookup misses, so it still returns `404` rather than throwing.
- A code containing characters outside the Base62 alphabet: `decode` throws
  `IllegalArgumentException`, caught inside the service and converted into the same `404` path
  (an unresolvable code is unresolvable, regardless of *why* decoding failed).
- Cache and database are always consistent because the cache is only ever populated with values
  that came from a successful `shorten` or a successful database lookup — never with a guess.

## Run

```bash
mvn spring-boot:run
./curl.sh
```

`curl.sh` shortens a URL, then uses `curl -v` on the returned code to show the `302` status and
`Location` header, and `curl -i` on a code that cannot exist yet to show the `404`.
