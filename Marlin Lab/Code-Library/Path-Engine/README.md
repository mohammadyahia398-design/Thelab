# Path Engine

Renderer-neutral path algorithms for cubic splitting, adaptive flattening, bounds, approximate length and closest-point queries.

- Cubic nearest-point uses adaptive de Casteljau subdivision, control-bounds pruning and constrained Newton refinement across multiple candidate intervals.
- Line segments and closing edges are projected directly.
- Bounds and length remain flatten-based approximations; nearest-point is numerically refined, not exact symbolic arithmetic.
- Subdivision is depth-bounded to keep pathological curves from creating unbounded work.
