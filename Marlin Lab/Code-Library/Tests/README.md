# Tests

Portable host-integrated quality suite for the Marlin Code Library. This directory is source-only; the library is not a standalone Gradle project.

| Batch | Scope | Status |
|---|---|---|
| 1 | Geometry, Shape Builder, Colors, Effects | Authored; execution pending |
| 2 | Undo/Redo, Selection, Layers, Document Engine | Authored; execution pending |
| 3 | Persistence, Export, Rendering, Interactions | Authored; execution pending |
| 4 | Regression, Integration, Stress/Fuzz, Test Infrastructure | Authored; execution pending |

## Batch 1
- Geometry/Geometry2DTest.kt
- Shape-Builder/ShapeBuilderEngineTest.kt
- Colors/ColorEngineTest.kt
- Effects/EffectsEngineTest.kt

## Batch 2
- Undo-Redo/HistoryEngineTest.kt
- Selection/SelectionEngineTest.kt
- Layers/LayerStackTest.kt
- Document-Engine/DocumentEngineTest.kt

## Batch 3
- Persistence/DocumentPersistenceTest.kt — versioned envelope, key validation, integrity, cancellation and storage failures.
- Export/ExportEngineTest.kt — SVG structure, visibility, escaping, transparency and PNG/PDF adapter signatures.
- Rendering/VectorRendererModelTest.kt — scene ordering and model invariants; not pixel-rendering tests.
- Interactions/EditorInteractionsTest.kt — callback contracts and disabled modifier behavior; not real pointer-dispatch tests.

## Batch 4
- Regression/ShapeBuilderRegressionTest.kt — deterministic output, winding invariance for tested polygon cases, finite output and input immutability.
- Integration/EditorPipelineIntegrationTest.kt — document edit, history undo/redo, hit selection and inherited layer visibility.
- Stress/DeterministicShapeFuzzTest.kt — bounded rectangle cases with fixed random seeds and reproducible inputs.
- Infrastructure/TestFixtures.kt and TestTags.kt — shared deterministic model fixtures and stable classification labels.
- TESTING-GUIDE.md — source-set placement, execution order, reproducibility and limitations.

## Advanced Geometry — Group 1
- Advanced-Geometry/AdvancedGeometryTest.kt — boolean area and budget, curve splitting/flattening/closest-point, pen reducer, node editing and basic shape recognition. Authored; execution pending.

## Host setup
1. Include Code-Library sources in the host unit-test source graph.
2. Confirm Kotlin, Compose UI and test-runner versions.
3. Add Kotlin test and coroutine dependencies only after inspecting the host dependency catalog.
4. Persistence/export tests use runBlocking; kotlinx-coroutines must be on the test classpath.
5. Follow TESTING-GUIDE.md and run the host unit-test task. Authoring is not evidence of passing tests.

## Boundaries
- In-memory persistence fakes do not prove filesystem atomicity or crash durability.
- PNG/PDF signatures do not prove visual fidelity.
- Rendering model tests do not compare rendered pixels.
- Callback tests do not simulate Compose pointer dispatch, stylus pressure routing or multi-touch.
- Batch 4 fuzzing is deterministic and bounded, not exhaustive or a benchmark.
- Shape Builder remains a polygonal engine; coincident/tangent/collinear and complex self-intersecting cases are not certified.
- No Gradle files or Marlin app files are modified by this portable suite.
