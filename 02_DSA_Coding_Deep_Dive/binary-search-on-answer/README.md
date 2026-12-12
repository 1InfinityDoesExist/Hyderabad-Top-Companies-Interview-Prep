# binary-search-on-answer

Companion code for the "Binary Search & Search-on-Answer" pattern chapter (book sections
4.1–4.3). The first two problems apply binary search to a monotonic *decision function*
rather than to array values directly — the classic "binary search on answer" trick — plus
the classic variant for searching a rotated sorted array.

## Problems

### `KokoEatingBananas` (book 4.1)
Find the minimum integer eating speed `k` such that Koko can finish all banana piles within
`h` hours. The key insight: as `k` increases, the hours needed to finish decreases
monotonically — so instead of searching the piles, binary search over the *candidate speed*
range `[1, max(piles)]`. For each candidate `mid`, compute the hours needed (ceiling division
per pile via `(pile + mid - 1) / mid`) and shrink the search range based on whether that's
within budget.

- Time: O(n log m), where `m` is the largest pile size.
- Space: O(1).

### `ShipWithinDays` (book 4.2)
Find the least ship capacity that clears all packages within `days` days, keeping the
packages in their given order. Same shape as Koko: the answer lives in
`[max(weights), sum(weights)]` — the lower bound because one package must fit, the upper
bound because one day can carry everything. For each candidate capacity, greedily fill
days and count how many are needed; fewer-or-equal days means the capacity is feasible, so
search left for something smaller.

- Time: O(n log(sum - max)).
- Space: O(1).

### `SearchRotatedSortedArray` (book 4.3)
Find the index of a target in a sorted array that has been rotated at an unknown pivot. At
each step, one half of the range (`[lo, mid]` or `[mid, hi]`) is always still sorted — check
`nums[lo] <= nums[mid]` to determine which half is sorted, then check whether the target
falls inside that sorted half's value range to decide which half to keep searching.

- Time: O(log n).
- Space: O(1).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.binarysearch.BinarySearchDemo
```

`BinarySearchDemo` runs all three algorithms on sample inputs — the ship capacity is swept
across 5, 4 and 1 day budgets to show the answer moving, and the rotated-array search is
also run with a target that is absent (returns `-1`) — and prints every result.
