# Brush Engine

Deterministic pressure-aware stamp generation for raster-style and textured brush backends.

- Pointer samples carry pressure, tilt and monotonic event time.
- Spacing is derived from brush diameter and bounded to avoid zero-distance loops.
- Pressure can drive size and opacity; tilt can orient stamps.
- Stroke generation is bounded by a configurable stamp budget.
- The engine emits stamps, not pixels. Texture sampling, dab compositing, wet-media simulation and GPU batching belong to the rendering backend.
