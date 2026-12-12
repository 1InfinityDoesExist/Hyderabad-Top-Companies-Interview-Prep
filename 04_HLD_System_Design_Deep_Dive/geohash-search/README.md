# geohash-search

Companion code for the "Proximity Search / Nearby Drivers" chapter. It builds a geohash index
over ~27 real Hyderabad and Bangalore locations and shows the single mistake that breaks almost
every first attempt at a nearby-search: **querying only the geohash cell the user is standing in.**

## The mechanism

A geohash turns a `(latitude, longitude)` pair into a short base-32 string by interleaving the
bits of the two coordinates. Each character adds 5 bits — 2 or 3 bits per axis — so each extra
character subdivides the cell roughly 32x in area:

| precision | cell near Hyderabad |
| --- | --- |
| 4 | 37.3 x 19.5 km |
| 5 | 4.7 x 4.9 km |
| 6 | 1.2 x 0.6 km |
| 7 | 146 x 153 m |

Because the encoding is a prefix code over a recursive subdivision, **two points sharing a longer
prefix are in a smaller shared box**. That turns "find points near me" into "find rows whose
indexed string starts with X" — a plain B-tree prefix scan, no spatial index required.

## Key classes

### `Geohash`
- `encode(lat, lon, precision)` — the bit-interleaving loop straight from the book: alternate
  longitude/latitude, halve the live range, push a 1 if the value is above the midpoint, emit a
  base-32 character every 5 bits. Alphabet is `0123456789bcdefghjkmnpqrstuvwxyz` (no `a`, `i`,
  `l`, `o` — they read badly).
- `haversineKm(...)` — great-circle distance on a 6371 km sphere. This is the **authority** on
  whether a candidate is actually within the radius; the geohash only narrows the candidate set.
- `decode(hash)` — replays the same bit walk in reverse to recover the cell's bounding box.
- `neighbours(hash)` — decodes the cell, then re-encodes the centre offset by ±one cell height
  and ±one cell width to produce the 8 surrounding cells. Latitude is clamped at the poles and
  longitude wraps at the antimeridian, so the call is total for any input.

Encoding and decoding stay as explicit bit loops — that is the algorithm kernel, and the
interleaving is far clearer written out than folded into a stream.

### `NearbySearchService`
Holds `Map<String, List<GeoPoint>>` keyed by geohash cell. Three search strategies, all returning
the same `SearchOutcome` shape (`cellsScanned`, `candidatesExamined`, sorted `matches`) so the
demo can compare cost as well as answers:

| method | cells read | correct? |
| --- | --- | --- |
| `searchSingleCell` | 1 | **no** — misses anything just over a cell edge |
| `searchWithNeighbours` | 9 | yes, while radius ≤ cell size |
| `scanEverything` | all | yes, but O(n) — the reference answer |

Every strategy filters candidates through `haversineKm`, so a cell that merely *overlaps* the
radius never contributes a false positive.

### `CellBounds`
Record for a decoded cell, with `heightKm()` / `widthKm()` computed by haversine so the demo can
print the real-world cell size at each precision.

## The boundary problem (why this module exists)

`HITEC City (17.4435, 78.3772)` encodes to `tepep` at precision 5. `Madhapur (17.4483, 78.3915)`
is **1.608 km away** — comfortably inside a 2 km radius — but it encodes to `teper`, because the
two sit either side of a cell edge. Observed output:

```
naive (query cell only)    cells=1 candidates=2  found=[HITEC City, Raidurg Metro]
neighbour-aware (9 cells)  cells=9 candidates=10 found=[HITEC City, Raidurg Metro, Madhapur]
MISSED BY THE NAIVE QUERY:
  Madhapur         1.608 km away, but sits in cell teper (not tepep)
```

Nothing is wrong with the encoding. The bug is the assumption that "same cell" means "nearby".
Cell membership is an artifact of where the grid lines fell, and a point 10 m across a line is
in a different cell than a point 4 km away in the same cell. Querying the cell **plus its 8
neighbours** covers the full 3x3 block around the user, which contains every point within one
cell-width — then haversine trims it to the true circle.

## Edge cases demonstrated

- **Radius larger than a cell breaks even the 9-cell query.** Section 7 sweeps radius from 0.5 km
  to 25 km and marks each strategy `ok` / `MISS` against the full scan. At 10 km the 9-cell answer
  finds 10 of 14 — the 3x3 block at precision 5 only reaches ~4.7 km. The fix is to pick precision
  from the radius (or expand more rings), not to add more neighbours blindly.
- **Prefix length is a hint, not a metric.** Section 3 shows Madhapur and Gachibowli both share the
  4-character prefix `tepe` with HITEC City despite being 1.6 km and 3.0 km away, and MG Road
  Bangalore shares only `t` at 503 km. Ranking by prefix length would order these wrongly.
- **Neighbour-aware equals full scan.** Section 6 asserts the two produce the identical result list
  while examining 10 candidates instead of 27.
- **Total neighbour function** — pole clamping and antimeridian wrap mean `neighbours()` never
  throws, and duplicate cells (which happen near the poles) are de-duplicated.
- **Input validation** — `GeoPoint` rejects blank ids and out-of-range coordinates in its compact
  constructor; `NearbySearchService` rejects a precision outside 1..12.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.geohashsearch.GeohashSearchDemo
```

Seven sections print: encoding at increasing precision, real cell sizes, prefix-vs-distance,
the index occupancy per cell, the boundary problem, the correctness check against a full scan,
and the radius sweep showing where the 9-cell trick runs out.
