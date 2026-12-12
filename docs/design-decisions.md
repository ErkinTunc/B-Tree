
# Design Decisions

The following decisions describe the main design choices
and trade-offs behind the current implementation.

## 1. Custom Tree Instead of TreeMap

The index is implemented from scratch to explore the
mechanisms behind database indexing: node splitting,
separator keys, balanced traversal and range queries.

Java's `TreeMap` is used as a correctness reference in
randomized tests, rather than as the underlying implementation.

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
and made their different responsibilities explicit.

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
after insertions that did not trigger a split. This caused
valid records to be excluded from range results.

Metadata is now updated during insertion and splitting.

The trade-off is additional maintenance during insertion
in exchange for potentially less traversal during range queries.

## 4. Prefix Search Without Unsafe Pruning

Prefix search normalizes both the query and stored keys
using lowercase conversion and Unicode accent removal.

Original keys remain unchanged.

For example, `Évreux` can match the prefix `ev`.

The tree is ordered by original keys, not normalized keys.
Applying the existing range-pruning rules to normalized
prefixes could therefore exclude valid matches.

The current implementation visits all leaves.

This favors correctness at the cost of scanning all
stored keys during prefix searches.

## 5. Instance-Level Configuration

The original implementation used a shared mutable
configuration for node capacity.

Each tree now owns a private, immutable split threshold.

```java
BTree smallTree = new BTree(3);
BTree largeTree = new BTree(128);
```

This allows trees with different capacities to coexist
without affecting one another.

The threshold is fixed when a tree is created. Changing
the capacity of an existing tree would require rebuilding it.

Configuration and instance independence are covered by
parameterized tests.

## 6. Separation of Responsibilities

The original tree implementation combined several
responsibilities.

These are now distributed across focused components:

- `BTree`: insertion and tree coordination
- `Node`: local storage and node operations
- `BTreeSearch`: search traversal
- `KeyNormalizer`: string normalization
- `BTreePrinter`: tree visualization
- `BTreeDemo`: dataset loading and demonstrations

The index does not depend on the application or dataset
loading logic.

Internal classes remain package-private. Node fields
are still accessible within the package, so stronger
encapsulation remains a future refactoring step.

## 7. Correctness Before Architectural Expansion

Regression tests protect previously identified bugs.
Randomized tests compare behavior against `TreeMap`,
while structural tests verify tree invariants.

JaCoCo measures code coverage. PIT evaluates whether
the tests detect mutations in the implementation.

These tools provide complementary evidence rather than
a guarantee of complete correctness.

See [Testing Strategy](testing.md) for the methodology
and results.

## 8. Benchmark Before Claiming Performance

The implementation has not yet been benchmarked.

Future measurements will compare workloads, dataset sizes
and node capacities using reproducible benchmarks.

Persistent storage and linked-leaf range scans are also
outside the current implementation.

These extensions will build on the tested in-memory index.

See [Roadmap](roadmap.md) for planned development.
