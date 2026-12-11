# Color Management

Document-color primitives for sRGB, linear sRGB and Display-P3 conversion.

- Explicit profile metadata is separate from UI theme colors.
- Conversion uses linear-light XYZ matrices and sRGB transfer functions.
- Extended-range RGB values are retained when requested; clipping is an explicit policy.
- This is not an ICC engine: embedded ICC profile parsing, LUT profiles, CMYK, spot colors and soft-proof simulation remain host integration work. Do not claim arbitrary ICC compatibility.
