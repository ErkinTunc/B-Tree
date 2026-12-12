
# Architecture

The index is implemented as a balanced, in-memory tree.
Values are stored in leaves, while internal nodes contain
separator keys and child references.

## Project structure

```text
src/
├── main/java/
│   ├── app/
│   │   ├── Main.java
│   │   └── BTreeDemo.java
│   └── btree/
│       ├── BTree.java
│       ├── Node.java
│       ├── BTreeSearch.java
│       ├── BTreePrinter.java
│       └── KeyNormalizer.java
└── test/java/
    └── btree/
```

## Component responsibilities

| Component | Responsibility |
| :--- | :--- |
| `BTree` | Public API, insertion, split propagation and root management |
| `Node` | Key storage, child routing, local insertion and range metadata |
| `BTreeSearch` | Exact, range and prefix traversal |
| `KeyNormalizer` | Case and accent normalization |
| `BTreePrinter` | ASCII tree visualization |
| `BTreeDemo` | Dataset loading and demonstration scenarios |
| `Main` | Application entry point |

Application code accesses the index through `BTree`.
The internal node representation remains package-private.

## Public API

```java
BTree tree = new BTree(16);

tree.insert("Paris", "75");
tree.insert("Lyon", "69");
tree.insert("Évreux", "27");

tree.search("Paris");
tree.searchIntervalle("Lyon", "Paris");
tree.prefixSearch("ev");

tree.prettyPrint();
```

Inserting an existing key replaces its associated value.

## Node configuration

Each tree owns an immutable split threshold, supplied
through its constructor.

```java
BTree smallTree = new BTree(3);
BTree largeTree = new BTree(128);
```

- Default split threshold: `3`
- Minimum accepted threshold: `3`
- A node splits when its key count reaches the threshold.
- After insertion completes, a node holds at most
  `splitThreshold - 1` active keys.

Different tree configurations can coexist without shared
mutable configuration.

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

Subtree range metadata is maintained during insertion
and splitting.

## Search

| Operation | Strategy |
| :--- | :--- |
| Exact | Follow separator keys to the appropriate leaf |
| Range | Traverse matching subtrees using `minKey` and `maxKey` |
| Prefix | Visit leaves and compare normalized keys |

Range queries include both boundaries and return values
ordered by their original keys.

Prefix search ignores case and accents without modifying
stored keys.

Normalized ordering may differ from the original key
ordering. Prefix search therefore avoids subtree pruning
to prevent missing valid matches.

## Current limitations

- Keys and values are stored as `String`.
- Node storage uses fixed-size arrays.
- Nodes are connected through Java object references.
- Leaf-to-leaf links are not implemented.
- Prefix search visits all leaves.
- Disk persistence and page-based storage are not implemented.
- Thread safety is not guaranteed.

The implementation has B+ tree-like characteristics,
including leaf-only values and internal separator keys,
but does not yet support linked-leaf range scans.

## Further reading

- [Design decisions](design-decisions.md)
- [Testing strategy](testing.md)
- [Roadmap](roadmap.md)
