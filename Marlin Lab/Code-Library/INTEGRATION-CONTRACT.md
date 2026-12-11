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
- Typography owns editable text metadata and fit contracts; the host supplies actual paragraph measurement.
- Colors owns document color math and gradient data; UI theme colors remain separate.
- Effects owns non-destructive effect descriptors; renderer capability must be checked before claiming preview/export support.
- Undo-Redo owns command history and snapshot transitions; commands must not depend on UI objects.

## Dependency direction

Architecture -> Core
Architecture -> Studio
Canvas -> Rendering
Geometry -> Shape-Builder
Geometry -> Rendering
Geometry -> Selection
Colors -> Effects -> Rendering
Typography -> Rendering
Architecture -> Undo-Redo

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

## Integration checklist

- [ ] Confirm package namespace and Kotlin/Compose compiler versions.
- [ ] Add Compose Foundation/UI dependencies only when absent.
- [ ] Map every required MarlinIcon identifier to a Lucide ImageVector.
- [ ] Connect editor state to the app's document model.
- [ ] Connect Shape Builder success results to a single atomic document command.
- [ ] Validate Shape Builder output before replacing selected source objects.
- [ ] Connect typed actions to the command/history layer.
- [ ] Use real Compose text measurement for text fit and layout.
- [ ] Confirm effect preview/export capability parity.
- [ ] Compile on the app's configured SDK/JDK.
- [ ] Test compact phone, landscape, tablet, split-screen, RTL and large font settings.
- [ ] Verify no Material dependency or API is introduced during integration.
