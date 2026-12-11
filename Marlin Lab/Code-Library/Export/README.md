# Export

Export contracts for SVG, PNG and PDF.

- SVG is generated directly from the shared vector scene and supports rectangle, ellipse, line, polygon/polyline and path geometry.
- PNG delegates to a host raster adapter and validates the PNG file signature.
- PDF delegates to a host PDF adapter and validates the PDF header.
- Export adapters receive document-space bounds and must use the same effect/render pipeline as preview for visual parity.
- PNG scale presets are X1–X4.
- Results return bytes, MIME type and a suggested extension; file naming and Android share-sheet integration belong to the host.

Important current limits:
- SVG currently exports flat fill/stroke colors and object opacity. It does not yet preserve gradients, clipping, blend modes, filters, text objects, layer compositing or full color-management profiles.
- PNG/PDF are interfaces only until the host supplies render adapters.
- SVG decimal precision and output on very large technical artwork need dedicated regression tests.
- Effects not supported by the renderer must not be advertised as exported effects.

Treat SVG as a first vector export implementation, not a complete SVG 2 interchange implementation.
