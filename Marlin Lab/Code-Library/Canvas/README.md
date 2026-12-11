# Canvas

A document-space viewport foundation. It owns pan/zoom gestures and a rendering slot, while the host supplies the document renderer and persists the document elsewhere.

## Files
- `CanvasViewport.kt`: pointer gesture handling, transform state, and a render-content slot.

## Coordinate model
The content slot is drawn in document coordinates. The viewport applies translation and scale in one graphics layer. Keep hit-testing and snapping in document coordinates in the future geometry/interaction modules.
