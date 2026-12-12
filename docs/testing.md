
# Testing Strategy

The test suite protects search correctness, tree structure and existing behavior during refactoring.

## Test results

| Metric | Result |
| :--- | :---: |
| Automated tests | 65/65 passing |
| Randomized operations | 50,000 |
| Line coverage (btree package) | 98.6% |
| Branch coverage (btree package) | 97.2% |
| Mutation coverage (PIT) | 97.7% |
| Test strength (PIT) | 98.3% |

## Test suite

All tests use JUnit 5 and are located in `src/test/java/btree`.

| Test class | Tests | Responsibility |
| :--- | ---: | :--- |
| BTreeInsertionTest | 8 | Insertion, node splitting and key replacement |
| BTreeSearchTest | 9 | Exact, range and prefix searches |
| BTreeRegressionTest | 6 | Known bugs and invalid inputs |
| BTreeConfigurationTest | 11 | Capacity validation and instance independence |
| BTreeInvariantTest | 10 | Structural correctness |
| BTreeRandomizedTest | 5 | Comparison against TreeMap |
| NodeTest | 9 | Node validation and boundary conditions |
| BTreePrinterTest | 4 | ASCII tree representation |
| BTreeToStringTest | 3 | String representation |
| **Total** | **65** | |

The counts include parameterized test invocations.

## Regression testing

Two important bugs are covered by dedicated regression tests:

- Duplicate keys were not always replaced correctly across node splits.
- Stale `minKey` and `maxKey` metadata caused valid records to be skipped during range searches.

These tests remain in the suite to prevent the same bugs from returning during refactoring.

## Randomized testing

The implementation is compared against Java's `TreeMap` as a reference.

- Fixed random seed: `42`
- 10,000 operations per configuration
- Split thresholds: `3`, `4`, `5`, `16`, `128`
- Total: 50,000 randomized operations

The workload includes insertions, value replacements, exact lookups and inclusive range queries.

Results are compared with `TreeMap` throughout the workload. All possible keys and the complete range are checked again at the end.

The fixed seed makes failures reproducible.

## Structural invariants

Behavioral tests alone cannot guarantee a valid tree structure.

Structural tests insert 1,000 shuffled keys for each of the five configurations and verify the tree after every insertion.

The following invariants are checked:

- Strictly ordered keys
- Minimum node occupancy and maximum capacity
- Valid leaf values and internal children
- Correct separator keys
- Non-overlapping child ranges
- Equal leaf depth
- Accurate subtree minimum and maximum keys

The private root is accessed through reflection without extending the public API solely for testing.

## Mutation testing

PIT checks whether the test suite detects changes introduced into the implementation.

| Mutation status | Count |
| :--- | ---: |
| Killed | 169 |
| Survived | 3 |
| No coverage | 1 |
| **Total** | **173** |

Mutation coverage is 97.7%, with a test strength of 98.3%.

The three surviving mutants concern null range metadata in `BTreeSearch.isOutsideRange()`.

Under valid tree states, these mutations appear to preserve observable search results, although some may affect pruning performance.

The uncovered mutant belongs to the unused private `SplitResult.toString()` method.

No additional tests were introduced solely to achieve 100% coverage.

## Running the tests

Requires Java 21.

```bash
./gradlew clean test
./gradlew pitest
```

JaCoCo coverage reports are generated automatically after running the tests.

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

## Reports

| Tool | Report |
| :--- | :--- |
| JUnit | `build/reports/tests/test/index.html` |
| JaCoCo | `build/reports/jacoco/test/html/index.html` |
| PIT | `build/reports/pitest/index.html` |

JaCoCo metrics refer to the `btree` package. PIT targets the same package, excluding application and demonstration classes.

## Current limitations

- Automated integration tests for the municipality dataset are not yet implemented.
- Randomized testing uses a fixed seed and a bounded key space.
- Performance benchmarks and persistence testing remain outside the current scope.

## Continuous integration

GitHub Actions runs the automated test suite on pushes to `main` and pull requests targeting `main`.

The full test suite is also run locally after each meaningful refactoring step.
