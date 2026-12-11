# PIXEL MEASUREMENTS
## Marlin Android — Spatial Measurement Specification

> **Document role:** The practical measurement reference for Marlin's Android interface.  
> **Status:** Initial baseline — proposed values are not yet validated against every Marlin screen.  
> **Target:** Android phones, Kotlin + Jetpack Compose.  
> **Icon source:** Lucide.  
> **Spatial unit:** dp only. **Text unit:** sp only.  
> **Design restriction:** No Material Design or Material 3.

---

## 1. Purpose and authority

This document defines a consistent, implementation-oriented measurement baseline for Marlin. It covers icon rendering, interactive hit areas, bars, controls, rows, panels, dialogs, canvas surroundings, borders, and responsive layout constraints.

The filename `Pixel-Measurements.md` is retained as the agreed repository filename. It does **not** mean that Marlin layout specifications should use physical pixels.

### 1.1 Rules that must not be broken

1. Specify every new Android spatial dimension in **dp**: width, height, spacing, padding, margin, icon box, hit area, bar, panel, border, radius, and offset.
2. Specify text size in **sp**.
3. Never write a physical-screen-pixel (`px`) value as a Marlin layout dimension.
4. Never confuse the visible icon drawing size with its clickable container.
5. Never describe a proposed value as an official Android requirement or as a measurement taken from a reference.
6. Never hard-code system status-bar, navigation-bar, keyboard, or display-cutout dimensions. Read the live system insets.
7. Never shrink an interactive target below the accessibility baseline merely to fit more controls. Reorganize the interface instead.
8. Do not use Material components, Material dimensions as an automatic template, or Material visual conventions.

### 1.2 Evidence labels

Every value in this document is classified as one of the following:

- **Platform guidance** — a value or behavior stated in official Android documentation.
- **Lucide source specification** — a rule belonging to Lucide's own icon design system.
- **Marlin proposed baseline** — a starting design decision for Marlin, not an official platform rule.
- **Context-dependent** — must be chosen according to the screen, content, available window, and interaction.
- **Not fixed** — must be obtained dynamically or measured from the actual device/window.

Do not silently change these classifications when copying values into another document.

---

## 2. Unit system

| Unit | Use in Marlin | Rule |
|---|---|---|
| `dp` | All spatial layout and component dimensions | Required |
| `sp` | Text size | Required |
| `px` | Physical pixel dimensions | Not permitted for Marlin layout specifications |

A dp is an Android density-independent layout unit. Android maps dp to the device's physical display density during rendering. It is therefore not a physical screen pixel.

An sp is the Android text-sizing unit. It responds to the user's font scaling and must be used for text rather than dp.

### 2.1 Examples

- Icon drawing box: `24.dp`
- Icon button hit area: `48.dp × 48.dp`
- Toolbar height: `56.dp`
- Panel padding: `16.dp`
- Corner radius: `12.dp`
- Text size: `14.sp`

These are Android layout specifications. Do not append a physical-pixel conversion.

---

## 3. Lucide icon system

**Lucide is Marlin's icon library.** Use Lucide icons consistently throughout the interface. Do not mix in another general-purpose icon family, platform-default icon pack, emoji, or ad-hoc icon drawings to fill gaps.

Official references:
- [Lucide design principles](https://lucide.dev/contribute/icons/design-principles)
- [Lucide sizing](https://lucide.dev/guide/lucide/basics/sizing)
- [Lucide stroke width](https://lucide.dev/guide/lucide/basics/stroke-width)

### 3.1 Lucide source geometry versus Android dimensions

Lucide's upstream icon artwork is authored on a **24 × 24 source viewBox**, with a default **2-unit stroke**, round caps, and round joins. Its design guidance also specifies a safe area around the artwork.

Those are Lucide source-coordinate rules—not physical Android screen dimensions.

For Marlin Android, render the standard Lucide artwork in a **24 dp × 24 dp** layout box by default. The vector artwork scales into that box. Do not write the upstream source's pixel notation as a Marlin Android layout measurement.

Do not redraw, stretch, skew, or independently alter Lucide glyph geometry to make one icon appear heavier than the others. Prefer the official Lucide glyph and preserve its visual consistency.

### 3.2 Approved icon-size scale

All values below are **Marlin proposed Android rendering sizes**:

| Render size | Intended use | Status |
|---:|---|---|
| 16 dp | Dense inline metadata or a small secondary indicator only | Proposed; use sparingly |
| 20 dp | Compact secondary controls and tightly spaced tool rows | Proposed |
| 24 dp | Default size for primary interface icons and most icon buttons | Proposed default |
| 28 dp | Prominent controls where 24 dp lacks sufficient visual presence | Context-dependent |
| 32 dp | High-emphasis actions or selected workspace tools | Context-dependent |
| 40 dp | Large standalone action or empty-state illustration detail | Context-dependent |
| 48 dp | Exceptional prominent icon artwork; not a substitute for a larger hit area | Context-dependent |

**Default decision:** use 24 dp unless the role and density of the control justify another size. Avoid arbitrary one-off sizes.

### 3.3 Icon size by interface location

| Location | Recommended glyph size |
|---|---:|
| Main app header | 24 dp |
| Primary toolbar | 24 dp |
| Secondary/compact toolbar | 20 dp |
| Canvas tool controls | 20–24 dp |
| Layer row actions | 20 dp |
| Dialog actions | 20–24 dp |
| Bottom navigation/action area | 24 dp |
| Small inline status indicator | 16 dp |
| Large empty-state or feature illustration | 32–40 dp |

These are proposed starting points. A screen may differ when there is a documented usability reason.

### 3.4 Stroke and optical consistency

- Use Lucide's standard stroke appearance as the default.
- Do not manually increase stroke width for selected icons only.
- Do not assume that a fixed numeric stroke width will look identical at every rendered size: vector scaling affects the visible stroke unless the rendering implementation explicitly preserves stroke width.
- If the icon implementation exposes stroke customization, keep it consistent across the icon family and validate it at actual rendered sizes.
- Preserve Lucide's round cap and join treatment.
- Do not crop the icon's safe area.
- Center the icon optically inside its container; geometric centering may need a small optical correction only when the glyph itself is visibly unbalanced.
- Keep icon meaning unambiguous. Add a text label or tooltip where the symbol alone is not sufficiently clear.

### 3.5 Icon button anatomy

An icon button has two separate measurements:

1. **Glyph box** — the visible Lucide drawing, usually 20 dp or 24 dp.
2. **Interactive container** — the full clickable/focusable area, normally at least 48 dp × 48 dp for touch.

| Property | Marlin baseline |
|---|---:|
| Default glyph | 24 dp |
| Compact glyph | 20 dp |
| Minimum touch width | 48 dp |
| Minimum touch height | 48 dp |
| Preferred gap between adjacent touch targets | 8 dp or more |
| Icon alignment | Optically centered |

A 24 dp icon inside a 48 dp touch target is intentional. Do not reduce the hit area to the glyph's dimensions.

For dense canvas tools, preserve the 48 dp target wherever possible. If the available space is insufficient, move less-used actions into a contextual panel, overflow surface, or another deliberate interaction rather than creating overlapping hit regions.

### 3.6 Lucide naming and implementation

- Use the official Lucide icon name and verify that the chosen icon exists in the library version used by the project.
- Keep icon names centralized and consistent; do not use different glyphs for the same action on different screens without a clear reason.
- Do not invent an icon name or claim an icon is available without checking the actual Lucide package/version.
- Verify the exact Android-compatible Lucide artifact or vector integration before adding a dependency. This document selects the icon family; it does not authorize a package or dependency change.
- Provide meaningful accessibility descriptions for actionable icons. Decorative icons should not create redundant screen-reader announcements.

---

## 4. Touch targets and interaction geometry

### 4.1 Minimum target

**Platform guidance:** Android recommends a touch target of at least **48 dp × 48 dp** for interactive elements. This applies to custom Compose controls as well; using Compose does not automatically make a custom-drawn control accessible.

Source: [Android accessibility — make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps).

| Element | Minimum target |
|---|---:|
| Icon button | 48 × 48 dp |
| Text button | 48 dp minimum height |
| Checkbox/radio/toggle hit region | 48 × 48 dp where individually actionable |
| List-row action | 48 × 48 dp |
| Toolbar tool | 48 × 48 dp |
| Dialog close/action icon | 48 × 48 dp |
| Slider interaction region | 48 dp minimum height |
| Small visual handle with a touch action | Expand its hit region to at least 48 dp where practical |

The visible control may be smaller than its hit region. The hit region must remain clear, predictable, and non-overlapping.

### 4.2 Separation

**Marlin proposed baseline:** maintain at least **8 dp** between adjacent independent touch targets where the layout permits. This reduces accidental activation. If controls are close by design, verify that their hit regions do not overlap and that they remain distinguishable.

### 4.3 Precision canvas exceptions

A creative editor may require precise interaction with small objects, nodes, anchors, or handles. These are not ordinary toolbar buttons.

For precision editing:
- use a deliberate hit-testing radius and gesture priority;
- distinguish the visible anchor from the interactive hit region;
- provide zoom-aware interaction where appropriate;
- prevent nearby anchors from becoming impossible to select;
- support undo/cancel and clear selection feedback;
- do not claim that every canvas node must be drawn at 48 dp.

The 48 dp guidance concerns ordinary touch controls. Canvas object selection is a specialized precision interaction and must be designed and tested as such.

---

## 5. Core spacing and alignment values

These are the proposed Marlin spacing increments. Use them consistently rather than choosing unrelated values screen by screen.

| Value | Typical role |
|---:|---|
| 4 dp | Tight internal separation |
| 8 dp | Compact component spacing |
| 12 dp | Related control spacing |
| 16 dp | Standard content padding |
| 20 dp | Comfortable group separation |
| 24 dp | Major section spacing |
| 32 dp | Large section separation |
| 40 dp | Exceptional separation |
| 48 dp | Large layout separation or touch-target dimension |

This is a scale, not a rule that every adjacent element must use the next value. Choose spacing according to visual grouping and task priority.

For the full spacing and grid rules, see [Grid-and-Spacing.md](Grid-and-Spacing.md) when that document is available.

---

## 6. Bars and tool areas

The following are **Marlin proposed component heights**, not Android system-bar measurements and not a requirement to imitate any platform's standard app bar.

| Component | Proposed height | Notes |
|---|---:|---|
| Main app header | 56 dp | Standard title/navigation/action region |
| Compact contextual bar | 48 dp | Secondary context or selection information |
| Primary editor toolbar | 56 dp | Main tool actions |
| Secondary tool strip | 48–56 dp | Context-dependent tool set |
| Bottom action area | 56–64 dp | Depends on control density and safe-area handling |
| Tab/section strip | 48 dp | Must preserve readable labels and target sizes |
| Tool group container | Content-driven | Do not force a fixed height if controls need more room |

### 6.1 Bar contents

- Align icon buttons to a consistent center line.
- Preserve each button's full hit target.
- Keep labels readable and avoid truncating essential actions.
- Do not place a title, navigation action, and unrelated tools in one undifferentiated row.
- Use contextual toolbars only when their active context is clear.
- On the canvas screen, protect usable artwork area; do not stack bars without a clear workflow need.

### 6.2 System bars are not app bars

Do not assign a fixed Marlin height to Android's status bar or navigation bar. Their dimensions and positions vary with device configuration, gesture versus three-button navigation, display cutouts, desktop/freeform windows, and visibility state.

Use Android `WindowInsets` in Compose to position content safely. Handle status bars, navigation bars, display cutouts, system gestures, and the on-screen keyboard using the relevant inset APIs.

Official guidance:
- [About window insets in Compose](https://developer.android.com/develop/ui/compose/system/insets)
- [Set up edge-to-edge](https://developer.android.com/develop/ui/compose/system/setup-e2e)

Do not hard-code system inset values into a reusable component.

---

## 7. Buttons and controls

All dimensions below are proposed baselines. Interactive targets must still satisfy the touch-target rules in Section 4.

| Component | Visible/content baseline | Interaction requirement |
|---|---|---|
| Primary button | 48–52 dp high | At least 48 dp high |
| Secondary button | 44–48 dp visual height | Expand hit region to at least 48 dp |
| Text-only action | Content-driven | At least 48 dp high |
| Icon button | 20–24 dp glyph | 48 × 48 dp target |
| Compact segmented option | 40–44 dp visual height | At least 48 dp hit region |
| Text field | 48–56 dp minimum height | Must grow for multiline content |
| Dropdown/select row | 48–56 dp | Full row is actionable where appropriate |
| Checkbox/radio visual | Content-specific | At least 48 dp interactive region |
| Switch/toggle | Content-specific | At least 48 dp interactive region |

Do not force long labels into a fixed-height control. Allow text wrapping or adapt the component when localization and font scaling require more space.

### 7.1 Sliders

| Part | Proposed baseline |
|---|---:|
| Track thickness | 4 dp |
| Thumb visual diameter | 20 dp |
| Total interactive height | At least 48 dp |
| Value label gap | 8 dp |
| Minimum usable width | Context-dependent |

The visual thumb may be smaller than its interaction region. Provide a numeric value or another precise adjustment method for parameters where fine control matters.

### 7.2 Color controls

Color swatches and palette cells must be large enough to select reliably. Use a minimum 48 dp touch target for an individual selectable swatch where practical; the visible color sample may be smaller and centered within it.

Do not rely on color alone to communicate selection. Include an outline, check indicator, label, or another visible state.

---

## 8. Lists, rows, and cards

| Component | Proposed baseline |
|---|---:|
| Single-line actionable row | 48–56 dp high |
| Two-line row | 64–72 dp high |
| Row with thumbnail and metadata | 72–88 dp high |
| Compact metadata row | Content-driven; interactive target still 48 dp |
| Standard content card padding | 16 dp |
| Dense card padding | 12 dp |
| Separation between cards | 12–16 dp |

These are starting points, not fixed templates. Let content determine height when titles, descriptions, accessibility text, or localized strings need more room.

A row with a trailing action must provide separate, non-overlapping hit areas for the row and the trailing action.

---

## 9. Panels, sheets, dialogs, and popovers

Use available window space, not fixed device-specific widths.

| Surface | Proposed baseline |
|---|---|
| Phone-width inspector/panel | Full available width or a deliberate overlay; avoid narrow desktop-style sidebars |
| Wider-window inspector | 280–360 dp starting range |
| Standard dialog horizontal margin | 24 dp minimum from the available content edge |
| Dialog internal padding | 20–24 dp |
| Dialog action area | At least 48 dp interactive height per action |
| Popover internal padding | 12–16 dp |
| Floating contextual panel padding | 12–16 dp |
| Sheet top corner radius | 16–24 dp, if a sheet is appropriate |
| Sheet drag/close affordance | Must be clearly visible and accessible |

Dialog width and height must be constrained by the actual available window. Content should scroll when necessary; do not clip controls to preserve a predetermined height.

A panel should not cover the primary canvas unless the task genuinely requires a modal interruption. Prefer a compact contextual surface or a reversible overlay when it keeps the artwork accessible.

These are Marlin proposals, not a requirement to reproduce Material bottom sheets, dialogs, cards, or elevation patterns.

---

## 10. Canvas and editor workspace

The canvas is Marlin's primary work surface. Measurements must protect the artwork area and precision interactions.

### 10.1 Workspace rules

- Let the canvas occupy the remaining usable space after essential controls and live system insets are accounted for.
- Do not give the canvas an arbitrary fixed height.
- Keep toolbars and panels outside the active artwork region unless the design intentionally uses overlays.
- Use a consistent, documented separation between canvas content and surrounding controls.
- Keep selection handles and anchors visually distinct from the artwork.
- Ensure zooming and panning do not move essential screen-level actions out of reach.
- Keep transient controls away from system gesture areas and display cutouts.

### 10.2 Canvas overlays

| Element | Proposed baseline |
|---|---:|
| Floating icon control target | 48 × 48 dp minimum |
| Floating control group gap | 8 dp |
| Overlay group padding | 8–12 dp |
| Distance from safe content edge | 12–16 dp |
| Selection outline | 1–2 dp, depending on contrast and zoom |
| Non-interactive guide line | Context-dependent; must remain visible without dominating artwork |

The selection outline and guide line values are proposed visual baselines. They are not touch-target dimensions.

### 10.3 Zoom and precision

Do not assume a fixed relationship between canvas zoom and screen-space control size. Where appropriate, keep interaction handles usable in screen space while the artwork scales. Define and test minimum/maximum zoom, hit testing, snapping, and anchor selection separately from general UI dimensions.

---

## 11. Borders, separators, and focus indicators

| Element | Proposed baseline |
|---|---:|
| Hairline divider | 1 dp |
| Standard component outline | 1 dp |
| Emphasized selected outline | 2 dp |
| Keyboard/accessibility focus outline | 2 dp minimum visual starting point |
| Separation between grouped sections | 1 dp divider or spacing-based grouping |

Do not use borders as the only indication of selection or focus. Combine shape/outline changes with another clear state cue when needed.

---

## 12. Corner radii

These are proposed Marlin radius tokens. Apply them consistently by component role rather than choosing a new radius for each screen.

| Radius | Intended use |
|---:|---|
| 4 dp | Small compact control details |
| 8 dp | Small controls and compact surfaces |
| 12 dp | Standard controls and contained surfaces |
| 16 dp | Larger panels and prominent surfaces |
| 20 dp | Large overlays or selected sheet surfaces |
| 24 dp | Exceptional large surfaces |

Do not round every shape by default. The canvas, artboards, selection geometry, and vector artwork must retain the geometry required by the editing task.

See [Shapes-and-Radii.md](Shapes-and-Radii.md) when available.

---

## 13. System insets, keyboard, and safe layout

System insets are dynamic values supplied by Android, not design tokens.

Handle:
- status bar insets;
- navigation bar insets;
- display cutout insets;
- system gesture insets;
- caption bar insets when applicable;
- IME/keyboard insets.

In Compose, use the appropriate `WindowInsets` APIs and padding/size modifiers. Do not apply the same inset twice. Re-check layout when the keyboard appears, when the device rotates, when navigation mode changes, and when the app runs in a resizable window.

Official references:
- [Compose window insets](https://developer.android.com/develop/ui/compose/system/insets)
- [Compose inset setup and modifiers](https://developer.android.com/develop/ui/compose/system/insets-ui)
- [Edge-to-edge setup](https://developer.android.com/develop/ui/compose/system/setup-e2e)

The system may place navigation UI at the bottom or side. Never assume a fixed bottom inset.

---

## 14. Responsive measurement rules

Marlin must adapt to the **available window**, not merely a model name or a guessed physical screen size.

- Use available width and height after accounting for system insets.
- Reflow or reorganize controls when the window becomes narrow.
- Do not shrink touch targets to preserve a desktop-like toolbar.
- Prefer hiding secondary tools behind a contextual action or panel over compressing every control.
- On wider windows, use the extra space for a useful inspector, layer panel, or expanded workspace—not simply larger empty margins.
- Support orientation changes and resizable/multi-window environments where the app is expected to run.
- Keep text content flexible under user font scaling and localization.
- Test the same screen at multiple window sizes and font scales.

Do not establish permanent breakpoints in this file without reviewing the actual app's supported window configurations. Record them in the responsive/grid specification when they are deliberately selected.

---

## 15. Implementation and validation checklist

Before accepting a screen or component, verify all applicable items:

### Geometry
- [ ] All new spatial dimensions are expressed in dp.
- [ ] Text sizes are expressed in sp.
- [ ] No physical-pixel layout values are present.
- [ ] Icon glyph dimensions and interactive container dimensions are documented separately.
- [ ] Repeated components use the same measurement tokens.

### Lucide
- [ ] The icon exists in the project's actual Lucide version.
- [ ] The official Lucide glyph is used without distortion.
- [ ] The default 24 dp rendering size is used unless a reason for a different size is recorded.
- [ ] Stroke appearance is consistent with the rest of Lucide.
- [ ] Actionable icons have meaningful accessibility labels.
- [ ] No unrelated icon family has been mixed in.

### Touch and accessibility
- [ ] Ordinary touch controls provide at least 48 dp × 48 dp hit areas.
- [ ] Adjacent targets do not overlap.
- [ ] Small canvas handles have deliberate, tested hit-testing behavior.
- [ ] Selected, focused, disabled, and pressed states are distinguishable.
- [ ] Text remains usable with font scaling.

### Layout
- [ ] System bars and keyboard are handled through live insets.
- [ ] No essential control is obscured by a cutout or system gesture area.
- [ ] Bars and panels do not unnecessarily reduce the canvas.
- [ ] Dialogs and panels adapt to the available window.
- [ ] The screen has been checked at more than one window size.

### Evidence
- [ ] Official guidance is linked to its source.
- [ ] Marlin proposals are not mislabeled as official requirements.
- [ ] Estimates and unknown values are identified.
- [ ] Any exception has a written reason and a validation plan.

---

## 16. Related documents

- [Design Tokens](Design-Tokens.md) — shared semantic values and token naming.
- [Grid and Spacing](Grid-and-Spacing.md) — spacing scale, alignment, and layout grid.
- [Typography](Typography.md) — text styles, hierarchy, line height, and font scaling.
- [Icons](Icons.md) — Lucide naming, semantic mapping, and icon usage rules.
- [Shapes and Radii](Shapes-and-Radii.md) — shape roles and radius tokens.
- [Elevation and Shadows](Elevation-and-Shadows.md) — depth, overlays, and shadow rules.

These links define the intended relationships. If a linked document is not yet present, do not invent its contents; record that it remains to be created.

---

## 17. Source references

1. **Lucide — Design principles:** https://lucide.dev/contribute/icons/design-principles  
   Source for the Lucide icon artboard, safe area, stroke, cap, join, and visual-consistency rules.
2. **Lucide — Sizing:** https://lucide.dev/guide/lucide/basics/sizing  
   Source for Lucide's default icon rendering size and configurable dimensions.
3. **Lucide — Stroke width:** https://lucide.dev/guide/lucide/basics/stroke-width  
   Source for the default stroke behavior and stroke customization.
4. **Android Developers — Accessibility:** https://developer.android.com/guide/topics/ui/accessibility/apps  
   Source for the recommended minimum touch-target area.
5. **Android Developers — Compose window insets:** https://developer.android.com/develop/ui/compose/system/insets  
   Source for dynamic system-bar, keyboard, and window inset handling.
6. **Android Developers — Compose inset UI:** https://developer.android.com/develop/ui/compose/system/insets-ui  
   Source for applying inset-aware layout modifiers.
7. **Android Developers — Edge-to-edge:** https://developer.android.com/develop/ui/compose/system/setup-e2e  
   Source for edge-to-edge layout and system UI overlap handling.

---

## 18. Related design-system documents

- [Design-Tokens.md](Design-Tokens.md) — semantic token architecture.
- [Grid-and-Spacing.md](Grid-and-Spacing.md) — responsive grids and spacing.
- [Typography.md](Typography.md) — interface text system.
- [Colors.md](Colors.md) — interface color roles.
- [Icons.md](Icons.md) — Lucide rendering and usage.
- [Shapes-and-Radii.md](Shapes-and-Radii.md) — corner geometry.
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md) — layer order and shadow behavior.

## 19. Change log

| Revision | Change |
|---|---|
| 1.0 | Initial Marlin measurement baseline; Lucide selected as the icon family; dp-only spatial specification and sp text sizing established. |
| 1.1 | Added cross-links to the completed eight-document design-system baseline. |

**Review rule:** Update this document only when a measurement decision is deliberately changed. Check dependent design-system documents and existing screens before changing shared values.
