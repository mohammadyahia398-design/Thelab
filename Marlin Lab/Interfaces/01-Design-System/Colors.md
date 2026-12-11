# COLORS
## Marlin Android — Color System and Visual-Role Specification

> **Document role:** Defines how Marlin selects, assigns, combines, validates, and applies color across its Android interface.
> **Status:** Initial design-system baseline — proposed roles and example values require contrast, theme, and device validation.
> **Target:** Android phones and tablets, Kotlin + Jetpack Compose.
> **Spatial units:** dp for dimensions; sp for interface text.
> **Icon source:** Lucide, subject to the library's own stroke and sizing guidance.
> **Hard restriction:** No Material Design, Material 3, Material color roles, themes, components, or visual language.

---

## 1. Purpose and scope

Marlin is a professional creative application for constructing logos and visual identities. Its interface color system must make tools, hierarchy, selection, feedback, and workspace surfaces understandable while keeping the user's artwork visually dominant.

This document governs **Marlin application-interface color**:

- application surfaces and workspace chrome;
- navigation, toolbars, panels, inspectors, and dialogs;
- text, icons, borders, separators, and focus indicators;
- selection, hover, pressed, disabled, and active states;
- success, warning, error, and informational feedback;
- color pickers, swatches, palettes, and interface previews;
- light and dark interface themes;
- accessible contrast and color-independent communication.

It does **not** dictate the colors of artwork created by the user. Canvas fills, strokes, gradients, imported images, brand palettes, and document colors belong to the document model. The interface may preview or edit those colors, but must not silently replace or constrain them.

Use this document with:

- [Pixel-Measurements.md](Pixel-Measurements.md) for spatial measurements;
- [Grid-and-Spacing.md](Grid-and-Spacing.md) for adaptive layout behavior;
- [Typography.md](Typography.md) for text hierarchy and contrast-sensitive typography;
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md) for mandatory project constraints.

## 2. Non-negotiable rules

1. Never use Material Design or Material 3 color systems, tokens, themes, components, or visual patterns.
2. Keep interface colors separate from user artwork colors.
3. Assign colors by semantic role, not by scattering raw HEX values through components.
4. Use the 60–30–10 principle as a composition guide, not as a rigid formula that overrides usability or content.
5. Do not use color as the only way to communicate selection, status, errors, or action meaning.
6. Do not assume one palette works equally well in light and dark themes.
7. Do not invent contrast compliance. Calculate and test the actual foreground/background pair.
8. Do not use a brand accent for every control. Preserve accent color for meaningful emphasis.
9. Do not apply decorative gradients, glow, blur, or shadows without a functional or clearly justified visual purpose.
10. Do not encode meaning only through red/green or another color pairing that may be difficult to distinguish.
11. Do not reduce text contrast to create a muted appearance.
12. Do not treat colors sampled from screenshots or compressed images as exact source values.
13. Do not mark a proposed palette as validated until it has been tested in the actual interface and on representative displays.
14. All color values in this document are proposals or examples unless explicitly labeled as verified source values.

## 3. Color-system principles

### 3.1 Artwork first

- The canvas and artwork must remain the visual priority.
- Interface chrome should be calm and controlled.
- Strong color should identify meaningful actions, active tools, selected objects, or important feedback.
- Avoid large saturated interface areas that compete with the artwork.
- Avoid placing decorative color behind precision controls when it reduces legibility.

### 3.2 Role before hue

Every interface color must have a documented role. A color is not a token merely because it appears in a screenshot.

Define colors by roles such as:
- primary workspace surface;
- secondary surface;
- elevated or overlay surface;
- primary text;
- secondary text;
- divider and border;
- primary accent;
- selected and focused state;
- destructive action;
- success, warning, error, and information.

A component should request a semantic role rather than choose an arbitrary HEX value.

### 3.3 Restraint and consistency

- Keep the number of core interface colors limited.
- Use tints and shades only when they improve hierarchy, state recognition, or contrast.
- Keep the same semantic role consistent across screens.
- Do not introduce a new accent for each feature area.
- A new color requires a defined role, contrast check, and reason.

## 4. The 60–30–10 composition principle

Use 60–30–10 as a starting point for balancing a visual composition:

| Share | Role | Typical Marlin application |
|---:|---|---|
| 60% | Dominant/base color | Main workspace background and large quiet surfaces |
| 30% | Supporting color | Panels, cards, secondary surfaces, structural areas |
| 10% | Accent color | Primary actions, active selection, key highlights, focused emphasis |

### 4.1 It is a visual guide, not a pixel quota

The percentages are approximate visual-area guidance. They are not a requirement to calculate every screen's exact colored pixels.

Do not:
- force the accent to occupy 10% when the screen has no meaningful accent use;
- add colored surfaces merely to reach a percentage;
- sacrifice contrast or hierarchy to preserve a ratio;
- assume that every component or every screen needs three colors;
- apply the ratio to the user's artwork.

A quiet screen may use less than 10% accent. A color-editing screen may naturally show a broader range of colors because the task itself is color-focused.

### 4.2 Apply the principle at the correct level

Evaluate the balance at the level of a screen or coherent workspace composition, not independently inside every button, icon, or tiny component.

The dominant surface should create a stable environment. Supporting surfaces should establish structure. Accent should guide attention to the most important current action or state.

### 4.3 More than three colors may be necessary

The 60–30–10 model describes three broad visual roles. It does not prohibit:
- text and neutral contrast colors;
- semantic status colors;
- selected, pressed, disabled, and focus treatments;
- gradients or multicolor artwork previews;
- a document's own palette.

Additional colors must remain role-based and controlled.

## 5. Marlin color-token architecture

Use a centralized, Marlin-owned token set. Names describe purpose, not a specific hue.

### 5.1 Required token groups

| Token group | Example token names | Purpose |
|---|---|---|
| Base surfaces | `surface.canvas`, `surface.panel`, `surface.raised` | Workspace and panel backgrounds |
| Text | `text.primary`, `text.secondary`, `text.disabled` | Interface text hierarchy |
| Icons | `icon.primary`, `icon.secondary`, `icon.disabled` | Lucide glyph colors |
| Borders | `border.subtle`, `border.strong`, `divider` | Separation and structure |
| Accent | `accent.primary`, `accent.subtle`, `accent.onPrimary` | Key actions and emphasis |
| Interaction | `state.hover`, `state.pressed`, `state.focus`, `state.selected` | Interaction feedback |
| Status | `status.success`, `status.warning`, `status.error`, `status.info` | System feedback |
| Artwork preview | `preview.checkerLight`, `preview.checkerDark` | Transparency and document previews |

These are naming examples, not a Material token set. Keep the final token schema independent and owned by Marlin.

### 5.2 Token rules

- Define each token once in a central color specification.
- Keep light and dark theme values paired by semantic role.
- Do not duplicate equivalent colors under unrelated names.
- Do not reference a raw HEX value from a component when a semantic token exists.
- If a component needs a new color role, document it before implementation.
- Keep document color values in the document model, not in interface theme tokens.

## 6. Initial Marlin palette direction

The following colors have been discussed as candidate brand/interface colors. They are **not a finalized or universally applicable palette**.

| Candidate | HEX | Potential role | Current status |
|---|---|---|---|
| Crimson | `#E01A4F` | Primary accent / selected emphasis | Candidate |
| Sky Blue | `#4C8DF1` | Secondary accent or supporting highlight | Candidate |
| Dark Charcoal | `#1A1A1A` | Dark surface or deep neutral | Candidate |
| Off-White | `#F2F2F2` | Light neutral surface | Candidate |

### 6.1 Do not force the four candidates into every screen

The final palette must be selected after evaluating:
- light and dark themes;
- text and icon contrast;
- active, selected, pressed, disabled, and focus states;
- the visual character of the artwork on the canvas;
- color-heavy screens such as palettes and gradients;
- Arabic and English labels;
- display brightness and different device panels.

Crimson may be a strong brand accent, but it should not automatically become the background of every primary button, selected row, active icon, and warning. Sky blue should not be added simply to create more color. Charcoal and off-white are candidate neutrals, not a substitute for testing a complete surface hierarchy.

## 7. Light and dark themes

Both themes must be intentionally designed. Dark mode is not created by mechanically inverting every light color.

### 7.1 Light theme

- Use a restrained light base that does not glare or compete with artwork.
- Keep panels distinguishable from the main workspace without excessive borders.
- Ensure secondary text remains readable.
- Avoid using pure white for every surface if subtle surface separation is needed.
- Check saturated accents against light surfaces and small text.

### 7.2 Dark theme

- Use deliberate dark neutrals with enough separation between workspace, panels, and overlays.
- Do not make every surface the same black value.
- Avoid low-contrast gray text.
- Check saturated crimson and blue accents for excessive visual vibration or blooming.
- Ensure borders remain visible without becoming bright outlines everywhere.
- Validate subtle shadows carefully; a shadow that works on a light surface may be invisible on a dark one.

### 7.3 Theme parity

The same semantic role must retain the same meaning in both themes, even when its actual HEX value changes.

For every token, document:
- light-theme value;
- dark-theme value;
- intended role;
- foreground/background relationships;
- contrast result;
- validation status.

## 8. Contrast and accessibility

Contrast must be checked for the actual rendered color pair, not inferred from the names of the colors.

### 8.1 WCAG contrast reference

Use WCAG contrast calculations as a verification reference for interface text and relevant non-text elements:

- Normal text: target at least **4.5:1**.
- Large text: target at least **3:1**.
- Meaningful non-text UI components and graphical indicators: target at least **3:1** against adjacent colors where the criterion applies.

These are contrast targets, not proof that the complete interface is accessible. Check the current applicable WCAG guidance and the actual rendered sizes and weights.

### 8.2 Required checks

Check at minimum:
- primary text on every surface;
- secondary text on every surface;
- disabled text and controls (while preserving usable clarity);
- icon-only controls;
- selected and focused outlines;
- error and warning messages;
- button labels on accent backgrounds;
- borders that communicate control boundaries;
- chart-like or color-picker indicators where relevant.

### 8.3 Never rely on hue alone

Pair color with one or more of:
- a Lucide icon;
- a text label;
- a shape or outline;
- a change in border or fill treatment;
- a clear position or structural cue.

For example, an error must not be communicated only by changing a field border to red. Provide a readable message and a recognizable error cue.

### 8.4 Color-vision considerations

- Do not use red and green as the only distinction between two states.
- Check important status combinations in common color-vision simulations.
- Use luminance, labels, icons, patterns, or shapes to reinforce differences.
- Ensure selection remains visible without depending on a single saturated hue.

## 9. Interaction-state colors

Each interactive component must define its relevant states. Do not invent a different accent shade independently in each screen.

| State | Required behavior |
|---|---|
| Default | Clear baseline appearance |
| Hover | Subtle feedback where a pointer is available; do not make it essential on touch |
| Pressed | Immediate, restrained tactile/visual feedback |
| Focused | Clearly visible focus indicator, including keyboard and accessibility focus |
| Selected | Persistent, unmistakable selection treatment |
| Disabled | Clearly unavailable, but still understandable and legible |
| Loading | Progress is communicated without implying the action has completed |
| Error | Error cue plus meaningful text or accessible description |
| Success | Clear confirmation without relying only on green |
| Destructive | Communicate consequence and distinguish destructive action from ordinary actions |

A selected object on the canvas may need a different visual treatment from a selected navigation destination. Define state colors by context where the user's task requires it, but preserve the same underlying semantic meaning.

## 10. Color in Marlin's major interface areas

| Area | Color guidance |
|---|---|
| Studio and project gallery | Calm surfaces; use accent for primary creation and meaningful selection |
| Project creation | Keep controls neutral; highlight the chosen preset and primary action |
| Canvas workspace | Protect artwork visibility; keep surrounding chrome restrained |
| Toolbars | Use consistent icon hierarchy; reserve accent for active or important tools |
| Layers panel | Make selected, hidden, locked, and grouped states distinguishable without color alone |
| Properties inspector | Prioritize readable values and clear control boundaries |
| Shape Builder | Use clear operation previews and distinguishable selection/overlap states |
| Typography editor | Keep text controls calm; show the actual artwork font preview separately |
| Color editor | Allow rich color previews because color is the task; keep labels and controls legible |
| Effects | Use neutral control surfaces; make before/after or enabled states clear |
| Assets | Let asset thumbnails carry their own colors; keep interface framing consistent |
| Export | Use clear status and warning colors, with explanatory text |
| Dialogs and sheets | Maintain surface hierarchy and strong action-label contrast |

## 11. Color picker, swatches, and palette behavior

Color tools are a core part of a professional logo-design workflow.

### 11.1 Color value representation

Where supported by the document model, provide clear access to:
- HEX;
- RGB;
- HSL or HSV;
- alpha/opacity;
- fill and stroke context;
- solid colors and gradients;
- recent colors and saved palettes.

Do not imply that all color spaces are interchangeable. Preserve the selected color model and avoid silent rounding that changes the user's intended value.

### 11.2 Swatches

- Distinguish saved palette colors from recent colors and document colors.
- Make the selected swatch unmistakable.
- Show transparency with a checkerboard or another clear transparency cue.
- Keep the displayed swatch separate from its textual value.
- Support precise inspection and editing of a color value.
- Do not make a tiny swatch the only way to identify a color.

### 11.3 Color preview

- Show fill and stroke separately where both apply.
- Make alpha/transparency visible against more than one checker tone.
- For gradients, communicate direction, stops, and selected stop.
- Do not use the interface accent as a substitute for the actual document color.
- Ensure the color editor does not accidentally recolor interface chrome when editing artwork.

## 12. Gradients, shadows, and effects

These are visual tools, not decoration to apply indiscriminately.

### 12.1 Gradients

Use gradients when they improve hierarchy, depth, or a meaningful state. Avoid applying a gradient to every primary action or panel.

For every gradient, document:
- color stops;
- stop positions;
- direction or angle;
- opacity;
- whether it is part of the interface or user artwork.

### 12.2 Shadows and elevation

- Use shadows to clarify real layering or floating surfaces.
- Do not use shadow as the only boundary between adjacent controls.
- Keep shadow behavior consistent across equivalent surface types.
- Validate on both light and dark themes.
- Do not imitate Material elevation tokens or shadow recipes.

### 12.3 Glow and blur

Use glow or blur only when the effect has a defined purpose and does not reduce text, icon, or artwork clarity. Avoid continuous decorative glow around ordinary controls.

## 13. Arabic, English, and RTL

Color meaning must remain stable across locales and layout directions.

- Do not change a color's semantic meaning because the interface is RTL.
- Keep status icons and text understandable in Arabic and English.
- Check that borders, selection indicators, and focus rings remain visible when layout direction changes.
- Do not mirror color semantics or artwork.
- Ensure color labels, HEX values, and numeric color fields remain readable in mixed-direction text.
- Do not use color alone to distinguish localized actions.

See [Typography.md](Typography.md) for shaping and bidirectional-text requirements.

## 14. Adaptive behavior across phones and tablets

Color roles should remain consistent as the layout changes.

- A panel that moves from a bottom sheet on a phone to a side panel on a tablet should retain the same semantic surface role.
- A selected tool must remain recognizable in compact and expanded layouts.
- Do not introduce a new accent palette solely because the window is wider.
- Recheck contrast when surfaces are rearranged or placed beside different backgrounds.
- Ensure overlays and dialogs remain distinguishable on resized windows.
- Test portrait, landscape, split-screen, and foldable configurations where supported.

## 15. Compose implementation guidance

This is implementation direction, not a dependency mandate.

- Define a Marlin-owned color model and semantic token object.
- Keep light and dark palettes explicit and independently reviewable.
- Pass semantic colors into Marlin-owned composables.
- Avoid hard-coded raw color literals scattered across screen files.
- Keep canvas/document colors in the document layer, separate from UI theme colors.
- Use ordinary Compose drawing and UI APIs without importing Material color schemes or themes.
- Use Lucide icons consistently; define icon size and container size separately in dp.
- Ensure disabled, selected, and focused states are accessible and testable.
- Do not add a color library or theme dependency without checking API, license, compatibility, size, and the no-Material constraint.

## 16. Validation matrix

A palette is not validated by looking at a single screenshot.

| Test case | What to verify |
|---|---|
| Light theme, compact phone | Surface hierarchy, readable labels, accent restraint |
| Dark theme, compact phone | Panel separation, text contrast, accent visibility |
| Light theme, tablet | Consistent roles across multi-pane layout |
| Dark theme, tablet | No indistinguishable panels or excessive saturated areas |
| Arabic interface | Status cues and labels remain clear in RTL |
| English interface | Same semantic roles and hierarchy |
| Selected tool and selected object | Clear distinction and non-color cue |
| Disabled controls | Understandable state without unreadable text |
| Error and warning | Text plus visual cue, not hue alone |
| Color editor | Accurate swatch/value relationship and transparency |
| Artwork with saturated colors | Interface does not compete with or distort artwork |
| Low brightness | Borders, text, and active states remain visible |
| Color-vision simulation | Important states remain distinguishable |
| Window resize/orientation | Semantic roles remain consistent after rearrangement |

### 16.1 Acceptance checklist

- [ ] No Material or Material 3 color system, theme, token, or component is used.
- [ ] Interface colors are separate from document/artwork colors.
- [ ] Tokens are semantic and centralized.
- [ ] The 60–30–10 principle is used as guidance, not a rigid quota.
- [ ] Light and dark themes are intentionally designed.
- [ ] The candidate crimson/blue/charcoal/off-white palette is not treated as final without validation.
- [ ] Text contrast is checked for actual foreground/background pairs.
- [ ] Meaningful non-text indicators are checked.
- [ ] Selection and status are not communicated by color alone.
- [ ] Arabic and English interfaces are both checked.
- [ ] Color picker and swatch behavior preserves document values.
- [ ] Phone, tablet, portrait, landscape, and resizing behavior are reviewed.
- [ ] No unsupported claim of accessibility or production validation is made.

## 17. References and evidence policy

When adding a color reference or palette study:
1. Record the original source and its URL or file identity.
2. Preserve the original image or source file where permitted.
3. Record whether a HEX value is printed by the source, sampled from a flat swatch, or visually estimated.
4. Distinguish original palette colors from selected recommendations.
5. Explain the role assigned to each selected color.
6. Record colors deliberately omitted and why.
7. Do not describe a sampled screenshot color as an exact brand specification without an authoritative source.

A separate template-color study may document individual references and their proposed 60–30–10 assignments. Such studies are examples and inspiration; they do not automatically become Marlin's application theme.

## 18. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md) — dp dimensions and component measurements.
- [Grid-and-Spacing.md](Grid-and-Spacing.md) — responsive layout and pane behavior.
- [Typography.md](Typography.md) — text hierarchy, scripts, and accessibility.
- [Design-Tokens.md](Design-Tokens.md) — shared semantic token architecture.
- [Icons.md](Icons.md) — Lucide icon usage and accessibility.
- [Shapes-and-Radii.md](Shapes-and-Radii.md) — interface geometry and corner treatments.
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md) — visual depth and layering.
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md) — mandatory project and source-handling rules.
- [README.md](../00-START-HERE/README.md) — library entry point and workflow.

## 19. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established semantic color roles, 60–30–10 composition guidance, theme strategy, accessibility, interaction states, and separation of UI colors from artwork colors. |

---

**Validation note:** This is an initial color-system specification. The candidate palette and proposed token roles have not yet been validated against every Marlin screen, both themes, representative devices, or the final artwork workflows. Do not call the system production-validated until those checks are complete.
