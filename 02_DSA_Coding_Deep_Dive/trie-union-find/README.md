# trie-union-find

Companion code for the "Trie & Union-Find" pattern chapter (book sections 11.1–11.5). Two
reusable data structures (`UnionFind`, `Trie`) plus three problems built on `UnionFind` and
one that pairs its own map-backed trie with DFS backtracking.

## Data structures

### `UnionFind`
Disjoint-set with path compression (`find` recursively re-parents every visited node
straight to the root) and union-by-rank (the shorter tree is always attached under the
taller one, keeping trees flat). `union(x, y)` returns `false` when `x` and `y` are already
in the same set — that "already connected" signal is exactly what makes `RedundantConnection`
trivial to build on top of it.

- `find`: O(alpha(n)) amortized (effectively constant).
- `union`: O(alpha(n)) amortized.

### `Trie` (book 11.4)
A prefix tree over lowercase letters, using a fixed `children[26]` array per node instead of
a map (faster, since the alphabet is fixed and small). `insert` walks/creates a path
character by character and marks the final node `isWord`; `search` and `startsWith` share a
`traverse` helper and differ only in whether the final node must also be a complete word.

- `insert` / `search` / `startsWith`: O(word length) each.

## Problems built on `UnionFind`

### `RedundantConnection` (book 11.1)
Given a tree with one extra edge added (making exactly one cycle), find that redundant edge.
Process edges in order, unioning their endpoints; the very first edge whose `union()` call
returns `false` connects two nodes already in the same component — that edge is the one
closing the cycle, and by problem convention it is also the answer to return.

- Time: O(n * alpha(n)). Space: O(n).

### `AccountsMerge` (book 11.3)
Merge accounts that share at least one email address, even across different account entries
for the same person. Every email gets a numeric id; `UnionFind` unions all emails within a
single account together. Emails are then grouped by their union-find root into a `TreeSet`
(sorted, deduplicated), and each group is prefixed with the owner's name (read off the first
— i.e. alphabetically smallest — email in the group).

- Time: O(n log n) for the sorted email sets (n = total emails). Space: O(n).

### `UndirectedCycleDetection` (book 11.2)
Decide whether an undirected graph contains a cycle. Union every edge's endpoints; the first
`union()` that returns `false` means both endpoints were already connected, so this edge
closes a cycle. Same three lines as `RedundantConnection`, asked as a yes/no instead of
"which edge" — worth noticing that the directed version needs DFS colouring or Kahn's
instead, because union-find has no notion of edge direction.

- Time: O(E * alpha(V)). Space: O(V).

## Problem built on a trie

### `WordSearchII` (book 11.5)
Find every dictionary word that can be spelled by walking adjacent cells of a board without
reusing a cell. The naive approach runs one DFS per word; instead, load all words into a
`TrieNode` trie once and run a single DFS per starting cell that walks board and trie in
lockstep — a missing child prunes the entire branch immediately. Two details matter:
`next.word = null` after a hit deduplicates results without a `Set`, and the `'#'` sentinel
written into `board[r][c]` (then restored on the way out) marks the current path's cells as
in-use. `TrieNode` uses a `HashMap` rather than `Trie`'s `children[26]` array because it
also has to carry the full matched word; it is a private nested class because nothing
outside `WordSearchII` uses it.

- Time: O(rows * cols * 4^L) worst case for max word length L, but the trie prunes almost
  all of it in practice. Space: O(total characters in the dictionary).
- Note: `findWords` restores the board, but it does consume the trie's `word` markers, so
  the dictionary can only be searched once per call.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.trieunionfind.TrieUnionFindDemo
```

`TrieUnionFindDemo` exercises `UnionFind` directly (including the `false` return on an
already-connected pair), finds the redundant edge in a small cyclic edge list, runs the cycle
check on both an acyclic and a cyclic graph, merges the classic four-account
`AccountsMerge` example, exercises `Trie` insert/search/startsWith (including the "app" vs
"apple" prefix-but-not-word distinction), and runs `WordSearchII` on the LeetCode board,
printing the words it locates.
