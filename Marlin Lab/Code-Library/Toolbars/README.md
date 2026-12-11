# Toolbars

A compact, contextual action strip. It emits semantic editor actions and does not directly edit the document. The host controls enabled state and maps icons through the shared Lucide registry.

## Files
- `EditorToolbar.kt`: tool selection and history/export action strip.

## Visual rules
- Use a single consistent icon size and stroke family from Lucide.
- Keep touch targets at least 48dp.
- Active tool uses the accent surface; inactive tools remain quiet.
- Do not put text labels under every tool on compact widths; provide accessible descriptions in the host icon button implementation.
