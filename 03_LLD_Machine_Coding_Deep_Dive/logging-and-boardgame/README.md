# logging-and-boardgame

Companion code for Chapter 11, which pairs two "small" machine-coding problems that are really
tests of extensibility. Both are asked because the follow-up question is always the same shape:
*now add another one without changing the class you already wrote.*

## Part 1 — the logging framework

### `LogLevel`
`INFO`, `WARN`, `ERROR`, in increasing severity. The declaration **order is load-bearing**: the
filter is `level.ordinal() >= minimumLevel.ordinal()`, so severity comparison is free. Reordering
the constants silently changes filtering behaviour — a genuine argument for giving an enum an
explicit `int severity` field in production code, and a good thing to volunteer in an interview.

### `LogAppender` / `ConsoleAppender`
An appender is a *destination*: console, file, Kafka, an HTTP collector. One method, so a new
destination is a new class and nothing else changes.

`ConsoleAppender` holds its own `minimumLevel` and drops anything below it. Putting the threshold
on the **appender** rather than the logger is the design decision worth defending: it is what
lets one application send everything to a debug file while sending only errors to PagerDuty. A
threshold on the logger could not express that.

### `Logger`
The subject in an Observer relationship: it holds `List<LogAppender>` and hands every message to
each one. It has no idea what an appender does with it, and no knowledge of filtering — the
appenders decide. Adding a `FileAppender` means adding it to the list.

The chapter frames this as **Observer plus Chain of Responsibility**: Observer because one event
fans out to many registered listeners; Chain of Responsibility in spirit because each appender
independently decides whether the record is its business.

## Part 2 — snake and ladder

### `Board`
Holds the size and a **single** `Map<Integer, Integer> jumps`. Not a snakes map and a ladders map
— one map. A snake and a ladder are the same operation ("landing on X teleports you to Y"); the
only difference is whether Y is smaller or larger, and nothing in the movement logic needs to
know which. Collapsing them removes an entire branch from the game loop, and adding a new jump
type later is a map entry.

`resolvePosition` returns `-1` as the sentinel for "this move overshoots the final square". The
rule is that you must land *exactly* on the last square, so a roll that takes you past it
forfeits the turn.

### `Dice` / `ScriptedDice`
`Dice` is an interface with one method, and that single abstraction is what makes the game
testable. `new Random()` inline inside `Game` would make every run different and every test a
coin flip. `ScriptedDice` replays a fixed sequence, so the demo prints byte-identical output on
every run and every jump, snake and overshoot in the script is guaranteed to be exercised. A
`RandomDice` for real play is a four-line class implementing the same interface.

This is dependency injection used as a testing seam, which is exactly the point the chapter is
making.

### `Game`
Owns the player positions and the turn logic. `playTurn` rolls, adds, resolves, and returns
`Optional<String>` — the winner if that move ended the game, empty otherwise. Note that an
overshoot returns early **before** `positions.put`, so a forfeited turn leaves the player exactly
where they were. `LinkedHashMap` for positions keeps turn order stable and deterministic.

## Patterns used

- **Observer** — `Logger` fans one event out to many appenders.
- **Chain of Responsibility (in spirit)** — each appender filters independently.
- **Strategy / dependency injection** — `Dice` injected into `Game`; `ScriptedDice` for
  determinism, `RandomDice` for play.
- **Unified representation** — snakes and ladders as one jump map.
- **Sentinel return value** — `-1` from `resolvePosition` for an illegal move.

## Edge cases demonstrated

**Logging**
1. **Suppression** — a `WARN`-minimum appender receives an `INFO` call and prints nothing; the
   demo brackets each call with a marker line so the *absence* of output is visible.
2. **Pass-through** — the same appender prints the `WARN` and the `ERROR`.
3. **Fan-out with different thresholds** — a logger holding an `INFO`-min and an `ERROR`-min
   appender prints an `INFO` message once and an `ERROR` message twice, from a single `log` call.

**Snake and ladder**
4. **Ladder** — Asha's first roll of 5 lands on square 5 and climbs to 14.
5. **Snake** — landing on 17 slides back to 6, and later 28 slides back to 12 (which costs Asha
   the game from a winning position).
6. **Overshoot rejected** — Bilal on 27 rolls 5 for a candidate of 32 on a 30-square board; the
   turn is forfeited and he stays on 27. Logged at `WARN` so it stands out from ordinary moves.
7. **Exact landing wins** — Bilal's next roll of 3 lands on exactly 30 and ends the game.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.loggingboardgame.LoggingAndBoardGameDemo
```

`LoggingAndBoardGameDemo` runs the logging scenarios first, then plays a full scripted game whose
turn-by-turn trace is itself emitted through the `Logger` built in part one — ordinary moves at
`INFO`, the rejected overshoot at `WARN`. The dice script is
`5, 3, 3, 6, 3, 5, 1, 3`, so the output is identical on every run.
