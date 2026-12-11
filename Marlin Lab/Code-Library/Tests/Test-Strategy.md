# Test Strategy

## Goals
Catch regressions in geometry, document editing, persistence, export and interaction contracts with deterministic, reproducible tests. Distinguish unit-level model guarantees from platform integration and visual behavior.

## Test layers
- Unit tests: public APIs, in-memory data, deterministic fakes.
- Property-oriented checks: finite geometry, stable IDs, immutable updates, history restoration, valid layer ancestry, digest verification and deterministic export.
- Regression tests: preserve a minimal named case for every fixed defect; compare repeated outputs where deterministic behavior is part of the contract.
- Integration tests: compose existing model contracts across document edits, history, selection and layer visibility. Real atomic file writes, Compose pointer dispatch, pixel rendering, PDF generation and end-to-end save/export remain host integration work.
- Stress/fuzz: fixed seeds, bounded geometry sizes, finite-output checks and persisted failing fixtures.

## Shape Builder priority
Test boolean operations, nested/disjoint/crossing operands, holes, winding, degeneracies, curve flattening, deterministic reconstruction and numeric tolerances. Batch 4 adds deterministic winding and repeatability regressions plus bounded seeded rectangle inputs. Collinear overlaps, exact tangencies and complex self-intersections remain known-risk cases until robust planar-arrangement handling is verified. Passing these authored cases would not establish a general-purpose exact boolean engine.

## Persistence
Test envelope round trips, unsafe keys, schema/envelope versions, malformed lengths, truncation, trailing bytes, digest mismatch, payload limits and cancellation propagation. In-memory fakes do not prove atomic filesystem replacement or crash recovery.

## Export
Validate SVG dimensions, escaping, visibility filtering and transparency. PNG/PDF are adapter-backed; signatures establish file identification only, not visual correctness. Unsupported SVG features remain documented until implemented.

## Rendering
Unit tests cover scene/model invariants. Pixel correctness requires host Compose rendering tests or golden-image comparisons.

## Interactions
Unit tests cover callback data contracts and disabled behavior. Real tap/drag/cancel dispatch, pointer consumption, stylus routing and multi-pointer conflicts require Compose UI/instrumented tests.

## Deterministic stress policy
- Use explicit seeds and bounded operand/segment counts.
- Include seed and operation context in failure messages.
- Avoid wall-clock, network and external-file inputs.
- Promote every discovered defect to a fixed regression fixture.
- Do not describe bounded seeded tests as exhaustive fuzzing or performance benchmarks.

## Execution status
Batches 1–4 are authored and statically reviewed only. They have not been run in a Gradle host project. No test pass or build pass is claimed.
