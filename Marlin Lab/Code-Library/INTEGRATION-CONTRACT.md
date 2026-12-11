# Integration Contract

## Module boundaries

- Architecture owns shared immutable contracts and pure reducers. It must not depend on Studio, Canvas, or Toolbars.
- Core owns visual tokens and the Lucide icon registry contract. It must not own screen state.
- Studio composes project browsing surfaces and receives data/callbacks from its host.
- Canvas owns transient viewport transforms and pointer navigation. It does not own document history or persistence.
- Toolbars emit typed semantic actions. They do not mutate the document directly.

## Dependency direction

```text
Architecture  <- Core
      ^           ^
      |           |
    Studio ---- Canvas
      |           ^
      +-------- Toolbars
```

Arrows describe allowed source usage, not separate Gradle modules. Keep the first delivery in one source set until the contracts stabilize.

## Shared rules

1. One source of truth for the active document and selection.
2. UI receives immutable state snapshots and emits typed intents/actions.
3. Canvas converts view-space coordinates into document-space coordinates.
4. Zoom preserves the document point beneath the pinch focal point.
5. Toolbar actions are typed; avoid stringly typed commands.
6. Lucide icons are injected through one registry; missing mappings fail fast.
7. No Material 2/3 APIs or components.
8. Viewport state is transient and must not be stored in the artwork or undo history.

## Integration checklist

- [ ] Confirm package namespace and Kotlin/Compose compiler versions.
- [ ] Add Compose Foundation/UI dependencies only when absent.
- [ ] Map every required `MarlinIcon` identifier to a Lucide `ImageVector`.
- [ ] Connect editor state to the app's document model.
- [ ] Connect typed actions to the command/history layer when those batches exist.
- [ ] Compile on the app's configured SDK/JDK.
- [ ] Test compact phone, landscape, tablet, split-screen, RTL, and large font settings.
- [ ] Verify no Material dependency or API is introduced during integration.
