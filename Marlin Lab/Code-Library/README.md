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
11. Shape Builder — polygon boolean operations, curve flattening and contour reconstruction.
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

## Quality assurance

The separate `Tests/` suite is being delivered in four batches:
- Batch 1: Geometry, Shape Builder, Colors and Effects.
- Batch 2: Undo/Redo, Selection, Layers and Document Engine.
- Batch 3: Persistence, Export, Rendering and Interactions.
- Batch 4: Regression, Integration, Stress/Fuzz and Test Infrastructure.

## Technology contract
- Kotlin + Jetpack Compose Foundation/UI.
- No Material Design / Material 3 components, themes, tokens or patterns.
- Spatial UI dimensions use dp; text uses sp. Artwork geometry uses document units.
- Icons use Lucide through the shared injected registry.
- No new third-party runtime dependency was added in the four implementation batches.

## Integration warning
These are source modules intended to be copied into the host app after dependency and package review. The Code-Library directory is not yet a standalone Gradle project. Compile and test inside a dedicated Marlin integration branch before production use. No build or test success is claimed.

## Important capability boundaries
- Shape Builder currently handles polygonal boolean regions after curve flattening. Collinear overlaps, exact tangencies and difficult self-intersections still need robust planar arrangement improvements.
- Effects are modeled non-destructively; the current renderer does not yet render every effect type.
- Document persistence requires a host codec and atomic storage implementation; the library does not silently choose a file format.
- SVG export is an initial vector export path; gradients, masks, clipping, text and full effect/layer parity are not implemented. PNG/PDF require host adapters.
- Typography fit helpers require real host text measurement for accuracy.

## Research provenance
See REFERENCES-AND-LICENSES.md for pinned upstream commits, reviewed source areas, licensing decisions and adaptation notes.
