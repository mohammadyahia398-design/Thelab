# Toolbars

A horizontally scrollable contextual action strip. It emits semantic editor actions and does not mutate the document directly.

## Files
- `EditorToolbar.kt`: tool selection, undo/redo, and export actions.

## Visual and accessibility rules
- Lucide only, supplied through the shared `MarlinIconRegistry`.
- Every icon control has a 48dp interaction target.
- Active tool uses the accent container; inactive tools remain quiet.
- Horizontal scrolling prevents tool overflow on compact phones.
- Controls expose labels and selected/disabled semantics.
- Do not add Material 2/3 icons, components, sliders, themes, or defaults.

## Source-informed decisions
Responsive toolbar behavior was reviewed against EZCanvas. Its Material-based UI implementation was explicitly excluded; only general layout and interaction ideas informed this independent Compose surface. See `../REFERENCES-AND-LICENSES.md`.
