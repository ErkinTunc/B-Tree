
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
- Separation of insertion, search and visualization
- Configurable node capacity
- Independent tree instances
- Regression and structural invariant tests
- Randomized testing against TreeMap
- JaCoCo and PIT integration
- GitHub Actions CI
- Municipality dataset demonstration

See [Testing Strategy](testing.md) for validation results.

## Planned

### 1. Node encapsulation

- Make node fields private.
- Separate leaf insertion from internal-node insertion.
- Move local node operations closer to their data.
- Clear unused references after node splits.
- Simplify and standardize the public API.

### 2. Presentation separation

- Keep console output outside the indexing logic.
- Separate visualization from the core package.
- Preserve the existing demonstration scenarios.

### 3. B+ tree extension

- Introduce linked leaves.
- Support sequential range scans.
- Validate leaf ordering and link consistency.
- Compare recursive and linked-leaf range traversal.

### 4. Performance benchmarking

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

### 5. Dataset and developer experience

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

Extensions will be evaluated after the current index
is fully encapsulated and benchmarked.

## Planned releases

| Version | Milestone |
| :--- | :--- |
| v0.2.0 | Configurable index and extended test suite |
| v0.3.0 | Node encapsulation and presentation separation |
| v0.4.0 | Linked-leaf range traversal |
| v0.5.0 | Performance benchmarks |
| v1.0.0 | Documented and reproducible indexing engine |

Release numbers are provisional until the corresponding
milestones are completed.
