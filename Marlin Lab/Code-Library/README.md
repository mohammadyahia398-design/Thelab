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

## Technology contract
- Kotlin + Jetpack Compose Foundation/UI.
- No Material Design / Material 3 components, themes, tokens or patterns.
- Spatial UI dimensions use dp; text uses sp. Artwork geometry uses document units.
- Icons use Lucide through the shared injected registry.
- No new third-party runtime dependency was added in these batches.

## Integration warning
These are source modules intended to be copied into the host app after dependency and package review. The Code-Library directory is not yet a standalone Gradle project. Compile and test inside a dedicated Marlin integration branch before production use. No build success is claimed.

## Important capability boundaries
- Shape Builder currently handles polygonal boolean regions after curve flattening. Collinear overlaps, exact tangencies, and difficult self-intersections still need a robust planar half-edge / sweep-line implementation.
- Effects are modeled non-destructively; the current renderer does not yet render every effect type. Check each module's capability notes.
- Typography fit helpers require real host text measurement for accurate results.

## Next
Batch 4: Document Engine, Persistence, Export, Components and Utilities. The separate Tests module remains a cross-cutting quality gate.

## Research provenance
See REFERENCES-AND-LICENSES.md for pinned upstream commits, reviewed source areas, licensing decisions and adaptation notes.
