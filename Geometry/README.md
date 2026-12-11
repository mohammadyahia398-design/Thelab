# Geometry

Renderer-neutral document-space geometry and vector path commands.

## Files
- `Geometry2D.kt`: finite 2D vectors, normalized rectangles, cubic Bézier evaluation/tangents/length approximation, point-to-segment and point-to-polyline distance, and vector path commands.

## Rules
- Geometry units are document units, never dp.
- Convert screen coordinates through the active viewport before calling these algorithms.
- Keep tolerance explicit and scale-aware.
- Cubic bounds use the control-point hull: conservative, not a tight mathematical extrema box.
- Boolean path operations, curve flattening, robust stroke outlines and spatial indexing are not implemented in this batch; they require separate algorithms and tests.
