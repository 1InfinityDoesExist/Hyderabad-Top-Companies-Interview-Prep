# heaps-topk

Companion code for the "Heaps & Top-K" pattern chapter (book sections 7.1–7.3). All three
problems use heap or sort ordering to avoid re-scanning the full dataset every time a
summary statistic is needed.

## Problems

### `MedianFinder` (book 7.1)
Maintain a running median over a stream of numbers using two heaps: `lowerHalf` (a max-heap,
via `Collections.reverseOrder()`) holds the smaller half of the numbers seen so far, and
`upperHalf` (a min-heap) holds the larger half. Every `addNum` routes the new value to the
correct half, then rebalances so the two heaps never differ in size by more than one. The
median is then either the top of the larger heap (odd count) or the average of both heap tops
(even count) — no full re-sort needed per insertion.

- Time: O(log n) per `addNum`, O(1) per `findMedian`.
- Space: O(n) for the two heaps.

### `KthLargestElement` (book 7.2)
Find the k-th largest value without sorting the whole array. Keep a *min*-heap capped at
size `k`: push every number, and whenever the heap grows past `k`, poll the smallest. The
counter-intuitive part interviewers probe is exactly that — a min-heap for a "largest"
question — because the root of a k-sized min-heap is the smallest of the top k, which is
the k-th largest overall.

- Time: O(n log k) — beats O(n log n) sorting whenever `k` is small.
- Space: O(k) for the heap.

### `HIndex` (book 7.3)
Given a researcher's citation counts, find their h-index: the largest `h` such that they have
at least `h` papers with at least `h` citations each. Sort citations in descending order; the
h-index is the largest `h` for which the `h`-th paper (1-indexed, so index `h - 1`) still has
at least `h` citations. Once a paper fails that check, no later (smaller-citation) paper can
satisfy a larger `h`, so the scan can stop.

- Time: O(n log n) for the sort.
- Space: O(n) for the boxed/sorted copy.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.heapstopk.HeapsTopKDemo
```

`HeapsTopKDemo` feeds a stream of numbers into `MedianFinder` one at a time, printing the
running median after each insertion; runs `KthLargestElement` for k = 1, 4 and 9 over a
sample array (max, middle and min); then computes the h-index for a sample citation list.
