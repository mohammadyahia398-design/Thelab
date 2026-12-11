# Pattern Engine

Bounded repeat-layout generation for reusable vector or raster pattern tiles.

- Grid, brick and mirrored repeat layouts.
- Independent horizontal/vertical spacing and brick offset.
- Viewport-limited instance enumeration with a hard instance budget.
- Returns placement metadata only; the host renderer owns clipping, tile content and seam handling.
