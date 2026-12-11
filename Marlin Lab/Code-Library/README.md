# Marlin Code Library

A portable Kotlin/Jetpack Compose source library for Marlin, maintained in Thelab and separate from the Marlin application repository.

## Delivered batches

### Batch 1
1. Architecture — editor contracts, immutable state and reducer.
2. Core — visual tokens and Lucide registry.
3. Studio — adaptive project gallery.
4. Canvas — document viewport, pan/zoom and coordinate mapping.
5. Toolbars — contextual toolbar actions.

### Batch 2
6. Rendering — vector scene model and Compose Canvas renderer.
7. Interactions — pointer input adapters for tap/drag.
8. Selection — hit testing, marquee, selection modes and handles.
9. Layers — nested immutable layer hierarchy and render ordering.
10. Geometry — 2D math, rectangles, Bézier curves, distance functions and vector path commands.

### Batch 3
11. Shape Builder — initial polygon boolean operations and curve flattening.
12. Typography — editable text style contracts, text frames and fit helpers.
13. Colors — hex/HSL conversion, WCAG contrast and gradient sampling.
14. Effects — non-destructive effect stack and explicit renderer capability reporting.
15. Undo/Redo — immutable commands, bounded history, coalescing and composite transactions.

### Batch 4
16. Document Engine — immutable document aggregate, typed edits and validation.
17. Persistence — storage adapter contract, versioned envelope, payload limits and SHA-256 integrity checks.
18. Export — SVG writer plus PNG/PDF adapter contracts and output signature checks.
19. Components — Foundation/UI editor controls with injected Lucide vectors and no Material UI.
20. Utilities — document IDs, safe file stems, fit calculations, pixel limits and explicit unit conversions.

## Advanced Geometry — Group 1
21. Boolean Geometry — adapter backed by a vendored MIT sweep-line polygon boolean implementation.
22. Path Engine — cubic splitting, adaptive flattening, bounds, approximate length and nearest-point queries.
23. Pen Tool — deterministic anchor/handle creation reducer.
24. Node Editor — immutable anchor and handle editing, smoothness modes, cubic segment splitting and node deletion.
25. Shape Recognition — heuristic line, rectangle, ellipse and polygon recognition from sampled strokes.

## Quality assurance

The separate `Tests/` suite contains four authored batches: core unit tests, subsystem tests, persistence/export/rendering/interaction tests, and regression/integration/stress tests. Execution remains pending until the host app supplies a compatible Gradle source set and dependencies.

## Technology contract
- Kotlin + Jetpack Compose Foundation/UI where UI is required.
- No Material Design / Material 3 components, themes, tokens or patterns.
- Spatial UI dimensions use dp; text uses sp. Artwork geometry uses document units.
- Icons use Lucide through the shared injected registry.
- Third-party source snapshots are isolated under `Third-Party/`, pinned to commits and accompanied by their licenses.

## Integration warning
This directory is a portable source library, not a standalone Gradle project. The new Advanced Geometry engines and vendored PolyBool source have not been compiled or executed in the host app. Integrate and validate them in a dedicated Marlin integration branch before production use. No build or test success is claimed.

## Important capability boundaries
- The original Shape Builder remains in place; Boolean Geometry is a new adapter and must be regression-compared before replacing it.
- Boolean Geometry uses floating-point coordinates; near-coincident edges and extreme coordinate scales require a dedicated test corpus.
- Path bounds are flatten-based approximations, and cubic nearest-point queries are sampled/refined approximations; line and closing segments are evaluated directly.
- Pen Tool does not yet implement stylus pressure, snapping, auto-pan or close-on-first-anchor gestures.
- Node deletion can alter local curve geometry.
- Shape Recognition is heuristic, currently fits axis-aligned ellipses/rectangles, and must be tuned with real touch/stylus samples; rotated-shape fitting remains future work.
- Effects, export and typography retain the limitations documented by their individual modules.

## Research provenance
See `REFERENCES-AND-LICENSES.md` for pinned upstream commits, reviewed source paths, licensing decisions and adaptation notes.
