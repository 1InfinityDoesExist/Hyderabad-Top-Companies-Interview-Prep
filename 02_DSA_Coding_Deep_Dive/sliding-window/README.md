# sliding-window

Companion code for the "Sliding Window" pattern chapter (book sections 2.1–2.3). The first
two problems maintain a window over the input and expand/shrink its boundaries based on a
condition, avoiding the O(n^2) or worse cost of re-scanning substrings from every starting
index. The third is the chapter's deliberate trap: it *looks* like a window problem but is
not one.

## Problems

### `LongestSubstringWithoutRepeat` (book 2.1)
Find the length of the longest substring with no repeated characters. A `HashMap<Character,
Integer>` records the last index each character was seen at. As `windowEnd` advances, if the
current character was last seen at or after `windowStart`, the window start jumps past that
duplicate — the window only ever grows or slides forward, never shrinks character by character.

- Time: O(n), each character is visited once by `windowEnd`.
- Space: O(min(n, alphabet size)) for the map.

### `LongestSubstringKDistinct` (book 2.2)
Find the length of the longest substring containing at most `k` distinct characters. The
window carries a `HashMap<Character, Integer>` frequency table; `counts.size()` *is* the
distinct-character count. Whenever it exceeds `k`, shrink from the left one character at a
time, removing a key only when its count hits zero. `Map.merge` does the
increment/decrement-and-drop in a single call.

- Time: O(n) — every index enters and leaves the window at most once.
- Space: O(k) for the frequency map.

### `LongestValidParentheses` (book 2.3)
Find the length of the longest valid (well-formed) parentheses substring. A stack holds
indices; it is seeded with `-1` as a base marker for "the position just before the current
valid window." Every `(` pushes its index; every `)` pops. If the pop empties the stack, the
current `)` becomes the new base marker (nothing valid can span across it). Otherwise, the
distance between the current index and the new stack top is the length of a valid run ending
here, tracked as `best`.

- Time: O(n), each index is pushed and popped at most once.
- Space: O(n) for the stack.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.slidingwindow.SlidingWindowDemo
```

`SlidingWindowDemo` runs all three algorithms on sample inputs — including `"eceba"` swept
across `k = 1..3`, and edge cases like an empty string and a string with no valid
parentheses at all — and prints every result.
