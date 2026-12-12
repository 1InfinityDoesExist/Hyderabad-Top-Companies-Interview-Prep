# streams-laziness-optional

Two related "the stream/Optional API isn't what beginners think it is" demonstrations in one
runnable class.

## Key class

- `StreamsLazinessOptionalDemo`

### `demonstrateLaziness()`

Runs `NAMES.stream().filter(...).map(...).findFirst()` over `["Bo", "Ed", "Aisha", "Chetan",
"Divya"]`, with a print statement inside both the `filter` and `map` lambdas. If streams worked
the naive "filter the whole list, then map the whole list" way, the output would show every name
filtered first, then every surviving name mapped. Instead the printed trace interleaves:

```
filtering Bo
filtering Ed
filtering Aisha
mapping Aisha
result -> AISHA
```

`"Bo"` and `"Ed"` are filtered out (`length() <= 3`) and never reach `map` at all. `"Aisha"`
passes the filter and is immediately mapped in the same pass. Critically, `"Chetan"` and
`"Divya"` are **never even filtered** — `findFirst()` is a short-circuiting terminal operation,
so the whole pipeline pulls elements from the source one at a time and stops as soon as it has
one result, rather than eagerly running every stage over every element. This is the direct,
observable proof of stream laziness and single-pass, element-by-element execution.

### `demonstrateOptionalUsage()`

- `findNameStartingWith(char)` returns `Optional<String>` instead of a nullable `String` —
  callers are forced to handle the empty case explicitly.
- The safe path chains `.map(String::toUpperCase)`, `.filter(...)`, and `.orElseGet(() ->
  "DEFAULT")` — every step is null-safe and the fallback is computed lazily (only if needed).
- `.orElseThrow(() -> new NoSuchElementException(...))` is shown raising a specific, meaningful
  exception when the value is genuinely absent (`'Z'` matches nothing), caught here only so the
  demo can keep running and print confirmation.
- **`unsafeGetExample()`** is a separate, clearly named method that calls the no-argument
  `.get()` directly on an `Optional` that is empty (`'Z'` again) with no `isPresent()` check and
  no fallback. It throws `NoSuchElementException` with no useful context about *why* the value
  was missing — exactly the anti-pattern `.get()` encourages, isolated in its own method so the
  contrast with the safe path above is visible from the method list alone.

## Edge cases covered

- Short-circuiting terminal operations (`findFirst`) prevent unnecessary work on the rest of the
  source, even when earlier stages have side effects (the print statements).
- `Optional.orElseGet` vs `orElseThrow` vs unsafe `.get()` — three different ways to handle
  absence, with different guarantees.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.streamslaziness.StreamsLazinessOptionalDemo
```
