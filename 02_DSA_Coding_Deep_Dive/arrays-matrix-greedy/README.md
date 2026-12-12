# arrays-matrix-greedy

Companion code for the "Arrays, Matrices & Greedy/Sorting Tricks" pattern chapter (book
sections 10.1–10.9). Nine problems that each lean on a structural property of the input
(matrix ordering, value bounds, sortability, ballot shape) to avoid brute force, plus
classic greedy interval scheduling and the heap-based k-way merge behind external sorting.

## Problems

### `SpiralMatrix` (book 10.1)
Return every element of a matrix in spiral order. Four shrinking boundaries — `top`,
`bottom`, `left`, `right` — are walked in rotation (right along the top row, down the right
column, left along the bottom row, up the left column), each boundary moving inward after its
side is consumed. The `if (top <= bottom)` / `if (left <= right)` guards before the last two
legs prevent re-visiting a row/column already fully consumed on a non-square matrix.

- Time: O(rows * cols). Space: O(1) extra (excluding output).

### `SearchSortedMatrix` (book 10.2)
Search a matrix that is sorted ascending along both rows and columns. Starting at the
top-right corner gives a decision at every step: if the current value is too big, the whole
column can be eliminated (move left); if too small, the whole row can be eliminated (move
down). No binary search needed — one corner walk does it.

- Time: O(rows + cols). Space: O(1).

### `FindDuplicates` (book 10.3)
Given an array of `n` integers in range `[1, n]`, find every value that appears twice,
without extra space. The trick: use each value as an index. For `nums[i]`, negate the value
at index `abs(nums[i]) - 1`. If that slot is already negative, `abs(nums[i])`'s true value has
been visited before — it's a duplicate.

- Time: O(n). Space: O(1) extra (output list aside; the array itself is mutated as scratch
  space).

### `MinimumPlatforms` (book 10.4)
Given train arrival and departure times, find the minimum number of platforms needed so no
two overlapping trains share one. Arrivals and departures are sorted *independently*, then
swept with two pointers: every arrival before the next departure needs a new platform
(increment and track the running max); every departure frees one (decrement).

- Time: O(n log n) for the sorts. Space: O(n) for the sorted copies.

### `LargestNumber` (book 10.5)
Arrange an array of non-negative integers to form the largest possible concatenated number.
Numbers are converted to strings and sorted with a custom comparator: `a` should come before
`b` if `a + b` (as strings) is lexicographically larger than `b + a` — this ordering is what
maximizes the final concatenation. An all-zero input (e.g. `[0, 0]`) is special-cased to
return `"0"` instead of `"00"`.

- Time: O(n log n) for the sort. Space: O(n) for the string array.

### `MeetingRooms` (book 10.6)
Given meeting intervals, find the minimum number of rooms required so no two overlapping
meetings share one. Meetings are sorted by start time; a min-heap of end times represents
currently-occupied rooms. For each meeting, if the earliest-ending room is already free
(`endTimes.peek() <= start`), reuse it (pop it) before pushing the new meeting's end time —
otherwise a new room is implicitly added. The heap's final size is the answer.

- Time: O(n log n). Space: O(n) for the heap.

### `MaxLengthPairChain` (book 10.7)
Given pairs `(a, b)` with `a < b`, find the longest chain where each pair's start is
strictly greater than the previous pair's end. The greedy insight is the sort key: order by
*end* value, not start. Always taking the pair that finishes earliest leaves the most room
for everything after it — the same exchange argument as activity selection.

- Time: O(n log n) for the sort. Space: O(1) beyond the sort (the input array is reordered).

### `RankedChoiceVoting` (book 10.8)
Rank candidates from a list of ranked ballots by first-choice count. Tally first preferences
into a `HashMap`, then sort the entries by count descending with candidate name ascending as
the tie-break — a deterministic total order, which is the detail interviewers push on
because a count-only comparator leaves ties in arbitrary `HashMap` order. Empty ballots are
skipped rather than throwing.

- Time: O(b + c log c) for `b` ballots and `c` distinct candidates. Space: O(c).

### `ExternalSorting` (book 10.9)
Merge k already-sorted chunks (the merge phase of an external sort, where each chunk was
small enough to sort in RAM and was spilled to disk). A min-heap holds one
`{value, chunkIndex, positionInChunk}` entry per chunk, so memory stays O(k) no matter how
large the chunks are; each pop emits the global minimum and pulls only the *next* element
from that same chunk. Empty chunks are never seeded.

- Time: O(N log k) for `N` total elements. Space: O(k) for the heap (plus the output).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.arraysmatrixgreedy.ArraysMatrixGreedyDemo
```

`ArraysMatrixGreedyDemo` runs all nine algorithms on textbook sample inputs and prints every
result — including both a hit and a miss for `SearchSortedMatrix`, a ballot set with a tie
and an empty ballot for `RankedChoiceVoting`, and an empty chunk in the k-way merge input.
