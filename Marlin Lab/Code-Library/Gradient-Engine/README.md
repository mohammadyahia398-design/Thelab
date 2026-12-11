# Gradient Engine

Gradient authoring and sampling for linear, radial and sweep gradients.

- Ordered multi-stop gradients with strict endpoint validation.
- Clamp, repeat and mirror spread modes.
- sRGB, linear RGB and OKLab interpolation.
- Compose Brush conversion is provided as a renderer adapter; document data remains independent of a particular UI.
- OKLab output is gamut-clipped to sRGB when returned as Compose Color. Preserve higher-gamut document values in the Color Management layer.
