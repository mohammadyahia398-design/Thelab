# Architecture

Shared contracts for the editor experience. The current foundation follows a small MVI-style boundary: immutable UI state, typed intents, and a pure reducer. The host owns dispatch, persistence, document commands, and side effects.

## Files
- `EditorContracts.kt`: document summary, selection summary, editor tool, viewport snapshot, UI state, typed intents/actions, and pure state reducer.

## Source-informed decisions
The state/intent/reducer boundary and immutable update discipline were reviewed against DrawBox's Apache-2.0 MVI implementation. The Marlin contract is independently shaped for this app; it is not a vendored DrawBox module. See `../REFERENCES-AND-LICENSES.md`.

## Rules
- Keep contracts independent of Studio, Canvas, and Toolbar UI.
- Use stable IDs, never list positions, for document objects.
- Keep viewport state transient and out of document persistence/history.
- UI emits intent/action; it does not directly mutate the document.
- Add shared contracts only when more than one feature needs them.
