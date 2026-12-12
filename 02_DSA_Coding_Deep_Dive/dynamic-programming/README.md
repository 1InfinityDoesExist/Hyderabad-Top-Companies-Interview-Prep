# dynamic-programming

Companion code for the "Dynamic Programming" pattern chapter (book sections 9.1–9.7). Seven
classic DP problems, each built on a small DP table where every cell is filled from
already-computed neighbors — the core DP idea of trading recomputation for a lookup.

## Problems

### `Knapsack` (book 9.1)
0/1 knapsack: given item weights/values and a capacity, find the maximum value achievable.
`dp[i][c]` is the best value using the first `i` items with capacity `c`. Each item is either
skipped (`dp[i - 1][c]`) or taken if it fits (`values[i - 1] + dp[i - 1][c - weights[i - 1]]`)
— the table takes the better of the two.

- Time: O(n * capacity). Space: O(n * capacity).

### `UnboundedKnapsack` (book 9.2)
The "modified knapsack" variant, where each item may be taken any number of times. Because
items are reusable there is no item dimension at all — a single 1-D `dp[capacity]` array
suffices, and the loop order is what encodes reuse: iterate capacity in the *outer* loop
and read `dp[c - weights[i]]` from the same (already-updated) array, so an item can feed
into itself. Flipping the loops back to item-outer with a descending capacity sweep is what
turns it back into 0/1.

- Time: O(capacity * n). Space: O(capacity).

### `CoinChange` (book 9.3)
Find the fewest coins needed to make a given amount (or `-1` if impossible). `dp[a]` is the
minimum coins for amount `a`, built up from `dp[a - coin] + 1` for every coin that fits. The
table is seeded with a sentinel (`amount + 1`, an impossible-to-reach value) so unreachable
amounts stay sentinel-valued and can be detected at the end.

- Time: O(amount * coins.length). Space: O(amount).

### `LongestCommonSubsequence` (book 9.4)
Find the length of the longest subsequence common to two strings. `dp[i][j]` matches
characters `text1[i-1]` and `text2[j-1]`: if they're equal, extend the diagonal
(`1 + dp[i-1][j-1]`); otherwise take the better of dropping a character from either string
(`max(dp[i-1][j], dp[i][j-1])`).

- Time: O(m * n). Space: O(m * n).

### `EditDistance` (book 9.5)
Find the minimum number of insert/delete/substitute operations to turn `word1` into `word2`.
Matching characters cost nothing (`dp[i][j] = dp[i-1][j-1]`); otherwise the cell takes
`1 + min(substitute, delete, insert)` over the three neighboring cells. The first row/column
are seeded with `0..n` since transforming to/from an empty string costs exactly that many
insertions/deletions.

- Time: O(m * n). Space: O(m * n).

### `WordBreak` (book 9.6)
Determine whether a string can be segmented into words from a dictionary. `dp[i]` is true if
the prefix `s[0..i)` can be fully segmented — true whenever some earlier `dp[j]` is true *and*
the remaining slice `s[j..i)` is itself a dictionary word. `dp[0] = true` (the empty prefix)
seeds the recurrence.

- Time: O(n^2) for the substring scan (plus O(1) average dictionary lookups via `HashSet`).
- Space: O(n) for the dp array plus O(dictionary size) for the set.

### `MaxPathSumMatrix` (book 9.7)
Find the maximum sum along a top-left to bottom-right path through a grid, moving only right
or down. `dp[i][j] = grid[i][j] + max(dp[i-1][j], dp[i][j-1])` — the best path to any cell is
the cell's own value plus whichever neighbor (above or left) had the better path so far. The
first row and column are seeded by straight-line accumulation since they have only one
possible incoming direction.

- Time: O(rows * cols). Space: O(rows * cols).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.dynamicprogramming.DynamicProgrammingDemo
```

`DynamicProgrammingDemo` runs all seven algorithms on textbook sample inputs. The same item
set is fed to both `Knapsack` and `UnboundedKnapsack` at two capacities: at capacity 7 both
answer 9 (reuse buys nothing), while at capacity 10 the unbounded version reaches 14 by
taking the best-ratio item twice against 0/1's 13 — the take-once/take-many difference made
visible. `WordBreak` is run on both a segmentable and a non-segmentable string. Every
result is printed.
