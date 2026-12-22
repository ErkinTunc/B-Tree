# Architecture

The index is implemented as a balanced, in-memory tree.
Values are stored in leaves, while internal nodes contain
separator keys and child references.

This structure has B+ tree-like characteristics but does
not yet support linked-leaf traversal.

## Project structure

```text
src/
├── main/java/
│   ├── app/
│   │   ├── Main.java
│   │   └── BTreeDemo.java
│   ├── btree/
│   │   ├── BTree.java
│   │   ├── Node.java
│   │   ├── NodeSnapshot.java
│   │   ├── BTreeSearch.java
│   │   └── KeyNormalizer.java
│   └── visualization/
│       └── BTreePrinter.java
└── test/java/
    ├── btree/
    └── visualization/
```

## Component responsibilities

| Component | Responsibility |
| :--- | :--- |
| `BTree` | Public API, recursive insertion, split propagation and root management |
| `Node` | Private storage, local insertion, child routing, splitting and range metadata |
| `NodeSnapshot` | Immutable representation of a node and its descendants |
| `BTreeSearch` | Exact, range and prefix traversal |
| `KeyNormalizer` | Case and accent normalization |
| `BTreePrinter` | ASCII visualization and compact string formatting |
| `BTreeDemo` | Dataset loading and demonstration scenarios |
| `Main` | Application entry point |

Application code accesses the index through `BTree`.
The internal `Node` class remains package-private,
and all its fields are private.

## Public API

```java
import btree.BTree;
import visualization.BTreePrinter;

BTree tree = new BTree(16);

tree.insert("Paris", "75");
tree.insert("Lyon", "69");
tree.insert("Évreux", "27");

tree.search("Paris");              // "75"
tree.rangeSearch("Lyon", "Paris");  // ["69", "75"]
tree.prefixSearch("ev");           // ["Évreux -> 27"]

BTreePrinter.print(tree.snapshot());
```

Inserting an existing key replaces its associated value.
Null keys and values are not accepted during insertion.

An unsuccessful exact search returns `null`.

The former `searchIntervalle()` method remains available
as a deprecated alias for `rangeSearch()`.

## Node configuration

The split threshold supplied through the constructor
determines the fixed storage capacities of the tree's nodes.

```java
BTree smallTree = new BTree(3);
BTree largeTree = new BTree(128);
```

- Default split threshold: `3`
- Minimum accepted threshold: `3`
- A node splits when its key count reaches the threshold.
- After insertion, a node holds at most `splitThreshold - 1` active keys.

Different configurations can coexist without shared
mutable state.

New nodes inherit the capacity of their original node
during splitting and root creation.

## Insertion

Insertion descends through internal nodes until it reaches
the appropriate leaf.

1. Find the insertion position.
2. Replace the value if the key already exists.
3. Otherwise, insert the new key-value pair.
4. Split the node if the threshold is reached.
5. Propagate the split towards the root.

A leaf split copies the first key of the right leaf into
its parent as a separator.

An internal split promotes the median key.

If the root splits, a new root is created, increasing
the tree height by one.

`Node` performs local insertion and splitting, while
`BTree` coordinates recursive insertion and split propagation.

Unused key, value and child references are cleared after
splits. Subtree range metadata is maintained even when
an insertion does not trigger a split.

## Search

| Operation | Strategy |
| :--- | :--- |
| Exact | Follow separator keys to the appropriate leaf |
| Range | Traverse matching subtrees using `minKey` and `maxKey` |
| Prefix | Visit leaves and compare normalized keys |

A key equal to a separator is routed to the right child.

Range queries include both boundaries and return values
ordered by their original keys.

Prefix search ignores case and accents without modifying
stored keys.

Normalized ordering may differ from original key ordering.
Prefix search therefore avoids subtree pruning to prevent
missing valid matches.

## Snapshots and visualization

`BTree.snapshot()` creates an immutable representation
of the current tree.

A snapshot contains only active keys, leaf values and
child snapshots. It exposes no mutable nodes or backing arrays.

Subsequent insertions and value replacements do not
modify existing snapshots.

`BTreePrinter` renders snapshots without accessing the
internal node representation.

The existing `prettyPrint()` and `toString()` methods
delegate to the external printer for backward compatibility.

Creating a full snapshot requires O(n) time and space.
Snapshot creation must not run concurrently with tree modifications.

## Current limitations

- Keys and values are stored as `String`.
- Node storage uses fixed-size arrays.
- Nodes are connected through Java object references.
- Leaf-to-leaf links are not implemented.
- Prefix search visits all leaves.
- Disk persistence and page-based storage are not implemented.
- Thread safety is not guaranteed.

## Further reading

- [Design decisions](design-decisions.md)
- [Testing strategy](testing.md)
- [Roadmap](roadmap.md)
