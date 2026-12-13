# RapidResponse | COSC 2336

Planned GitHub repository: [Daniel72627/CS3_PLO](https://github.com/Daniel72627/CS3_PLO). Create this private repository and share it with the instructor before submitting. This is the planned URL. The repository has not been created or connected.

A Java 17 dispatch simulation using a binary heap, a hash table with separate chaining, and an graph stored as adjacency lists. The core structures are implemented without the priority queue or map classes provided by Java.

## Build, test and run

Install JDK 17+ and Maven 3.9+. From the project root:

```sh
mvn clean verify
java -cp target/classes Dispatch
java -cp target/classes Benchmark
```

To use different data files, run `java -cp target/classes Dispatch data/calls_small.csv data/units.csv data/roads.csv 500`. The default node count is 500. Node IDs must be between zero and one less than the node count. Invalid rows are skipped and their row numbers are printed. Missing files and invalid headers produce a readable message. For missing units, `find` returns null and `updateStatus` and `remove` return false. The dispatcher explicitly reports an unexpected unknown ID. If no available unit can reach a call, the output says so rather than assigning a busy unit.

## Structure choices

- `CallQueue`: a custom binary heap prioritizes higher severity, then earlier arrival, then insertion order. Insert and pop are O(log n), with amortized storage growth on insertion, and peek is O(1).
- `UnitTable`: String.hashCode() (polynomial multiplier 31), floorMod to select the bucket, and a linked chain per bucket for collisions. Capacity doubles above a 0.75 load factor. Lookup, update and deletion take expected O(1) time. Insertion takes expected amortized O(1) time. A chain with many collisions can take O(n).
- `RoadNetwork`: weighted directed adjacency lists, storing both directions only when travel is allowed in both directions. Dijkstra uses the same custom heap with distance as the priority. A reversed adjacency list allows one search per incident instead of one search per unit. When computed distances are equal, the unit with the first ID in lexicographic order is selected. The simulation does not specify when units become available again, so assigned units remain en route.

## Verification and reports

27 JUnit 5 tests are in `src/test/java`. Maven is configured to run them and generate JaCoCo coverage at `target/site/jacoco/index.html`. SpotBugs checks findings with high priority during the verify phase. Run `mvn spotbugs:spotbugs` to generate the XML report at `target/spotbugsXml.xml`, and `mvn spotbugs:gui` to inspect findings if needed. Run `bash scripts/collect-reports.sh` to build and automatically copy the actual reports, logs, and coverage summary into `reports/maven/` for submission. The optional GitHub Actions workflow runs Maven and the local output comparison on pushes and pull requests, uploads the reports as artifacts, and runs the official comparison when both instructor files are present.

The development environment used to prepare this draft had JDK 21, but no Maven or network access to download Maven dependencies. `javac --release 17 -Xlint:all -Werror` compiled all production classes without warnings. All 27 test methods passed using a temporary local assertion runner (not an official JUnit execution). No JaCoCo percentage or SpotBugs result is claimed. Full dispatch output was independently checked for priority order, nearest available units, route legality and travel time. See `reports/full_verification.txt`.

`data/local_check/` contains a separate example checked by hand. Its output matches exactly. To reproduce without Maven (requires JDK 17+ and Bash):

```sh
bash scripts/verify-dispatch.sh local
```

The instructor's `calls_small.csv` and `expected_output.txt` were not supplied. Download both from the course site, put them in `data/` with exactly those names, and run:

```sh
bash scripts/verify-dispatch.sh official
```

This compiles the source, runs Dispatch, and saves the output, unified diff, error log, and pass/fail status under `reports/`. An empty diff is a successful comparison only if the status says PASSED. If the expected output differs, explain each difference in the reflection rather than changing the expected file. This assumes the official small dataset uses the supplied units and roads and 500 nodes. Check the instructor's instructions if other files are supplied. The local example is not a substitute for the official comparison.

`reports/benchmark.csv` and `reports/benchmark.png` contain real timing results from 1,000 successful lookup queries per run, three warmups, five measured runs and the median for each size. The graph uses logarithmic axes so both implementations are visible.

## Debugging and revision

A trace using the Java debugger (`jdb`) showed that a returned route exposed a mutable path. At a breakpoint in `tools/RouteDebug.java`, the path was `[0, 1]`. Clearing the returned list left the path empty but the travel time remained 1.0. The fix is `List.copyOf(path)` in the Route constructor. Repeating the trace rejected mutation and preserved the original route. See `reports/debugger_trace.txt` and the regression test `routePathCannotBeModified`. The hash table resize was also revised to move existing nodes directly without duplicate searches.

To reproduce the corrected case in IntelliJ, open `tools/RouteDebug.java` (or temporarily copy it into `src/main/java`), set a breakpoint on the `try` statement, debug the main method, inspect `route.path()` and `route.minutes()`, and step over the attempted clear. Record your own observations here. The debugger trace is included as evidence. The separate IDE exercise still needs to be completed.

A seeded routing timing test with 1,000 queries with 200 warmups measured a median of 0.145 ms, p95 of 0.298 ms, and maximum of 3.861 ms. Reproduce with `javac --release 17 -cp target/classes -d target/classes tools/RoutingAudit.java` followed by `java -cp target/classes RoutingAudit`. These timings depend on the machine.

## Git workflow (to complete personally)

Create the private repository `CS3_PLO` from the course starter under `Daniel72627`, and share it with the instructor. Clone the repository and copy the relevant project files into it, preserving starter files as needed:

```sh
git clone https://github.com/Daniel72627/CS3_PLO.git
cd CS3_PLO
git remote -v
```

The clone command will work only after the repository is created and you have access. Work through the three features on `feature/triage`, `feature/units`, and `feature/routing`. Make meaningful commits as you review, implement or revise each feature and its tests. Open and merge a pull request for each feature. Commit the build, integration and reports as separate genuine milestones. The lab requires at least eight meaningful commits across two weeks. No commit history is included. Record Part A feedback and changes in the reflection after actually receiving feedback.
