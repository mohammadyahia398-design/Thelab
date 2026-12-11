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
25. Shape Recognition — PCA-oriented line, rectangle, ellipse and polygon recognition from sampled strokes.

## Advanced Drawing — Group 2: Professional Design Systems
26. Gradient Engine — linear, radial and sweep gradients with spread modes and sRGB/linear-RGB/OKLab interpolation.
27. Color Management — sRGB, linear sRGB and Display-P3 transforms with explicit gamut policy and profile metadata.
28. Brush Engine — deterministic pressure/tilt-aware brush stamp generation with bounded spacing.
29. Pattern Engine — grid, brick and mirrored tile placement with viewport and instance budgets.
30. Effects Renderer — ordered effect-pass planning and backend dispatch with explicit partial/failure reporting.

## Quality assurance

The separate `Tests/` suite contains four authored batches plus Advanced Geometry regression coverage. A dedicated Kotlin/JVM validation project now compiles the selected geometry and design-system engines (including their Compose adapters) and runs regression tests without modifying the Marlin app.

## Technology contract
- Kotlin + Jetpack Compose Foundation/UI where UI is required.
- No Material Design / Material 3 components, themes, tokens or patterns.
- Spatial UI dimensions use dp; text uses sp. Artwork geometry uses document units.
- Icons use Lucide through the shared injected registry.
- Third-party source snapshots are isolated under `Third-Party/`, pinned to commits and accompanied by their licenses.

## Integration warning
This directory remains a portable source library, not an Android app. `Validation/Advanced-Geometry` is a separate Kotlin/JVM test harness for the pure geometry modules; GitHub Actions runs it independently. Compose-dependent modules and production rendering still require host-app integration.

## Important capability boundaries
- The original Shape Builder remains in place; Boolean Geometry is a new adapter and must be regression-compared before replacing it.
- Boolean Geometry uses floating-point coordinates; near-coincident edges and extreme coordinate scales require a dedicated test corpus.
- Path bounds remain flatten-based approximations. Cubic nearest-point search now uses adaptive subdivision, bounding-box pruning and constrained Newton refinement; it is numerically robust but not a formal exact-arithmetic proof.
- Pen Tool does not yet implement stylus pressure, snapping, auto-pan or close-on-first-anchor gestures.
- Node deletion can alter local curve geometry.
- Shape Recognition now fits rotated rectangles and ellipses using a principal-axis frame; confidence remains heuristic and needs real touch/stylus sample tuning.
- Effects, export and typography retain the limitations documented by their individual modules.

## Research provenance
See `REFERENCES-AND-LICENSES.md` for pinned upstream commits, reviewed source paths, licensing decisions and adaptation notes.
