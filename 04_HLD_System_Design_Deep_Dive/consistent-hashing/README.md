# consistent-hashing

The sharding mechanism behind Cassandra, DynamoDB partitioning, Memcached client rings and
every "how do you shard the cache?" interview question. This module implements the ring from
scratch and then **measures** the property that justifies it: adding a node remaps roughly
`1/N` of the keys instead of nearly all of them.

## Key classes

### `HashRingKeys`
The hash function used for both ring positions and key positions. It MD5-digests the UTF-8
bytes, folds the first 8 digest bytes into a `long` (little-endian), and masks with
`Long.MAX_VALUE` to force a non-negative value. A cryptographic-quality digest is used
deliberately: `String.hashCode()` clusters badly for structured keys like `user:1`,
`user:2`, … and would produce a lopsided ring.

### `ConsistentHashRing`
A `TreeMap<Long, String>` is the ring — the key is a point on the `[0, Long.MAX_VALUE]`
circle, the value is the physical node that owns that point.

- `addNode(node)` hashes `node + "#vn" + replica` for `replica` in `[0, virtualNodesPerNode)`
  and inserts one ring entry per replica. With 150 virtual nodes and 4 physical nodes, the
  ring holds 600 points.
- `removeNode(node)` deletes exactly those replica points. Nothing else on the ring moves —
  that locality is the whole trick.
- `getNode(key)` hashes the key and walks **clockwise** to the first ring point at or after
  it, via `TreeMap.ceilingKey`. A `null` result means the key hashed past the last point, so
  it wraps around to `ring.firstKey()`. That wraparound branch is the one everybody forgets
  and the one interviewers probe.
- Both `addNode` and `removeNode` are idempotent — re-adding a known node is a no-op, so the
  ring can never end up with duplicate replica points for one node.

### `ModuloSharding`
The straw man: `nodes.get(floorMod(hash(key), nodes.size()))`. It distributes beautifully
(each node gets ~25% of keys) and falls apart the instant `nodes.size()` changes, because the
divisor changes for **every** key at once.

## What the demo proves

`ConsistentHashingDemo` hashes 10,000 keys (`user:0:session` … `user:9999:session`) and
prints, in order:

1. **Distribution over 4 nodes** with 150 virtual nodes each — roughly 22–28% per node.
2. **Distribution after adding `cache-e`** — rebalances to roughly 18–22% per node.
3. **The headline number.** Observed run: **22.13%** of keys changed owner, against a
   theoretical ideal of 20.00% (`1/5`).
4. **The contrast.** The same 4→5 change under `hash(key) % N` moved **80.05%** of keys —
   a **3.6x** remapping amplification. In cache terms that is an 80% cold-cache event and a
   thundering herd on the database, versus a 22% one. This contrast is the entire reason the
   ring exists.
5. **Node removal.** Dropping `cache-b` from the 5-node ring moved 20.90% of keys — again
   about `1/N`, and only the keys that `cache-b` owned; every other key kept its home.
6. **Why virtual nodes matter.** The same 4 physical nodes are measured at 1, 5, 50, 150 and
   500 replicas. With 1 virtual node the busiest node holds 3.35x the quietest node's share
   (observed 4062 vs 1212 keys); by 50+ replicas the imbalance settles around 1.1–1.3x. Four
   random points on a circle simply do not cut it into four equal arcs — hundreds of points do.

## Edge cases covered

- **Wraparound**: keys hashing beyond the largest ring point are served by the first node
  clockwise, i.e. `ring.firstKey()`.
- **Empty ring**: `getNode` throws `IllegalStateException` rather than returning `null`.
- **`virtualNodesPerNode < 1`** is rejected in the constructor — fail fast, since a zero-replica
  node would silently never own anything.
- **Duplicate add / unknown remove** are no-ops, keeping the ring and the physical-node set in
  sync.
- The vnode sweep deliberately shows that 5 replicas is *worse* than 1 in this particular run
  (8.42x vs 3.35x) — small replica counts are noise, not a smooth improvement curve. Only
  once you reach the 100+ range does the law of large numbers make the spread reliable.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.consistenthashing.ConsistentHashingDemo
```

Exact percentages shift slightly with the key set, but the shape is stable: consistent
hashing lands near `100/N` %, modulo lands near 80%.
