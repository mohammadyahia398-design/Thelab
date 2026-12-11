# Gradient Engine

Renderer-neutral gradient authoring and sampling for linear, radial and sweep gradients. Geometry uses document-space `GradientPoint` values; Compose offsets and brushes are created only at the rendering boundary.

- Ordered multi-stop gradients with strict endpoint validation.
- Clamp, repeat and mirror spread modes.
- sRGB, linear RGB and OKLab interpolation.
- Compose Brush conversion is provided as a renderer adapter; document data remains independent of a particular UI. Compose's built-in Brush uses its own interpolation behavior, while `GradientEngine.sample` honors the selected interpolation mode.
- Sweep gradients are inherently cyclic in Compose; their start angle is applied by rotating stop positions. Compose's sweep Brush does not expose linear/radial tile-mode controls.
- OKLab output is gamut-clipped to sRGB when returned as Compose Color. Preserve higher-gamut document values in the Color Management layer.
