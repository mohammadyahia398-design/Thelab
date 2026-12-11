# Rendering

A small renderer-neutral scene model plus a Jetpack Compose Canvas renderer.

## Files
- `VectorRenderer.kt`: vector scene, rectangle/ellipse/line/polygon/path primitives, fill/stroke/opacity, and a Compose Canvas host.

## Coordinate and ownership contract
- All geometry is expressed in document coordinates.
- The camera transform is owned by `CanvasViewport`; do not apply a second camera transform here.
- The layer compositor decides visibility, order, opacity and blend mode before producing a `VectorScene`.
- The document model owns IDs and persisted object properties.
- This first renderer is a deterministic 2D primitive renderer, not a complete SVG engine or GPU compositor.

## Source research
The separation of document objects, renderer, and UI was reviewed against the Apache-2.0 photoEditor core architecture. Path command representation and contour-oriented rendering were informed by Pathway (Apache-2.0). No full upstream file was copied into this module. See `../REFERENCES-AND-LICENSES.md`.
