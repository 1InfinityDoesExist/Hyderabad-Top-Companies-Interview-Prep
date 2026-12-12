# trees-and-graphs

Companion code for the "Trees & Graphs" pattern chapter (book sections 6.1–6.8). Four
problems recurse over or rebuild a binary tree, two traverse a grid treated as an implicit
graph (DFS flood fill and multi-source BFS), and two are textbook graph algorithms on an
adjacency list — Kahn's topological sort and Dijkstra. A shared `TreeNode` class (`val`,
`left`, `right`) is reused by every tree problem.

## Problems

### `LowestCommonAncestor` (book 6.1)
Find the lowest common ancestor of two nodes `p` and `q` in a binary tree. The recursion
returns `root` itself the moment it *is* `p`, `q`, or `null`; otherwise it searches both
subtrees. If both the left and right recursive calls come back non-null, `p` and `q` were
found on opposite sides, so `root` is their LCA. If only one side is non-null, the answer
lives entirely in that subtree and is passed up unchanged.

- Time: O(n). Space: O(h) recursion stack, where `h` is the tree height.

### `DiameterOfBinaryTree` (book 6.2)
Find the length (in edges) of the longest path between any two nodes. A single post-order
`height` recursion returns `1 + max(leftHeight, rightHeight)` as usual, but also updates a
running `maxDiameter` accumulator with `leftHeight + rightHeight` at every node — the
diameter of the whole tree is the best "left arm + right arm" seen at any node, not
necessarily the one at the root.

- Time: O(n). Space: O(h).

### `LevelOrderTraversal` (book 6.3)
Standard BFS level-by-level traversal. The trick that makes it level-*aware* instead of a
flat BFS: capture `queue.size()` as `levelSize` before draining the current level, so exactly
that many nodes are polled (and their children enqueued for the *next* level) before starting
a new inner list.

- Time: O(n). Space: O(n) for the queue/output.

### `TreeBuilder` (book 6.4)
Reconstruct a binary tree from its inorder and preorder traversals. Preorder hands you the
root first; the position of that root value inside inorder splits the remaining values into
the left and right subtrees. Two details make it O(n): a `HashMap<value, inorderIndex>`
built once (so the split is a lookup, not a scan) and a single shared `preIndex` cursor
that advances as the recursion consumes preorder left-to-right. This is the one stateful
class in the module — construct a fresh `TreeBuilder` per tree.

- Time: O(n). Space: O(n) for the index map plus O(h) recursion.

### `NumberOfIslands` (book 6.5)
Count connected groups of `'1'` cells in a character grid. Scan every cell; the first time
an unvisited `'1'` is hit, increment the counter and *sink* the whole island with a DFS
flood fill that rewrites each reached cell to `'0'`. Mutating the grid is the visited-set —
no extra `boolean[][]` needed — so every cell is touched a constant number of times. Note
the method consumes its input grid.

- Time: O(rows * cols). Space: O(rows * cols) recursion depth in the worst case.

### `RottenOranges` (book 6.6)
Multi-source BFS on a grid: every initially-rotten orange (`2`) is seeded into the queue at
once, and each BFS "layer" processed represents one minute passing. Fresh oranges (`1`)
adjacent to a rotten one turn rotten and get enqueued for the next layer. If any fresh orange
is unreachable, `fresh` never reaches zero and the method returns `-1`.

- Time: O(rows * cols). Space: O(rows * cols) for the queue in the worst case.

### `TopologicalSort` (book 6.7)
Order the nodes of a directed graph so every edge points forward — Kahn's algorithm. Count
each node's in-degree, seed a queue with the zero-in-degree nodes, and each time a node is
popped decrement its neighbours' in-degrees, enqueueing any that reach zero. The cycle
check comes free: if the emitted order is shorter than `n`, some nodes never reached
in-degree zero, so the graph has a cycle and the method returns an empty list.

- Time: O(V + E). Space: O(V + E) for the adjacency list and queue.

### `Dijkstra` (book 6.8)
Single-source shortest paths on a graph with non-negative weights. A `PriorityQueue` of
`{node, distance}` pairs always expands the closest unfinalized node. Rather than
decrease-key (which `PriorityQueue` lacks), stale entries are simply pushed and skipped on
pop via the `top[1] > dist[top[0]]` guard. Unreachable nodes keep `Integer.MAX_VALUE`.

- Time: O(E log V). Space: O(V + E).

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.treesandgraphs.TreesAndGraphsDemo
```

`TreesAndGraphsDemo` builds one sample tree shared by the LCA/diameter/level-order demos,
rebuilds the LeetCode `[3,9,20,15,7]` tree from its traversals and prints its level order,
counts the islands in a known 4x5 grid (expects 3), runs Kahn's sort on both a DAG and a
cyclic graph, prints Dijkstra's full distance array from node 0, and runs the
rotten-oranges BFS — printing every intermediate and final result.
