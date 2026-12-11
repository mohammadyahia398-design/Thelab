# Test Strategy

## Goals
Catch regressions in geometry, document editing, persistence, export and interaction contracts with deterministic, reproducible tests. Distinguish unit-level model guarantees from platform integration and visual behavior.

## Test layers
- Unit tests: public APIs, in-memory data, deterministic fakes.
- Property-oriented checks: finite geometry, stable IDs, immutable updates, history restoration, valid layer ancestry, digest verification and deterministic export.
- Integration tests: real atomic file writes, Compose pointer dispatch, pixel rendering, PDF generation and end-to-end save/export.
- Stress/fuzz: Batch 4, fixed seeds in CI and persisted regression fixtures.

## Shape Builder priority
Test boolean operations, nested/disjoint/crossing operands, holes, winding, degeneracies, curve flattening, deterministic reconstruction and numeric tolerances. Collinear overlaps, exact tangencies and complex self-intersections remain known-risk cases until robust planar-arrangement handling is verified.

## Persistence
Test envelope round trips, unsafe keys, schema/envelope versions, malformed lengths, truncation, trailing bytes, digest mismatch, payload limits and cancellation propagation. In-memory fakes do not prove atomic filesystem replacement or crash recovery.

## Export
Validate SVG dimensions, escaping, visibility filtering and transparency. PNG/PDF are adapter-backed; signatures establish file identification only, not visual correctness. Unsupported SVG features remain documented until implemented.

## Rendering
Unit tests cover scene/model invariants. Pixel correctness requires host Compose rendering tests or golden-image comparisons.

## Interactions
Unit tests cover callback data contracts and disabled behavior. Real tap/drag/cancel dispatch, pointer consumption, stylus routing and multi-pointer conflicts require Compose UI/instrumented tests.

## Execution status
Batches 1–3 are authored and statically reviewed only. They have not been run in a Gradle host project. No test pass or build pass is claimed.
