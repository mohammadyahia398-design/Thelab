# Tests

A host-integrated quality suite for the Marlin Code Library.

This directory is intentionally source-only. The Code-Library is not a standalone Gradle project, so these tests must be copied or included in a dedicated host test source set after the host project's Kotlin test setup is verified.

## Batch map

| Batch | Scope | Status |
|---|---|---|
| 1 | Geometry, Shape Builder, Colors, Effects | Authored; execution pending |
| 2 | Undo/Redo, Selection, Layers, Document Engine | Delivered; execution pending |
| 3 | Persistence, Export, Rendering, Interactions | Planned |
| 4 | Regression, Integration, Stress/Fuzz, Test Infrastructure | Planned |

## Batch 1 contents

- `Geometry/Geometry2DTest.kt` — finite geometry contracts, bounds, Bézier evaluation, distances and path validation.
- `Shape-Builder/ShapeBuilderEngineTest.kt` — boolean operations, empty/disjoint/contained cases, curve flattening, complexity limits and contour validity.
- `Colors/ColorEngineTest.kt` — hex parsing/formatting, HSL conversion, WCAG contrast and gradient sampling.
- `Effects/EffectsEngineTest.kt` — parameter validation, immutable stack behavior, opacity and renderer capability truthfulness.

## Batch 2 contents

- `Undo-Redo/HistoryEngineTest.kt` — execute/undo/redo, redo invalidation, command merging, bounded history, composite commands and saved-state tracking.
- `Selection/SelectionEngineTest.kt` — topmost hit testing, tolerance, marquee selection, selection modes and resize handles.
- `Layers/LayerStackTest.kt` — hierarchy validation, inherited visibility/locking, render order, reparenting, subtree removal and immutable updates.
- `Document-Engine/DocumentEngineTest.kt` — object edits, stable IDs, timestamps, revisions, canvas changes and document validation.

## Test conventions

- Tests assert observable public contracts, not private implementation details.
- Floating-point results use explicit tolerances where calculations are approximate.
- Geometry fixtures are deterministic and document-space based.
- Shape Builder tests must preserve source operands; a failed or empty reconstruction must never be treated as permission to delete originals.
- A modeled effect is not considered rendered unless the renderer capability reports support.
- Color tests assume Compose's standard sRGB `Color` channel representation; they do not claim ICC-profile color management.
- Tests must be checked against the current source API; a test that assumes a nonexistent behavior is a defect in the test suite.

## Host setup

Before running:
1. Place these files in the host app's local unit-test source set while preserving package names.
2. Confirm the host Kotlin plugin and test runner versions.
3. Ensure the host test source set can see the Code-Library source files and Compose UI dependency used by Colors/Effects/Document Engine.
4. Add the host-appropriate Kotlin test adapter (for example, `testImplementation(kotlin("test"))`) only after checking the app's existing dependency catalog and test runner.
5. Run the selected unit-test task and inspect failures; do not treat source creation or static review as a passing test run.

No Gradle files or Marlin application files are modified by this portable library batch.
