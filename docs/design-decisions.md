# Design Decisions

The following decisions describe the main design choices
and trade-offs behind the current implementation.

## 1. Custom Tree Instead of TreeMap

The index is implemented from scratch to explore the
mechanisms behind database indexing: node splitting,
separator keys, balanced traversal and range queries.

Java's `TreeMap` is used as a correctness reference in
randomized tests rather than as the underlying implementation.

The goal is to understand indexing behavior, not to claim
superiority over existing Java collections.

## 2. Separate Insertion from Child Routing

Leaf insertion and internal-node routing require different
comparison rules.

| Operation | Position |
| :--- | :--- |
| `findInsertionIndex()` | First key greater than or equal to the target |
| `findChildIndex()` | First key strictly greater than the target |

A key equal to an internal separator must be routed
to the right subtree.

Separating these operations fixed duplicate-key handling
and made their responsibilities explicit.

Keys are logically unique. Inserting an existing key
replaces its associated value.

## 3. Range Metadata for Subtree Pruning

Each node maintains `minKey` and `maxKey` metadata.

A range query skips a subtree when:

```text
subtree.maxKey < query.min
or
subtree.minKey > query.max
```

This avoids traversing subtrees that cannot contain
matching keys.

A previous implementation left parent metadata stale
after insertions that did not trigger a split.
This caused valid records to be excluded from range results.

Metadata is now maintained during insertion and splitting.

The trade-off is additional maintenance during insertion
in exchange for potentially less traversal during range queries.

## 4. Prefix Search Without Unsafe Pruning

Prefix search normalizes both the query and stored keys
using lowercase conversion and Unicode accent removal.

Original keys remain unchanged.

For example, `Évreux` can match the prefix `ev`.

The tree is ordered by original keys, not normalized keys.
Applying range pruning to normalized prefixes could
therefore exclude valid matches.

The current implementation visits all leaves.

This favors correctness at the cost of scanning all
stored keys during prefix searches.

## 5. Instance-Level Configuration

The original implementation used shared mutable
configuration for node capacity.

Each tree now has a fixed split threshold represented
by the immutable storage capacities of its nodes.

```java
BTree smallTree = new BTree(3);
BTree largeTree = new BTree(128);
```

Different capacities can coexist without affecting
one another.

Changing the capacity of an existing tree would require
rebuilding it.

Configuration and instance independence are covered by
parameterized tests.

## 6. Separation of Responsibilities

### Node encapsulation

Previously, node fields could be accessed and modified
directly by other classes in the same package.

All node fields are now private. Local insertion and
split operations are managed by `Node`, while `BTree`
coordinates operations across the tree.

Separate methods handle leaf entries and internal separators,
making their different contracts explicit.

This reduces coupling and limits the locations where
structural invariants must be maintained.

Unused references are cleared after splits to avoid
retaining objects that no longer belong to the active node.

### Immutable snapshots

Exposing live nodes to visualization code would weaken
encapsulation and allow external code to depend on
mutable internal storage.

`NodeSnapshot` provides a read-only representation
that remains unchanged after tree modifications.

The trade-off is the time and memory required to
copy the complete tree.

### External visualization

Console rendering belongs to the `visualization` package
rather than the internal node implementation.

The existing `BTree.prettyPrint()` and `BTree.toString()`
methods delegate to the external printer for compatibility.

This preserves existing behavior but retains a dependency
from the public facade to the visualization package.

### API consistency

`rangeSearch()` replaces the inconsistent method name
`searchIntervalle()`.

The former method remains available as a deprecated alias.
This improves naming consistency without breaking
existing callers.

See [Architecture](architecture.md) for component responsibilities.

## 7. Correctness Before Architectural Expansion

Regression tests protect previously identified bugs.
Randomized tests compare behavior against `TreeMap`,
while structural tests verify tree invariants.

JaCoCo measures code coverage. PIT evaluates whether
the tests detect mutations in the implementation.

These tools provide complementary evidence rather than
a guarantee of complete correctness.

See [Testing Strategy](testing.md).

## 8. Benchmark Before Claiming Performance

The implementation has not yet been benchmarked.

Future measurements will compare workloads, dataset sizes
and node capacities using reproducible benchmarks.

Persistent storage and linked-leaf range scans remain
outside the current implementation.

These extensions will build on the tested in-memory index.

See [Roadmap](roadmap.md) for planned development.
