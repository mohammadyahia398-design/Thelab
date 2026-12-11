# Colors

Color primitives for document fills, strokes, palettes and gradients.

- Hex parser supports RGB, ARGB, RRGGBB and AARRGGBB; alpha is first in 4/8 digit notation.
- HSL conversion supports hue/saturation/lightness controls.
- WCAG relative luminance and contrast helpers support accessible UI decisions.
- Gradient stops are sorted in 0..1 and must include both endpoints.
- Gradient sampling currently interpolates in sRGB channel space; perceptual OKLab/OKLCH interpolation is a future enhancement.

Do not conflate artwork colors with UI theme colors. Compose Color is not a complete ICC color-management pipeline; retain document profile metadata when color-managed import/export is implemented.
