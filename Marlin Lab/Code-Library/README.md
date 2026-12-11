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

Do not start batch 3 until the user explicitly says **"أتمم"**.

## Technology contract
- Kotlin + Jetpack Compose Foundation/UI.
- No Material Design / Material 3 components, themes, tokens or patterns.
- Spatial dimensions use dp; text uses sp.
- Icons use Lucide through the shared injected registry.
- No new third-party runtime dependency was added in these batches.

## Integration warning
These are source modules intended to be copied into the host app after dependency and package review. The Code-Library directory is not yet a standalone Gradle project. Compile and test inside a dedicated Marlin integration branch before production use.

## Research provenance
See [REFERENCES-AND-LICENSES.md](REFERENCES-AND-LICENSES.md) for pinned upstream commits, exact reviewed source areas, licensing decisions and adaptation notes.
