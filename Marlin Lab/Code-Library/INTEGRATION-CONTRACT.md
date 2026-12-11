# Integration Contract

## Module boundaries

- Architecture owns shared immutable contracts and pure reducers.
- Core owns visual tokens and the Lucide icon registry contract; it must not own screen state.
- Studio composes project browsing surfaces and receives data/callbacks from its host.
- Canvas owns transient viewport transforms and pointer navigation; it does not own document history or persistence.
- Toolbars emit typed semantic actions; they do not mutate the document directly.
- Geometry owns renderer-neutral document-space math and path primitives.
- Rendering turns document geometry into pixels; it does not own document mutation.
- Selection computes candidates and selection state; it does not directly edit geometry.
- Layers owns hierarchy, visibility, locking and render order.
- Shape-Builder computes new contours from immutable operands; it never mutates or deletes source artwork.
- Boolean-Geometry owns polygon boolean calculations through an isolated adapter and vendored MIT implementation; it must not mutate source artwork.
- Path-Engine owns renderer-neutral path subdivision, flattening and geometric queries.
- Pen-Tool owns a deterministic drawing-session reducer and anchor model; pointer routing and document commands stay in the host.
- Node-Editor owns immutable path-node operations; selection, snapping and history remain host concerns.
- Shape-Recognition proposes geometry corrections; it must not replace artwork without a reversible command.
- Typography owns editable text metadata and fit contracts; the host supplies actual paragraph measurement.
- Colors owns document color math and gradient data; UI theme colors remain separate.
- Effects owns non-destructive effect descriptors; renderer capability must be checked before claiming preview/export support.
- Undo-Redo owns command history and snapshot transitions; commands must not depend on UI objects.
- Document-Engine owns document snapshots and typed edits; it does not own viewport, selection or persistence.
- Persistence owns the codec/storage boundary; Android storage details stay in the host adapter.
- Export owns format contracts and SVG serialization; Android raster/PDF rendering stays behind host adapters.
- Components are stateless Foundation/UI surfaces; they receive state and callbacks from the host.
- Utilities owns small pure conversions and bounded helper calculations.

## Dependency direction

Architecture -> Document-Engine -> Undo-Redo
Geometry -> Shape-Builder / Boolean-Geometry / Path-Engine / Shape-Recognition
Geometry -> Rendering / Selection
Pen-Tool -> Node-Editor (shared immutable node model)
Document-Engine -> Persistence (through host codec integration)
Rendering -> Export (shared scene model)
Colors -> Effects -> Rendering
Typography -> Rendering
Core -> Components
Utilities -> Canvas / Export / host adapters

Arrows describe allowed source usage, not separate Gradle modules. Keep the first delivery in one source set until contracts stabilize. Avoid reverse dependencies from rendering engines into screen/UI packages.

## Shared rules

1. One source of truth for the active document and selection.
2. UI receives immutable state snapshots and emits typed intents/actions.
3. Canvas converts view-space coordinates into document-space coordinates.
4. Zoom preserves the document point beneath the pinch focal point.
5. Toolbar actions are typed; avoid stringly typed commands.
6. Lucide icons are injected through one registry; missing mappings fail fast.
7. No Material 2/3 APIs, components, themes, tokens or visual patterns.
8. Viewport state is transient and must not be stored in artwork or undo history.
9. Geometry and vector operations never mutate source objects in place.
10. Every destructive-looking operation must be represented as a command and be undoable.
11. Unsupported renderer features must be disclosed; a model type alone does not mean it is rendered.
12. Document-space geometry, screen-space pixels, dp and sp must never be mixed implicitly.
13. Storage adapters must use app-private storage or user-authorized document URIs and atomic writes.
14. Persist versioned DTOs, not Compose runtime objects or UI state.
15. Export preview and output must share rendering semantics; document any unsupported features.
16. Never treat a successful byte write as proof that an exported file is valid; verify format signatures and integration tests.
17. Preserve original source artwork until a geometry operation has returned a validated result and the host has committed one undoable command.
18. Treat floating-point boolean output and recognition confidence as approximate; never claim exact geometry without corpus-backed validation.

## Integration checklist

- [ ] Confirm package namespace and Kotlin/Compose compiler versions.
- [ ] Add Compose Foundation/UI dependencies only when absent.
- [ ] Map every required MarlinIcon identifier to a Lucide ImageVector.
- [ ] Connect editor state to the app's document model.
- [ ] Compare Boolean Geometry against existing Shape Builder regression cases before switching.
- [ ] Validate boolean output and commit it as one atomic document command.
- [ ] Connect Pen Tool transitions to document previews and history.
- [ ] Connect Node Editor operations to selection, snapping and undo/redo.
- [ ] Require user confirmation or a reversible command for shape-recognition replacement.
- [ ] Connect typed actions to the command/history layer.
- [ ] Use real Compose text measurement for text fit and layout.
- [ ] Confirm effect preview/export capability parity.
- [ ] Implement a versioned DTO codec and schema migrations.
- [ ] Implement atomic storage writes and recovery behavior.
- [ ] Implement and test PNG/PDF adapters; validate SVG against reference renderers.
- [ ] Compile on the app's configured SDK/JDK.
- [ ] Test compact phone, landscape, tablet, split-screen, RTL and large font settings.
- [ ] Verify no Material dependency or API is introduced during integration.
