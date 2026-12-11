# Integration Contract

## Module boundaries

- Architecture owns cross-feature data contracts only. It must not depend on Studio, Canvas, or Toolbars.
- Core owns visual tokens and shared icon identifiers. It must not own screen state.
- Studio composes feature surfaces and receives callbacks/state from its host.
- Canvas owns viewport gestures and rendering of document-space content. It does not own persistence or document history.
- Toolbars emit semantic actions. They do not mutate the document directly.

## Dependency direction

```text
Architecture  <- Core
      ^           ^
      |           |
    Studio ---- Canvas
      |           ^
      +-------- Toolbars
```

The arrows represent allowed usage, not Gradle module dependencies. Keep the initial delivery in one source set until the boundaries stabilize.

## Shared rules

1. One source of truth for the active document and selection.
2. UI receives immutable state snapshots and emits intent callbacks.
3. Canvas transforms view-space gestures into document-space coordinates.
4. Toolbar actions are typed; avoid stringly typed commands.
5. No screen imports another screen's private implementation.
6. Lucide icons are injected as `ImageVector` values from a single host-owned registry.
7. Avoid Material 2/3 APIs entirely.
8. Never store transient viewport state in the persistent document model.

## Integration checklist

- [ ] Confirm package namespace and Kotlin/Compose compiler versions.
- [ ] Add Compose Foundation/UI dependencies only when absent.
- [ ] Map each `MarlinIcon` identifier to a Lucide `ImageVector`.
- [ ] Connect editor state to the app's existing document model.
- [ ] Connect callbacks to the command/history layer when those batches exist.
- [ ] Compile on the app's configured SDK/JDK.
- [ ] Test compact phone, landscape, tablet, split-screen, RTL, and large font settings.
