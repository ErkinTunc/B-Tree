# Project Roadmap

The project focuses on database indexing internals,
from a tested in-memory tree to more advanced
indexing and storage concepts.

## Completed

- In-memory key-value indexing
- Exact, range and normalized prefix searches
- Leaf and internal node splitting
- Duplicate-key replacement
- Subtree pruning using range metadata
- Configurable node capacity and independent tree instances
- Node encapsulation and separate leaf/internal insertion
- Cleanup of unused references after node splits
- Immutable tree snapshots
- Separation of indexing and visualization responsibilities
- Backward-compatible range search API
- Regression and structural invariant tests
- Randomized testing against TreeMap
- JaCoCo and PIT integration
- GitHub Actions CI
- Municipality dataset demonstration

See [Testing Strategy](testing.md) for validation results.

## Planned

### 1. B+ tree extension

- Introduce linked leaves.
- Support sequential range scans.
- Validate leaf ordering and link consistency.
- Compare recursive and linked-leaf range traversal.

### 2. Performance benchmarking

Use JMH to measure:

- Insert throughput
- Exact lookup latency
- Range query latency
- Prefix query latency
- Impact of different node capacities

Compare results against linear search and TreeMap
where their behavior is equivalent.

Document the workload, dataset size, environment
and observed trade-offs.

### 3. Dataset and developer experience

- Separate dataset loading from demonstration code.
- Add automated dataset integration tests.
- Expose tree statistics.
- Improve the command-line interface.
- Keep documentation and releases up to date.

## Possible extensions

These are outside the current development scope:

- Persistent storage
- Page-based node representation
- Bulk loading
- Deletion
- Page caching
- A simplified LSM-tree implementation

Extensions will be evaluated after linked-leaf traversal
and performance benchmarking are completed.

## Release milestones

| Version | Milestone                                      | Status      |
| :------ | :--------------------------------------------- | :---------- |
| v0.2.0  | Configurable index and extended test suite     | Released    |
| v0.3.0  | Node encapsulation and presentation separation | Implemented |
| v0.4.0  | Linked-leaf range traversal                    | Planned     |
| v0.5.0  | Performance benchmarks                         | Planned     |
| v1.0.0  | Documented and reproducible indexing engine    | Planned     |

Release numbers are provisional until the corresponding
milestones are completed.
