# Testing Guide

## Scope and source-set placement
This is a portable source-only suite, not a Gradle module. Keep these files in the host application's local unit-test source set (or a dedicated test source set) and include the Code-Library production sources required by each test. Do not copy test helpers into production source sets.

## Dependencies
Confirm the host Kotlin, Compose UI/runtime and test-runner versions first. Existing tests use `kotlin.test`; persistence tests also use `kotlinx-coroutines`. Do not add or upgrade dependencies blindly. No Android instrumentation runner is required for the pure model tests in this directory.

## Recommended execution order
1. Compile production Code-Library sources.
2. Run unit tests for Geometry, Colors, Effects, Selection, Layers, Document Engine and Undo/Redo.
3. Run Shape Builder regression tests.
4. Run Integration tests.
5. Run deterministic stress/fuzz tests separately with a bounded CI time budget.
6. Run host-only Compose rendering/pointer tests and filesystem/export adapter tests when those adapters exist.

## Reproducibility
- Fuzz tests must use explicit fixed seeds and bounded operand/segment counts.
- Include the failing seed and operation in failure messages.
- Never use wall-clock time, network access or external files as a test input.
- Promote every discovered defect to a named regression test before changing the implementation.
- Keep fixtures immutable and local to each test.

## Test classification
Use `TestTags` string constants as stable labels in test names, reports or host-runner configuration. They are labels only; they do not create JUnit tags or configure Gradle automatically.

## Coverage boundaries
- Shape Builder tests exercise the current polygonal engine; they do not certify robust exact boolean geometry for coincident, tangent, collinear-overlap or self-intersecting inputs.
- Integration tests exercise document/history/selection/layer model contracts. They do not launch an Android Activity or verify a rendered frame.
- Stress tests are bounded deterministic samples, not exhaustive fuzzing or a performance benchmark.
- Filesystem atomicity, crash recovery, PDF/PNG visual fidelity, Compose pointer dispatch and pixel-golden rendering require host adapters or instrumented tests.
- Test authoring and static review are not evidence that the suite compiles or passes.

## Failure handling
When a test fails, preserve its seed/input as a regression fixture. Determine whether the defect is in the test, documented contract or implementation before changing source. Do not weaken assertions merely to obtain a green run.
