# Selection

UI-independent hit testing, marquee selection and selection-handle geometry.

## Files
- `SelectionEngine.kt`: stable-ID selection state, replace/add/toggle/subtract modes, topmost hit testing, marquee selection and eight resize/rotation anchor positions.

## Rules
- Candidate bounds and pointer positions must use the same document coordinate space.
- Supply a tolerance converted from screen dp/px into document units using the current viewport scale.
- Sort by z-index so the topmost visible candidate receives the hit.
- Locked objects can remain selectable; edit permission is checked separately by the layer/document command layer.
- Do not use list positions as object identity.
