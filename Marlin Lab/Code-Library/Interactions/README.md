# Interactions

Pointer input adapters for tool-level gestures.

## Files
- `EditorInteractions.kt`: tap and drag callbacks with pointer position, previous position, pressure and pointer type.

## Ownership
- `CanvasViewport` owns camera pan/zoom.
- This module forwards tool-level tap/drag input.
- Selection decides what a hit means.
- Document commands commit mutations; pointer movement alone must not create dozens of undo entries.
- Drawing tools should accumulate preview samples and commit one stroke on drag end.

## Source research
The pointer-input boundaries and distinction between transient gesture data and committed document state were reviewed against photoEditor (Apache-2.0) and Compose-Drawing-App (MIT). UI controls from upstream projects are not reused.
