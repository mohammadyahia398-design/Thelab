# ELEVATION AND SHADOWS
## Marlin Android — Layering, Depth, and Shadow Behavior

> **Role:** Visual depth, overlap, floating controls, overlays, and drawing order in Marlin.
> **Status:** Initial baseline. Shadow recipes are proposals and require rendering/performance validation.
> **Target:** Android phones and tablets; Kotlin + Jetpack Compose.
> **Units:** dp for offsets, blur radii, and dimensions.
> **Restriction:** No Material elevation scale, Material shadow tokens, components, or visual language.

---

## 1. Purpose

Marlin is a precision creative workspace. Depth must clarify which surface is in front, what is floating, and which content temporarily covers another area. It must not become decoration that competes with the canvas.

This document defines the difference between logical layer order and visual shadow, depth roles, shadow restraint, overlays, menus, popovers, sheets, dialogs, clipping, interaction, Compose implementation, and validation.

It does not prescribe the visual depth of user artwork or shadows intentionally created inside a document.

## 2. Non-negotiable rules

1. Do not use Material elevation values, tokens, or visual recipes.
2. Logical drawing order and visual shadow are separate systems.
3. Use depth only when it clarifies overlap, hierarchy, or temporary interaction.
4. Do not add a shadow to every card, button, panel, or toolbar.
5. Prefer surface contrast, spacing, borders, and composition before adding shadows.
6. Keep shadow color and opacity controlled in both themes.
7. Do not rely on shadow alone to communicate a boundary or selected state.
8. Never let a shadow obscure artwork or important controls.
9. Prevent clipping of shadows intended to extend beyond a component.
10. Avoid expensive or continuously animated blur effects on large surfaces.
11. Keep user-document effects separate from interface shadows.
12. Validate shadows on real devices, not only previews.

## 3. Depth model

Marlin uses a small set of semantic depth roles. These describe relative interface ordering, not fixed numeric elevation values.

| Role | Typical content | Depth behavior |
|---|---|---|
| D0 — Workspace | Canvas background, base screen | No shadow |
| D1 — Contained | Docked panels, inspector surfaces | Usually no shadow; use separation or border |
| D2 — Floating | Floating tool groups, draggable utility controls | Subtle shadow only when detached |
| D3 — Anchored overlay | Popover, contextual menu, color-picker popup | Clear separation from anchor surface |
| D4 — Modal overlay | Dialog, blocking confirmation, modal sheet | Stronger separation plus scrim where appropriate |
| D5 — System/critical | Platform-owned system UI or accessibility overlays | Do not imitate or override platform surfaces |

These are Marlin semantic layers, not Android window elevation numbers.

### 3.1 Layer order is not shadow size

A dialog can be above a popover in logical order even if its shadow is visually softer. A canvas selection handle can be drawn above artwork without casting any shadow. Never derive drawing order from shadow blur.

### 3.2 Prefer flat separation for docked surfaces

A docked inspector beside the canvas often needs a clear edge, subtle divider, or small surface-color difference—not a continuous shadow.

## 4. When to use depth

Use shadow or visual depth when:
- a control floats above the canvas;
- a contextual menu overlaps document content;
- a popover is anchored above another surface;
- a dialog or modal surface must be separated from its scrim;
- a draggable element needs to appear lifted during drag;
- a temporary surface crosses multiple interface regions.

Avoid shadow when:
- a panel is docked flush to the workspace;
- adjacent panes can be separated with a divider;
- the control is already distinct through color and border;
- the shadow would sit over artwork for long periods;
- the surface is repeated many times in a dense grid;
- the shadow adds decoration but no useful depth cue.

## 5. Marlin shadow vocabulary

The following are proposed visual recipes, not official Android values or Material levels. Use as starting points only.

| Token | Offset Y | Blur radius | Spread | Suggested opacity | Intended use |
|---|---:|---:|---:|---:|---|
| shadow.subtle | 1 dp | 4 dp | 0 dp | 8–12% | Small detached control |
| shadow.floating | 3 dp | 10 dp | 0 dp | 12–16% | Floating tool group |
| shadow.popover | 6 dp | 18 dp | 0 dp | 16–20% | Context menu/popover |
| shadow.modal | 10 dp | 28 dp | 0 dp | 18–24% | Dialog or modal surface |
| shadow.drag | 8 dp | 20 dp | 0 dp | 18–24% | Lifted dragged item |

Opacity is a suggested starting range for a neutral shadow color. Final appearance depends on background, color space, renderer, device, and theme. These percentages do not guarantee a perceptual result.

### 5.1 No-shadow default

The default for a normal contained component is **no shadow**. If hierarchy is unclear, first inspect spacing, borders, surface color, and alignment.

### 5.2 Avoid multiple stacked shadows

Do not layer several similar shadows to create dramatic depth. One well-defined shadow is usually clearer and cheaper to render.

### 5.3 Colored shadows

Colored shadows and glow are exceptional. They must have a specific meaning or deliberate branded use, pass readability checks, and not compete with the canvas. Do not tint every shadow crimson or blue.

## 6. Scrims and modal separation

A scrim is a translucent surface between a modal overlay and the content behind it. It is not a shadow.

Use a scrim when a dialog blocks the workflow, the background must become temporarily secondary, or the user must resolve/dismiss a modal decision before continuing.

Rules:
- use a semantic color token;
- keep the underlying workspace recognizable enough to preserve context;
- do not use a scrim as a substitute for dialog surface contrast;
- keep modal text and controls fully legible;
- define whether tapping outside dismisses the surface;
- do not use a scrim for a non-modal floating toolbar.

## 7. Surface layering patterns

### 7.1 Docked panels

Use surface contrast and a divider as the primary separator. Avoid a continuous heavy shadow along the entire panel edge.

### 7.2 Floating tool groups

Use a restrained shadow when the group overlaps the canvas. Keep the group compact and bounded. Do not add a shadow to every tool button inside it.

### 7.3 Popovers and contextual menus

Place the popover above the anchor in logical order. Use a restrained shadow, preserve the anchor relationship, avoid obscuring text, and handle parent clipping deliberately.

### 7.4 Dialogs and modal sheets

Use a scrim where modal behavior requires it. Use one consistent modal shadow recipe. Keep surface and border visible in both themes. Avoid stacking shadow modifiers on nested dialog content.

### 7.5 Dragging and reordering

A dragged item may receive a temporary lift shadow. Restore resting depth after completion or cancellation. Do not change measured size or cause neighboring content to jump. Provide another cue such as position, outline, or placeholder.

## 8. Light and dark themes

A shadow that works on a light background may be nearly invisible on a dark background.

**Light theme**
- Use neutral shadow with controlled opacity.
- Keep borders or surface differences as secondary cues.
- Avoid dark, hard-edged shadows that make surfaces look dirty or excessively raised.

**Dark theme**
- Do not assume a black shadow will be visible.
- Use surface contrast, edge highlights, or subtle outlines when necessary.
- Avoid bright glows as a universal replacement for shadows.
- Keep effects restrained so the canvas remains dominant.

Inspect shadow visibility, surface boundaries, text/icon clarity, overlap with artwork, and whether the shadow is needed at all.

## 9. Clipping and visual bounds

Shadows draw outside component layout bounds. Layout must leave room for that visual overflow.

- Do not clip the parent if the shadow must extend beyond it.
- Separate content clipping from shadow drawing when needed.
- Check nested scroll containers and lazy lists.
- Verify shadows are not cut off at screen edges or pane boundaries.
- Do not add padding that changes intended layout merely to compensate for an incorrectly clipped layer.
- Use explicit visual outsets only after checking API behavior and compatibility.

Compose graphics documentation notes that offscreen compositing and layer bounds can clip effects extending beyond original content bounds. Test the actual modifier chain.

## 10. Motion and interaction

- Depth changes should support an interaction, such as lift-on-drag or opening an overlay.
- Do not animate shadows continuously for idle decoration.
- Keep motion restrained; exact duration and easing belong in a future motion specification.
- Respect system animator settings and accessibility expectations.
- Avoid animating large blurred surfaces when a small translation, outline, or opacity transition is clearer and cheaper.
- Ensure hit testing and logical z-order match visible order during transitions.

## 11. Compose implementation guidance

Compose provides multiple tools for drawing and ordering. Select the lightest technique that meets the requirement.

### 11.1 Logical drawing order

Use zIndex for ordering siblings within the same parent when appropriate. It does not create a shadow and does not automatically establish a global order across unrelated windows or containers.

### 11.2 Shadow rendering

Depending on the Compose version and desired effect, APIs may include:
- Modifier.shadow(...);
- Modifier.graphicsLayer { shadowElevation = ... };
- newer dropShadow / innerShadow modifiers, when supported by the project's Compose version.

Do not assume every API exists in Marlin's current dependency version. Verify the exact Compose BOM and artifact API before use.

### 11.3 Illustrative code

~~~kotlin
Box(
    modifier = Modifier
        .zIndex(MarlinLayer.popover)
        .shadow(
            elevation = 6.dp,
            shape = MarlinShapes.popover,
            clip = false,
        )
        .background(
            color = tokens.surfaceOverlay,
            shape = MarlinShapes.popover,
        )
) {
    // Popover content
}
~~~

This is illustrative only. The numeric value is not a Material level and must be tuned to the selected Compose API and tested renderer.

Implementation rules:
- Keep semantic layer ordering separate from shadow recipes.
- Centralize shadow definitions.
- Avoid complex blur effects inside frequently recomposed content.
- Separate content clipping and shadow rendering when needed.
- Check GPU/rendering cost on representative phones and tablets.
- Do not add dependencies for decorative shadows.

## 12. Performance and quality constraints

- Prefer no shadow for large static surfaces.
- Avoid large-radius blur on full-screen or frequently animated elements.
- Avoid multiple nested layers with alpha, clipping, blur, and shadow unless justified.
- Test scrolling lists containing elevated cards; repeated shadows can be expensive.
- Test low- and mid-range devices, not only flagship hardware.
- Ensure effects do not produce banding, clipping, flicker, or visible seams.
- Use profiling when an effect appears to affect frame pacing.

## 13. Validation matrix

| Test | What to verify |
|---|---|
| Light theme | Shadow is subtle and surface remains clean |
| Dark theme | Surface separation remains visible without excessive glow |
| Compact phone | Floating controls do not crowd the canvas |
| Tablet | Large panel edges do not cast heavy continuous shadows |
| Dialog | Scrim, surface, and shadow are distinct |
| Popover near edge | Shadow is not clipped |
| Nested scroll | Shadow overflow is handled intentionally |
| Dragging | Lift state is clear and returns to rest |
| RTL | Anchor and overlay order remain correct |
| Low-end device | No visible frame drops or excessive GPU cost |
| Canvas artwork | Shadow does not compete with document content |

## 14. Acceptance checklist

- [ ] No Material elevation or shadow system is used.
- [ ] Logical z-order is defined independently from shadow.
- [ ] No-shadow is the default for contained surfaces.
- [ ] Every shadow has a documented reason and semantic token.
- [ ] Scrims are not confused with shadows.
- [ ] Light and dark themes are checked independently.
- [ ] Shadow overflow is not accidentally clipped.
- [ ] Large and repeated blur effects are performance-tested.
- [ ] User artwork effects remain separate from interface shadows.
- [ ] Compose API usage is verified against the actual dependency version.
- [ ] Values remain proposals until tested in the running app.

## 15. Related documents

- [Design-Tokens.md](Design-Tokens.md)
- [Colors.md](Colors.md)
- [Shapes-and-Radii.md](Shapes-and-Radii.md)
- [Pixel-Measurements.md](Pixel-Measurements.md)
- [Grid-and-Spacing.md](Grid-and-Spacing.md)

## 16. References

- Compose modifiers: https://developer.android.com/develop/ui/compose/modifiers
- Compose graphics modifiers: https://developer.android.com/develop/ui/compose/graphics/draw/modifiers
- Modifier API reference: https://developer.android.com/reference/kotlin/androidx/compose/ui/Modifier

## 17. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established semantic depth roles, shadow restraint, scrims, clipping, theme behavior, Compose guidance, and performance checks. |

**Validation note:** Shadow recipes are proposed visual starting points. They have not been profiled or visually validated in the production Marlin app.
