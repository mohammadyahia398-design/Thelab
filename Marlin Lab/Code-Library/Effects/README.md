# Effects

A non-destructive effect model with ordered stacks and explicit renderer capability reporting.

## Effect contracts
- Blur radius.
- Shadow color, offset, blur and spread.
- Stroke width and inside/center/outside alignment.
- 4×5 color matrix.
- Opacity.
- Per-effect enabled state, opacity and blend-mode intent.

Stack order is preserved and can be reordered. The model caps a stack at 64 entries to bound document complexity.

## Renderer status
The shared vector renderer can apply opacity and a color matrix through Compose color filters. Blur, shadows, geometry-aware stroke alignment and non-normal blend compositing are modeled but **not implemented** by the current renderer. \`validateForCurrentRenderer\` exposes this distinction; the UI must not imply that an unsupported effect is visible in preview or export.

A production renderer should evaluate effects in a defined order, isolate objects/groups into offscreen layers where required, preserve alpha correctly, and share effect semantics between preview and export. Keep effect parameters in document units and convert visual radii only at the renderer boundary.
