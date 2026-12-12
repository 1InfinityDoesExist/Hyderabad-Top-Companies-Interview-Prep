# backtracking

Companion code for the "Backtracking" pattern chapter (book sections 8.1–8.2). Both
problems build up a partial solution recursively, then undo ("un-choose") the last
decision before trying the next option — the choose/explore/un-choose skeleton that
defines backtracking.

## Problems

### `Permutations` (book 8.1)
Generate every permutation of an array of distinct integers. A `used[]` boolean array tracks
which indices are already part of the current permutation being built. At each recursive
step, try every unused number, add it, recurse, then remove it and mark it unused again
before trying the next candidate — exploring the full decision tree without ever mutating
state that a sibling branch would see.

- Time: O(n * n!) — n! permutations, each built in O(n).
- Space: O(n) recursion depth plus the `used` array (excluding output).

### `Subsets` (book 8.2)
Generate every possible subset (the power set) of an array. Unlike permutations, every
recursive call itself is a valid subset — so `result.add(new ArrayList<>(current))` runs
unconditionally on entry, not just at a "complete" base case. The `start` parameter ensures
each element is only ever considered for inclusion *after* its own index, which is what
prevents duplicate subsets like `[1,2]` and `[2,1]` from both appearing.

- Time: O(n * 2^n) — 2^n subsets, each copied in O(n).
- Space: O(n) recursion depth (excluding output).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.backtracking.BacktrackingDemo
```

`BacktrackingDemo` runs both algorithms on the array `[1, 2, 3]` and prints the full list of
permutations (6 of them) and subsets (8 of them, including the empty set).
