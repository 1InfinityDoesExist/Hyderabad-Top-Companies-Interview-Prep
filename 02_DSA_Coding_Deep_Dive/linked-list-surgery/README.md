# linked-list-surgery

Companion code for the "Linked List Pointer Surgery" pattern chapter (book sections
5.1–5.6). Six problems that mutate or compare singly linked lists using only a constant
number of extra pointers — no arrays, no storage proportional to list length (except the
merge, which needs a heap of size k, and the reverse check, which is deliberately the
stack-based answer). A shared `ListNode` class (`val` + `next`) is reused by every problem
instead of being redefined per class; `RandomNode` adds the extra `random` pointer that
5.4 needs.

## Problems

### `ReverseLinkedList` (book 5.1)
Reverse a singly linked list in place. Three rolling references — `previous`, `current`,
`next` — walk the list once: save `current.next` before overwriting it, point `current` back
at `previous`, then slide all three references forward.

- Time: O(n). Space: O(1).

### `CycleDetection` (book 5.2)
Detect (and remove) a cycle using Floyd's tortoise and hare. A `slow` pointer advances one
node at a time, a `fast` pointer advances two; if they ever meet, a cycle exists. To find the
cycle's *entry* node, reset one pointer to `head` and advance both one step at a time — they
are guaranteed to meet exactly at the cycle's start (a consequence of the distance math
between the meeting point and the entry point). To remove the cycle, walk from the entry node
back around to the last node before it repeats, and null out its `next`.

- Time: O(n). Space: O(1).

### `MergeKSortedLists` (book 5.3)
Merge k sorted linked lists into one sorted list. A min-heap (`PriorityQueue<ListNode>`
ordered by `val`) holds the current head of each list; repeatedly pop the smallest, append it
to the output, and push its successor (if any) back onto the heap.

- Time: O(N log k), where `N` is the total number of nodes and `k` is the number of lists.
- Space: O(k) for the heap.

### `CloneRandomList` (book 5.4)
Deep-copy a list whose nodes carry an extra `random` pointer, in O(1) extra space. The
weave trick: pass 1 splices each copy directly *after* its original (`A -> A' -> B -> B'`),
so pass 2 can wire randoms with the one-liner `cur.next.random = cur.random.next` — the
copy of any node is always the node right after it. Pass 3 unzips the two lists, restoring
the original exactly as it was found.

- Time: O(n) — three linear passes. Space: O(1) extra (no HashMap).

### `IntersectionOfLinkedLists` (book 5.5)
Find the node where two singly linked lists intersect (or `null` if they don't). Two
pointers each walk their own list, then switch to the *other* list's head once they reach the
end. Because `lenA + lenB == lenB + lenA`, both pointers cover the exact same total distance
and arrive at the intersection node (or both hit `null`) at the same step — no length
calculation needed up front.

- Time: O(m + n). Space: O(1).

### `IsReverseOfList` (book 5.6)
Decide whether list B is the reverse of list A *without* reversing or mutating either one
(the PayPal phrasing). Push every value of A onto a stack, then walk B popping as you go:
LIFO order turns the stack into "A read backwards". Any mismatch, an early-empty stack, or
a non-empty stack at the end means the answer is `false` — that last check is what catches
a B that is merely a prefix of reversed A.

- Time: O(m + n). Space: O(n) for the stack — the explicit price of not mutating the input.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.linkedlistsurgery.LinkedListSurgeryDemo
```

`LinkedListSurgeryDemo` builds small lists for each problem and prints before/after state:
reversing `1->2->3->4->5`, detecting and stripping a cycle out of `3->2->0->-4->(back to 2)`,
merging three sorted lists, deep-copying the LeetCode `[7,13,11,10,1]` random-pointer list
(printing the clone, proving the original was restored, and asserting no node is shared),
locating the shared tail of two intersecting lists, and running the reverse check against
an exact reverse, a scrambled list and a shorter list.
