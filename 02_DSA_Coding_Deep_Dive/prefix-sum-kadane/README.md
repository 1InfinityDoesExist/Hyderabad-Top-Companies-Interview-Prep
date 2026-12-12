# prefix-sum-kadane

Companion code for the "Prefix Sum & Kadane's" pattern chapter (book sections 3.1–3.2).
Both problems turn a question about subarray sums into a question about a single running
total, so no subarray ever needs to be re-summed from scratch.

## Problems

### `MaxSubArray` (book 3.1)
Kadane's algorithm: find the maximum sum of any contiguous subarray. At each index, decide
whether extending the previous subarray (`currentSum + nums[i]`) beats starting fresh from
`nums[i]` alone. A negative `currentSum` can only drag down anything added after it, so the
moment continuing would be worse than restarting, Kadane's implicitly restarts.

- Time: O(n), one pass.
- Space: O(1).

### `SubarraysDivByK` (book 3.2)
Count how many subarrays have a sum divisible by `k`. The insight: if two prefix sums have
the same remainder mod `k`, the subarray between them is divisible by `k`. A running
remainder is tracked while sweeping the array, and a `HashMap<remainder, count>` records how
many prefixes have produced each remainder so far (seeded with `remainderCount.put(0, 1)` for
the empty prefix). Java's `%` can return a negative remainder for negative sums, so the
remainder is normalized with `((r % k) + k) % k`.

- Time: O(n).
- Space: O(k) for the remainder map (at most `k` distinct remainders).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.prefixsumkadane.PrefixSumKadaneDemo
```

`PrefixSumKadaneDemo` runs both algorithms on sample inputs and prints the results.
