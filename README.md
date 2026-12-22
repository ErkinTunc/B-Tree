# B-Tree Indexing Engine in Java

[![Java CI](https://github.com/ErkinTunc/B-Tree/actions/workflows/gradle.yml/badge.svg)](https://github.com/ErkinTunc/B-Tree/actions/workflows/gradle.yml)

**An in-memory Java index for 34,980 French municipality records, supporting exact, range and case- and accent-insensitive prefix searches.**

Originally developed for an Advanced Databases course and extended with configurable node capacity, encapsulated node storage, immutable snapshots, structural validation and mutation testing.

## See it in action

<p align="center">
  <a href="docs/imgs/demos/communes-demo.png">
    <img src="docs/imgs/demos/communes-demo.png" alt="B-Tree search demo on 34,980 French municipalities" width="280">
  </a>
</p>

<p align="center"><em>Exact lookup and prefix search on 34,980 municipality records. Click to enlarge.</em></p>

```bash
./gradlew run --args="communes"
```

<details>
<summary><strong>See B-Tree insertion and node splitting</strong></summary>

<p align="center">
  <a href="docs/imgs/demos/tree-insertion.png">
    <img src="docs/imgs/demos/tree-insertion.png" alt="B-Tree insertion and node splitting demo" width="280">
  </a>
</p>

</details>

```bash
./gradlew run --args="simple"
```

## Test results

<div align="center">

| Metric                                |   Result    |
| :------------------------------------ | :---------: |
| Automated tests                       | 100 passing |
| Randomized operations against TreeMap |   50,000    |
| Line coverage (btree + visualization) |    99.2%    |
| Branch coverage (btree + visualization) |  97.4%    |
| Mutation coverage (PIT)               |    98.0%    |

[Testing methodology](docs/testing.md)

</div>



## Engineering highlights

- **Range search correctness:** Fixed stale range metadata that caused valid records to be skipped.
- **Duplicate-key handling:** Fixed key replacement across node splits.
- **Normalized prefix search:** Supported case- and accent-insensitive matching without incorrect subtree pruning.
- **Configurable capacity:** Removed global mutable state, allowing trees with different node capacities to coexist.
- **Node encapsulation:** Protected node storage and centralized insertion and split operations to preserve structural invariants.
- **Memory management:** Cleared unused references after node splits.
- **Separation of responsibilities:** Introduced immutable snapshots, allowing visualization without exposing mutable nodes.
- **API consistency:** Introduced `rangeSearch()` while preserving backward compatibility.

[Regression tests](src/test/java/btree/BTreeRegressionTest.java) ·
[Design decisions](docs/design-decisions.md)

## Run and test

Requires Java 21.

```bash
./gradlew run --args="communes"
./gradlew run --args="simple"

./gradlew test
./gradlew jacocoTestReport
./gradlew pitest
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

**Current scope:** Educational in-memory index with string keys and values. Linked-leaf traversal, benchmarks and disk persistence are **planned, not implemented**.

[Architecture](docs/architecture.md) · [Testing](docs/testing.md) · [Roadmap](docs/roadmap.md)

**Stack:** `Java` · `Gradle` · `JUnit 5` · `JaCoCo` · `PIT` · `GitHub Actions`

---

## B+ Tree Structure (Planned)

<p align="center">
  <a href="docs/imgs/B%2BTree_Lookup_and%20_Range_Scan_Diagram-2.png">
    <img
      src="docs/imgs/B%2BTree_Lookup_and%20_Range_Scan_Diagram-2.png"
      alt="B+ Tree structure showing point lookup and range scan"
      width="420"
    />
  </a>
</p>

<p align="center">
  <em>Conceptual illustration of B+ Tree structure, point lookup, and range scan.</em>
</p>
