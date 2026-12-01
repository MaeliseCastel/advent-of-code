# Advent of Code

My [Advent of Code](https://adventofcode.com/) solutions, written in Kotlin and built with Maven.

## Why a monorepo?

Each year used to live in its own repository:

- [advent-of-code-2024](https://github.com/MaeliseCastel/advent-of-code-2024)
- [advent-of-code-2025](https://github.com/MaeliseCastel/advent-of-code-2025)

I merged them into this single repository (with `git subtree`, so the full commit
history of both is preserved) so that the following years can reuse common code —
input parsing, grids/matrices, coordinates, directions… — instead of copy-pasting it
from one year to the next.

## Layout

A single Maven project (one `pom.xml`, no modules). Each year is a **bounded context**:
its own package and its own input folder, sharing the same build.

```
.
├── pom.xml
└── src
    ├── main
    │   ├── kotlin/maelise/castel/adventofcode
    │   │   ├── common/     # Shared code meant to be reused across years
    │   │   ├── year2024/   # Former advent-of-code-2024 repo
    │   │   └── year2025/   # Former advent-of-code-2025 repo
    │   └── resources
    │       ├── year2024/   # 2024 puzzle inputs
    │       └── year2025/   # 2025 puzzle inputs
    └── test/kotlin/maelise/castel/adventofcode
        └── year2025/
```

The solutions themselves are unchanged; only their package and input paths were
updated. `common/` is currently empty: good candidates to move there are
`year2025/utils/Utils.kt` (`readLines`, `Matrix`, `Range`, …) and
`year2024/Coordinates.kt` / `Direction.kt`.

## Building and running

Requires a JDK (17+) and Maven.

```bash
mvn package    # compile everything and run tests
mvn compile exec:java -Dexec.mainClass=maelise.castel.adventofcode.year2025.Day01Kt
mvn compile exec:java -Dexec.mainClass=maelise.castel.adventofcode.year2024.MainKt
```

## Adding a new year

1. Create the `maelise.castel.adventofcode.year20XX` package and a
   `src/main/resources/year20XX/` folder for the inputs.
2. Reuse anything from `maelise.castel.adventofcode.common`, and move code there
   when it becomes useful to more than one year.
