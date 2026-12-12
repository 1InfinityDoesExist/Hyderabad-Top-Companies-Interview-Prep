# in-memory-rdbms

Companion code for Chapter 9, "Design an in-memory database". The question sounds enormous and
it is not — you are not being asked for a query planner. You are being asked whether you know
what a table *actually is* underneath: rows plus indexes plus constraints, and how a lookup
changes when an index exists.

## Key classes

### `ColumnType`
`INT`, `STRING`, `DECIMAL`. A closed set of supported types, which is what a real schema
validator would switch on. Keeping it an enum makes "what types do we support?" answerable by
reading one file.

### `Column`
```java
public record Column(String name, ColumnType type, boolean unique) {}
```
A record, because a column definition is pure immutable data — name, type, constraint. Records
give the accessors, `equals`, `hashCode` and `toString` for free, and being immutable they can be
shared across every row without defensive copying. The `unique` flag is doing double duty: it is
both the constraint *and* the instruction to build an index, which mirrors how real databases
back a unique constraint with a unique index.

### `Table`
Three fields, and each one answers a different question.

```java
private final List<Map<String, Object>> rows = new ArrayList<>();
private final Map<String, Map<Object, Set<Integer>>> indexes = new HashMap<>();
```

- **`rows`** — the heap. An `ArrayList` of `Map<String, Object>`, so a row is a bag of
  column-name to value. The list position *is* the row id, which is why an index can store plain
  integers.
- **`indexes`** — column name → (value → set of row positions). Read the nesting outward: for the
  `email` column, for the value `"asha@codivora.dev"`, which rows match. A `Set<Integer>` rather
  than a single `Integer` because the same structure supports a non-unique secondary index
  without changing shape.

**`insert` is two passes, and the order matters.** The first pass checks every unique column
against its index and throws before touching anything. Only when *all* constraints pass does the
second pass append the row and update the indexes. Validate-then-mutate is what makes a rejected
insert atomic: the demo's failed inserts leave `rowCount()` unchanged at 5, with no orphaned row
and no index entry pointing at a row that was never added. Interleaving the check and the write
would leave the table half-updated on the second violating column.

The method is `synchronized` because "check every index, append to the list, update every index"
must be one indivisible unit — two concurrent inserts of the same email could otherwise both pass
the check and both write.

**`selectWhere` is a one-line query planner.**

```java
Map<Object, Set<Integer>> index = indexes.get(column);
if (index != null) {
  return index.getOrDefault(value, Set.of()).stream().map(rows::get).toList();
}
return rows.stream().filter(r -> Objects.equals(r.get(column), value)).toList();
```

If an index exists for the column, the lookup is a hash hit plus a positional fetch — O(1)
regardless of table size. If not, it degrades to a full sequential scan — O(n). This is exactly
the index-scan-versus-seq-scan decision a real optimiser makes, reduced to its essence, and being
able to say "this branch is why your query got slow when you dropped the index" is the point of
the exercise.

`Objects.equals` in the scan branch, not `==` or `.equals`, so a `null` value in a row is
compared safely rather than throwing.

## Patterns used

- **Record for immutable schema metadata** — `Column`.
- **Inverted index** — value → row positions, the same structure a search engine uses.
- **Validate-then-mutate** — constraint checks complete before any state changes.
- **Graceful degradation** — the same API serves indexed and non-indexed columns; only the cost
  changes.

## Edge cases demonstrated

The demo prints a fake `[INDEX SCAN]` / `[SEQ SCAN]` plan marker next to every query so the two
paths are visually distinct.

1. **Indexed lookup** — `WHERE email = ...` and `WHERE id = 4` both take the index path and
   return one row.
2. **Full scan** — `WHERE department = 'platform'` has no index and scans, returning 3 rows.
3. **Empty result from a scan** — `WHERE department = 'legal'` returns 0 rows rather than
   throwing.
4. **Unique violation on a string column** — a duplicate email is rejected with
   `Unique constraint violated on email`.
5. **Unique violation on a numeric column** — a duplicate id is rejected the same way, proving
   the check runs per unique column and not just on the first one.
6. **Rejected inserts leave no trace** — `rowCount()` stays at 5 across both failures, then goes
   to 6 when a valid row is finally inserted.

## Run

```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.inmemoryrdbms.InMemoryRdbmsDemo
```

`InMemoryRdbmsDemo` creates an `employees` table with two unique (indexed) columns and two
plain ones, inserts five rows, runs indexed and scanned queries side by side, then attempts two
constraint-violating inserts and one valid one.
