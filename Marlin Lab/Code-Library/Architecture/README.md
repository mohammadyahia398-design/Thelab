# Architecture

Shared contracts for the editor experience. This layer defines immutable state and typed user intents; it does not implement persistence, rendering, or screen composition.

## Files
- `EditorContracts.kt`: document summary, selection summary, tool identity, viewport snapshot, and semantic editor actions.

## Rules
- Keep contracts UI-toolkit-light where possible.
- Use stable IDs, never list positions, for document objects.
- Keep viewport state transient.
- Add new actions here only when more than one feature needs the same semantic contract.
