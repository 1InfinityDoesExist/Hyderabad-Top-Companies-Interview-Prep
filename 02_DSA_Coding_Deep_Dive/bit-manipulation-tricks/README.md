# bit-manipulation-tricks

Companion code for the "Bit Manipulation & Classic Trick Questions" pattern chapter (book
sections 12.1–12.8). Eight small, famous tricks — XOR cancellation, majority voting,
cyclic-sort placement, three-way partitioning, two monotonic-stack problems, raw bit
twiddling, and meet-in-the-middle subset enumeration — each replacing an obvious quadratic
or exponential solution with something far cheaper.

## Problems

### `XorTrick` (book 12.1)
Find the single number in an array where every other number appears exactly twice. XOR-ing
every element together cancels all pairs (`x ^ x == 0`) and leaves only the lone value
(`0 ^ x == x`), regardless of order.

- Time: O(n). Space: O(1).

### `BoyerMooreVoting` (book 12.2)
Find the majority element (appears more than n/2 times) in one pass. Maintain a `candidate`
and a `count`; every matching element increments the count, every non-matching element
decrements it, and whenever `count` hits zero the candidate is swapped for the current
element. Because the true majority element outnumbers everything else combined, it always
survives as the final candidate.

- Time: O(n). Space: O(1).

### `CyclicSort` (book 12.3)
Find every number missing from a `1..n` range packed into an n-length array. Values are
swapped into their "home" index (`nums[nums[i] - 1]`) until every present value sits at
`index == value - 1`. A final pass collects every index whose value doesn't match its
expected `i + 1` — those are the missing numbers.

- Time: O(n) — each swap places at least one value in its final home. Space: O(1) extra.

### `DutchNationalFlag` (book 12.4)
Sort an array of only `0`s, `1`s, and `2`s in place in one pass (the classic three-way
partition). Three pointers — `low`, `mid`, `high` — divide the array into four zones
(`0`s, `1`s, unprocessed, `2`s). A `0` at `mid` swaps to the front and both `low`/`mid`
advance; a `1` just advances `mid`; a `2` swaps to the back and only `high` shrinks (`mid`
stays, since the swapped-in value from the back hasn't been classified yet).

- Time: O(n). Space: O(1).

### `MonotonicStack` (book 12.5)
For each day, find how many days until a warmer temperature (`dailyTemperatures`). A stack
holds indices of days whose "warmer day" hasn't been found yet, kept in decreasing
temperature order. When a warmer day arrives, it pops every cooler day the stack is still
holding and records the distance — each index is pushed and popped at most once.

- Time: O(n). Space: O(n) for the stack/output.

### `LargestRectangleHistogram` (book 12.6)
Find the largest rectangle that fits under a histogram. The monotonic stack again, but the
payoff is the width computation: when a bar is popped, the bar now on top of the stack is
its nearest smaller bar on the left and the current index is its nearest smaller bar on the
right, so the rectangle it can anchor spans `i - stack.peek() - 1` (or all of `i` if the
stack emptied). The loop deliberately runs to `i == heights.length` with a virtual height of
`0` so every remaining bar is flushed.

- Time: O(n) — each index is pushed and popped once. Space: O(n) for the stack.

### `BitTricks` (book 12.7)
Three classic bit tricks. `hammingWeight` counts set bits by repeatedly clearing the lowest
set bit (`n &= (n - 1)`) until `n` reaches zero — the loop runs once per set bit, not once
per bit position. `isPowerOfTwo` checks `n > 0 && (n & (n - 1)) == 0`, since a power of two
has exactly one set bit, and clearing it always yields zero. `power` is fast modular
exponentiation: square the base each round and multiply it into the result only where the
exponent has a set bit, taking `% mod` at every step so nothing overflows.

- Time: O(number of set bits), O(1), and O(log exponent) respectively. Space: O(1).

### `MeetInTheMiddle` (book 12.8)
Find the largest subset sum not exceeding a limit, for an `n` too big for 2^n but small
enough for 2^(n/2) (roughly n <= 40). Split the array in half, enumerate all subset sums of
each half by bitmask, sort the second half's sums, then for every sum from the first half
binary-search the largest complement that still fits under the limit. The exponent is halved
at the cost of a sort — the whole point of the technique.

- Time: O(2^(n/2) * n) to enumerate, O(2^(n/2) * log(2^(n/2))) to sort and search.
- Space: O(2^(n/2)) for the two sum arrays.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.bitmanipulationtricks.BitManipulationTricksDemo
```

`BitManipulationTricksDemo` runs all eight tricks against sample inputs and prints every
result — including a before/after view for `DutchNationalFlag`'s in-place sort, a modular
exponentiation large enough that naive repeated multiplication would overflow, and
`MeetInTheMiddle` swept across three limits (one loose, one tight, one below every item).
