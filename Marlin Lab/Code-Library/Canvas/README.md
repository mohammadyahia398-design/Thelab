# Canvas

A document-space viewport foundation. It owns the camera transform and pan/zoom gesture handling. The host supplies document rendering, hit-testing, selection, history, and persistence.

## Files
- `CanvasViewport.kt`: reusable viewport state, coordinate conversion, focal-point zoom, pan, and Compose viewport surface.

## Coordinate contract
The camera maps document/world coordinates to screen coordinates:

`screen = document * scale + offset`

The inverse is:

`document = (screen - offset) / scale`

The point under a pinch focal point remains anchored during zoom. Camera state is transient session state; it must not be serialized into the artwork or included in document undo history.

## Source-informed decisions
The immutable viewport and focal-point zoom behavior were reviewed against DrawBox's Apache-2.0 viewport model. Gesture handling and the separation between transient pointer state and committed artwork were also reviewed against EZCanvas (MIT). The implementation here is adapted for Marlin's package and API. See `../REFERENCES-AND-LICENSES.md`.

## Host responsibilities
- Render the artwork in document coordinates inside the content slot.
- Convert pointer positions with `screenToDocument` before hit-testing.
- Keep document mutations in the command/history layer.
- Supply a stable `CanvasViewportState` instance for the editor session.
