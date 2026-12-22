# Testing Strategy

The test suite protects search correctness, tree structure
and existing behavior during refactoring.

## Test results

Local validation of the v0.3.0 implementation using Java 21.

| Metric | Result |
| :--- | :---: |
| Automated tests | 100/100 passing |
| Randomized operations | 50,000 |
| Line coverage (btree + visualization) | 99.2% |
| Branch coverage (btree + visualization) | 97.4% |
| Mutation coverage (PIT) | 98.0% |
| Test strength (PIT) | 98.0% |

## Test suite

All tests use JUnit 5.

Core tests are located in `src/test/java/btree`.
Visualization tests are located in `src/test/java/visualization`.

| Test class | Tests | Responsibility |
| :--- | ---: | :--- |
| BTreeInsertionTest | 8 | Insertion and node splitting |
| BTreeSearchTest | 18 | Search behavior and API compatibility |
| BTreeRegressionTest | 7 | Known bugs and invalid inputs |
| BTreeConfigurationTest | 11 | Capacity and instance independence |
| BTreeInvariantTest | 12 | Structural correctness and storage cleanup |
| BTreeRandomizedTest | 5 | Comparison against TreeMap |
| NodeTest | 21 | Local insertion, splitting and validation |
| BTreeSnapshotTest | 7 | Snapshot structure and immutability |
| BTreePrinterTest | 8 | Visualization and output compatibility |
| BTreeToStringTest | 3 | Legacy string representation |
| **Total** | **100** | |

The counts include parameterized test invocations.

## Regression testing

Two historical bugs are covered by dedicated regression tests:

- Duplicate keys were not always replaced correctly across node splits.
- Stale range metadata caused valid records to be skipped during range searches.

Additional tests protect inactive storage cleanup,
snapshot immutability and backward-compatible behavior.

These tests prevent previously verified behavior from
being accidentally changed during refactoring.

## Randomized testing

The implementation is compared against Java's `TreeMap`
as a correctness reference.

- Fixed random seed: `42`
- 10,000 operations per configuration
- Split thresholds: `3`, `4`, `5`, `16`, `128`
- Total: 50,000 randomized operations

The workload includes insertions, value replacements,
exact lookups and inclusive range queries.

Results are compared with `TreeMap` throughout the workload.
All possible keys and the complete range are checked
again at the end.

The fixed seed makes failures reproducible.

## Structural invariants

Behavioral tests alone cannot guarantee a valid tree structure.

Structural tests insert 1,000 shuffled keys for each
of the five configurations and verify the tree after
every insertion.

The following invariants are checked:

- Strictly ordered keys
- Minimum node occupancy and maximum capacity
- Valid leaf values and internal children
- Correct separator keys
- Non-overlapping child ranges
- Equal leaf depth
- Accurate subtree minimum and maximum keys
- Null references in inactive array slots

The minimum occupancy of non-root nodes is:

| Node type | Minimum active keys |
| :--- | :--- |
| Leaf | `splitThreshold / 2` |
| Internal | `(splitThreshold - 1) / 2` |

Both expressions use integer division.
An internal node has one more active child than active keys.
Root nodes follow different occupancy rules.

Reflection is used only in structural tests to inspect
the private root and storage arrays without extending
the public API solely for testing.

## Mutation testing

PIT checks whether the test suite detects changes
introduced into the implementation.

| Mutation status | Count |
| :--- | ---: |
| Killed | 194 |
| Survived | 4 |
| No coverage | 0 |
| **Total** | **198** |

Mutation coverage is 98.0%, with a test strength of 98.0%.

The remaining four mutants concern:

- Three null-metadata checks in `BTreeSearch.isOutsideRange()`.
- One initial list capacity calculation in `Node.snapshot()`.

Under valid tree states, these mutations appear to preserve
observable results, although some may affect pruning
or memory allocation.

All 31 mutations in the visualization package were killed.

No additional tests were introduced solely to achieve
100% mutation coverage.

## Running the tests

Requires Java 21.

```bash
./gradlew clean test
./gradlew pitest
```

JaCoCo reports are generated automatically after running
the tests.

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

## Reports

| Tool | Report |
| :--- | :--- |
| JUnit | `build/reports/tests/test/index.html` |
| JaCoCo | `build/reports/jacoco/test/html/index.html` |
| PIT | `build/reports/pitest/index.html` |

Reported JaCoCo metrics combine the `btree` and
`visualization` packages.

PIT targets both packages. Application and demonstration
classes are excluded from the reported metrics.

## Current limitations

- Automated integration tests for the municipality dataset are not yet implemented.
- Randomized testing uses a fixed seed and a bounded key space.
- Performance benchmarks and persistence testing remain outside the current scope.

## Continuous integration

GitHub Actions runs the build and automated test suite
on pushes to `main` and pull requests targeting `main`.

Mutation testing is performed locally during validation.
