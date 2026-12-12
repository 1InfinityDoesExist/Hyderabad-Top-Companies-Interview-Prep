# two-pointers

Companion code for the "Two Pointers" pattern chapter (book sections 1.1–1.5) of the DSA
Coding Deep Dive. Five classic problems that all shrink from brute-force O(n^2)/O(n^3)
down to linear, near-linear or logarithmic time by walking two indices toward (or across)
each other instead of re-scanning the array.

## Problems

### `ThreeSum`
Find every unique triplet in an array that sums to zero. The key insight: sort the array
first, then fix one element (`nums[i]`) and use two pointers (`left`, `right`) sweeping
inward across the remaining sorted range to find pairs that complete the sum to zero.
Sorting also makes duplicate-skipping trivial (skip over equal adjacent values for `i`,
`left`, and `right`) so the result never contains the same triplet twice.

- Time: O(n^2) — outer loop O(n), inner two-pointer sweep O(n).
- Space: O(1) extra (excluding the output list); sorting is done in place.

### `TrappingRainWater`
Given a histogram of bar heights, compute how much rainwater it can trap. The trick:
water trapped above any bar is bounded by the *smaller* of the tallest bar to its left
and the tallest bar to its right. Walking two pointers inward from both ends lets us
always process the side with the smaller current height, because that side's `leftMax`
or `rightMax` is already guaranteed final for that pointer's position.

- Time: O(n), single pass.
- Space: O(1).

### `TwoSum` (book 1.3)
Given an array and a target, return the indices of the two numbers that add up to the
target. A single pass with a `HashMap<value, index>` lets us check, for each number,
whether its complement (`target - num`) has already been seen — no nested loop needed.

- Time: O(n).
- Space: O(n) for the map.

### `SmallestSubarrayToSort` (book 1.4)
Find the shortest subarray that, once sorted, makes the whole array sorted. Scan inward
from both ends to find the first out-of-order pair on each side, take the `min`/`max`
inside that candidate window, then *expand* the window outward while a neighbour on the
left is greater than the window `min` or a neighbour on the right is smaller than the
window `max`. That expansion is the step most candidates forget.

- Time: O(n) — a constant number of linear passes.
- Space: O(1).

### `MedianOfTwoSortedArrays` (book 1.5)
Find the median of two sorted arrays without merging them. Binary-search the *partition
point* on the shorter array: pick `i` elements from `a`, which forces `j = (m+n+1)/2 - i`
from `b`. The partition is correct when `aLeft <= bRight && bLeft <= aRight`; sentinels
(`MIN_VALUE`/`MAX_VALUE`) handle the empty-side edges so no special cases are needed.

- Time: O(log(min(m, n))).
- Space: O(1) (the single recursive call just swaps the arguments).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.twopointers.TwoPointersDemo
```

`TwoPointersDemo` runs all five algorithms against sample inputs (including the classic
LeetCode examples plus an already-sorted array and both odd- and even-length median
cases) and prints each result so correctness is visible at a glance.
