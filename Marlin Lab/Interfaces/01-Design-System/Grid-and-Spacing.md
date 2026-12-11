# GRID AND SPACING
## Marlin Android — Responsive Layout and Spatial Rhythm Specification

> **Document role:** Defines how Marlin organizes content into grids, panes, columns, and spacing relationships across different Android phones and tablets.
> **Status:** Initial design-system baseline — proposed Marlin values require validation against real screens and devices.
> **Target:** Android phones and tablets, Kotlin + Jetpack Compose.
> **Spatial unit:** dp only. **Text unit:** sp only.
> **Design restriction:** No Material Design or Material 3 components, themes, patterns, or visual language.

---

## 1. Purpose

This document establishes a shared layout system for Marlin. It explains how to arrange content, preserve visual rhythm, and reorganize complex creative interfaces when the available application window changes.

Marlin must not be designed for one phone model, one tablet size, or one fixed screenshot. It must support a range of devices and window configurations, including:

- compact, medium, and large Android phones;
- small and large tablets, in portrait and landscape;
- foldable devices, when supported by the target Android versions;
- split-screen and other multi-window configurations;
- resizable application windows where Android provides them;
- changes in available width or height while the app is running.

**The layout responds to the space available to Marlin—not to a guessed device name or a hard-coded `isTablet` flag.**

This file complements [Pixel-Measurements.md](Pixel-Measurements.md). That file defines component and measurement baselines; this file defines how those components are arranged.

## 2. Non-negotiable layout rules

1. Use **dp** for every spatial value: grid dimensions, columns, gutters, margins, gaps, padding, pane widths, minimums, maximums, and offsets.
2. Use **sp** for all text sizes. Never reduce text size simply to force a layout to fit.
3. Do not specify Android layout dimensions in physical `px`, CSS pixels, points, or another platform's unit.
4. Do not use Material Design or Material 3 components, layout scaffolds, tokens, themes, or visual conventions.
5. Do not design a phone screen and merely stretch it across a tablet.
6. Do not identify a tablet solely by physical diagonal, model name, or a Boolean device-type check.
7. Do not force every screen into the same number of columns. Choose a grid according to the content and task.
8. Do not let a canvas, inspector, layer list, or tool panel become unusably narrow to preserve a preferred arrangement.
9. Do not waste a large window by stretching text, controls, or project cards across its full width.
10. Do not let adaptive changes discard the user's current document, selection, tool, scroll position, or editing state.
11. Do not hard-code system bars, cutouts, keyboard, or gesture-area dimensions. Use live system insets.
12. Treat every numeric value marked **Marlin proposed baseline** as a design proposal, not an official Android requirement or a measured value from a reference app.

## 3. Evidence and value labels

Use these labels whenever documenting a layout value:

- **Android platform guidance:** behavior or breakpoint documented by Android.
- **Marlin proposed baseline:** a recommended starting value for Marlin, not an Android requirement.
- **Content-dependent:** must be selected according to the content, task, and available space.
- **Dynamic:** must be calculated from the current app window, insets, or content.
- **Unverified:** not yet tested on the actual Marlin screens and supported devices.

Never present a Marlin proposal as an official platform specification.

## 4. Adaptive window classes

### 4.1 Use the app window's available dimensions

Android window size classes classify the area available to the application. They are not a permanent property of a physical device. A phone in landscape, a tablet in split-screen, or a resizable window can have a different class from the same device in another configuration.

Use the current available window width and height to choose the layout. Re-evaluate when the window changes.

### 4.2 Android width breakpoints

The following width classes are **Android platform guidance**:

| Width class | Available window width | Typical scenario (not a guarantee) |
|---|---:|---|
| Compact | Less than 600 dp | Most phones in portrait; narrow split-screen windows |
| Medium | 600 dp to less than 840 dp | Many tablets in portrait; some unfolded displays |
| Expanded | 840 dp to less than 1200 dp | Many tablets in landscape |
| Large | 1200 dp to less than 1600 dp | Large tablet or desktop-style windows |
| Extra-large | 1600 dp and above | Very large or desktop-style windows |

These breakpoints classify the **app window**, not the device's advertised screen size.

### 4.3 Android height breakpoints

Android also classifies available height independently:

| Height class | Available window height |
|---|---:|
| Compact | Less than 480 dp |
| Medium | 480 dp to less than 900 dp |
| Expanded | 900 dp and above |

Height matters for Marlin. A phone in landscape can have enough width for a side-by-side arrangement but too little height for tall toolbars and panels. In that case, reduce vertical chrome, move secondary controls into contextual surfaces, or use a more compact workspace arrangement.

### 4.4 Marlin's initial layout behavior

The following is Marlin's proposed interpretation of those platform classes. It is a starting policy, not a requirement to use the same layout on every screen.

| Available window | Default layout direction | Marlin behavior |
|---|---|---|
| Compact width | One primary pane | Prioritize the active task; place secondary tools in drawers, sheets, or focused panels |
| Medium width | One or two panes when content permits | Allow a useful secondary pane only when both panes retain practical working widths |
| Expanded width | Multi-pane workspace | Show the canvas with one or more supporting panels when the task benefits |
| Large width | Multi-pane with stronger separation | Give the canvas and panels deliberate maximums; avoid uncontrolled stretching |
| Extra-large width | Wide workspace with constrained content groups | Use additional space for useful panels or breathing room, not oversized controls |

**Important:** Medium width does not automatically mean “tablet layout,” and expanded width does not automatically mean every panel must be visible. Each screen must be evaluated by its actual content and minimum usable dimensions.

## 5. Grid system

### 5.1 Grid principles

Use a flexible column grid to align content and establish consistent relationships. A grid is an alignment framework; it is not a command to place every component in equal-width cells.

- Keep the canvas, project gallery, tool groups, inspectors, and supporting content aligned to a coherent layout structure.
- Use columns for broad placement and spacing tokens for local component rhythm.
- Allow components to span multiple columns.
- Let column count and gutter change with the available window.
- Use content-specific maximum widths where stretching would reduce readability or visual quality.
- Avoid adding columns when the content cannot use them meaningfully.

### 5.2 Marlin proposed base grid

The following values are **Marlin proposed baselines** for initial screen design. They are not Android platform requirements.

| Window width class | Starting column count | Outer content margin | Column gutter |
|---|---:|---:|---:|
| Compact | 4 | 16 dp | 12 dp |
| Medium | 8 | 24 dp | 16 dp |
| Expanded | 12 | 32 dp | 20 dp |
| Large | 12 | 32–40 dp | 24 dp |
| Extra-large | 12 or a content-specific grid | 40 dp or a centered max-width container | 24 dp |

Use the table as a starting point. If the actual content needs a different arrangement, document the reason and keep the spacing relationships coherent.

### 5.3 Column calculation

For a grid with equal-width columns:

`columnWidth = (availableContentWidth - totalGutterWidth) / columnCount`

Where:

- `availableContentWidth` is the current usable content width after outer margins and relevant insets;
- `totalGutterWidth = (columnCount - 1) × gutter`;
- `columnCount` is the selected grid column count.

All terms are measured in dp. Calculate from the current window; do not store a physical-screen width as a fixed layout value.

### 5.4 Spanning and alignment

- A full-width section may span all columns.
- A project card may span one or more columns according to its minimum useful width.
- A toolbar group may align to a grid edge without being forced to fill a column.
- Keep repeated card edges, section headings, and panel boundaries aligned.
- Do not use fractional column spans that produce awkward or unstable card widths unless the layout has a clear reason.
- Prefer a responsive grid that changes the number of columns over shrinking cards below their minimum useful width.

## 6. Spacing scale and rhythm

Use the shared scale already established in [Pixel-Measurements.md](Pixel-Measurements.md):

| Spacing | Typical role |
|---:|---|
| 4 dp | Tight internal separation |
| 8 dp | Compact component spacing |
| 12 dp | Related controls and compact groups |
| 16 dp | Standard component or content padding |
| 20 dp | Comfortable group separation |
| 24 dp | Major section separation |
| 32 dp | Large section separation |
| 40 dp | Exceptional separation |
| 48 dp | Large layout separation; also a common touch-target dimension |

### 6.1 Rules for applying spacing

- Use smaller gaps between elements that belong together.
- Use larger gaps to separate different groups or tasks.
- Keep repeated structures consistent: repeated rows, cards, tool groups, and panel sections should share spacing rules.
- Do not add padding at every nested level without checking the combined result.
- Do not use spacing as a substitute for clear grouping, hierarchy, or alignment.
- Do not compress touch targets to preserve a visual gap. The interactive target and visible glyph are separate measurements.
- Avoid arbitrary one-off values. If a new value is necessary, document its role and reuse it consistently.

### 6.2 Density is not simply smaller spacing

A compact layout should prioritize, reorganize, or progressively reveal secondary controls. It must not indiscriminately shrink every component.

Maintain readable text, accessible touch targets, clear separation between unrelated actions, and sufficient canvas working space.

## 7. Content width and maximum constraints

Large windows need constraints as well as additional columns. Unrestricted full-width content can become difficult to scan or visually unbalanced.

The values below are **Marlin proposed starting ranges**, not fixed rules:

| Content type | Proposed width behavior |
|---|---|
| Studio/project gallery | Expand the grid as space allows; constrain card width and avoid excessively wide cards |
| Settings and long-form controls | Use a readable content maximum; do not stretch every control across an entire large tablet |
| Dialogs and focused forms | Use a deliberate maximum width; keep the action group close to its content |
| Inspector panel | Start around 280–360 dp on wider windows; validate against actual control labels and content |
| Layer panel | Choose a width that preserves hierarchy, names, nesting, and row actions |
| Canvas workspace | Use all remaining practical space after essential controls and panels |
| Tool strip | Size to its controls and interaction targets; do not stretch it to fill unused space |

Do not apply the inspector width range to every panel automatically. A layer tree, color editor, typography inspector, and asset browser have different content requirements.

## 8. Marlin screen layout patterns

### 8.1 Studio and project gallery

**Compact width**
- Use a single-column or carefully tested two-column project grid.
- Preserve useful project-thumbnail size and legible project names.
- Keep project creation and essential navigation discoverable.
- Avoid a wide desktop-style sidebar.

**Medium width**
- Increase the number of project columns only while each card remains useful.
- Use additional space for clearer grouping, filters, or project information.
- A persistent navigation or supporting region is optional and must be justified by the available width.

**Expanded and larger widths**
- Use a multi-column gallery with consistent card proportions.
- Keep a deliberate maximum card width.
- Use the extra area for meaningful project information, sorting, or navigation—not simply oversized cards.
- Align the gallery and its headings to the same content grid.

### 8.2 Canvas and editor workspace

The editor is Marlin's primary professional workspace. The canvas must remain the visual and interaction priority.

**Compact width**
- Keep one dominant canvas workspace.
- Use a compact primary tool arrangement.
- Put secondary inspectors, layers, and less frequent controls in focused panels, drawers, or sheets.
- Do not keep multiple narrow side panels permanently visible.
- Ensure the active artwork and its transform handles remain usable.

**Medium width**
- Keep the canvas dominant.
- Consider one supporting panel only if the canvas and panel both retain their minimum practical widths.
- Prefer a single contextual panel that changes according to the selected tool or object over several permanently compressed panels.
- Provide a clear way to open and dismiss secondary content.

**Expanded width**
- Use a multi-pane editing workspace when it improves the task.
- Keep the canvas central and give supporting panels deliberate widths.
- Layers and properties may be shown together if both remain usable.
- Keep panel boundaries and canvas alignment consistent.
- Allow panels to collapse or hide when the user needs more canvas area.

**Large and extra-large widths**
- Add useful supporting areas such as layers, properties, assets, or contextual controls.
- Keep each panel's content width constrained to its task.
- Avoid spreading controls across the entire window.
- Do not let the canvas become an oversized empty region when a more balanced workspace would improve precision.

### 8.3 Toolbars

- Keep primary actions visually and spatially distinct from secondary actions.
- On compact windows, prioritize essential tools and place less frequent actions in an overflow or contextual surface.
- On wider windows, use the additional width for better grouping and labels where useful.
- Do not duplicate the same action in multiple toolbars unless the workflow clearly benefits.
- Preserve at least the touch-target baseline from Pixel-Measurements.md.
- When height is compact, reduce nonessential vertical chrome before reducing interaction targets.

### 8.4 Layers and properties

- On compact windows, present one focused panel at a time.
- On wider windows, allow layers and properties to coexist when the canvas still has enough room.
- Keep layer names, indentation, visibility, lock, and selection states understandable.
- Do not force long names into unusably narrow rows; use a deliberate truncation or secondary detail behavior.
- Preserve the selected object and scroll position when moving a panel between overlay and persistent layouts.

### 8.5 Dialogs and popovers

- Do not make a phone-sized dialog stretch across a large tablet.
- Constrain dialog width on wider windows.
- Keep popovers anchored to their triggering control where possible.
- If a surface cannot fit safely, reposition or transform it into a suitable sheet or dialog.
- Ensure dismissal and focus behavior remain predictable when the window changes.

## 9. Pane behavior

Think of the workspace as a set of related panes:

- **Primary pane:** the main task or content, such as the canvas.
- **Supporting pane:** controls that directly affect the primary pane, such as properties or effects.
- **Independent pane:** content that remains meaningful on its own, such as a project list or asset browser.

Do not confuse a supporting pane with an independent detail destination.

### 9.1 Pane rules

1. Give the primary pane the space needed to perform its task.
2. Give supporting panes explicit minimum and maximum practical widths.
3. Hide, collapse, or move a supporting pane when the window becomes too narrow.
4. Preserve its state so it can be restored without losing the user's work.
5. Do not show a pane merely because the device is a tablet.
6. Do not let two panes remain visible if one becomes too narrow to use.
7. On wider windows, use side-by-side panes when the relationship between their content benefits from simultaneous visibility.

### 9.2 Proposed pane proportions

For a wide editor workspace, a starting allocation may be:

- Primary canvas region: approximately 60–70% of usable workspace width.
- Supporting region: approximately 30–40% of usable workspace width.

This is a **Marlin proposed baseline**, not a fixed ratio. It applies only when the actual canvas and panel minimums are satisfied. A second supporting panel may require a different allocation. The canvas must not be forced below its practical minimum to satisfy a percentage.

## 10. Orientation and window changes

### 10.1 Portrait and landscape

Treat orientation as a change in available width and height, not as a separate device identity.

- Portrait phone: prioritize a single-pane workflow and focused tools.
- Landscape phone: account for compact height; reduce vertical chrome and avoid tall stacked panels.
- Portrait tablet: use the additional width only when it creates useful pane or grid arrangements.
- Landscape tablet: consider a full editor workspace with the canvas and supporting panels visible together.

These are starting scenarios. The actual window dimensions and content constraints take precedence.

### 10.2 Live resizing and multi-window

When the available window changes:

- Recalculate the layout from the current window size.
- Move between layout modes without restarting the editing task.
- Preserve the document, undo/redo history, selected object, active tool, open panel state where possible, and relevant scroll positions.
- Avoid abrupt jumps that obscure the current selection or active artwork.
- Re-evaluate dialog and popover placement.
- Test split-screen widths; do not assume the app always occupies the full physical display.

### 10.3 Foldables and display features

Where foldable support is in scope:

- Treat folded and unfolded states as different available-window configurations.
- Read current window and folding-feature information from the platform rather than guessing from the model name.
- Avoid placing essential controls or important artwork across an occluding hinge or fold.
- Preserve the current editing state when the device changes posture.
- Do not assume every foldable has the same dimensions or hinge geometry.

## 11. Insets and usable content area

The grid must be based on the actual usable application area.

- Apply the current system-bar and display-cutout insets.
- Account for gesture areas and the on-screen keyboard where relevant.
- Do not subtract a guessed fixed status-bar or navigation-bar height.
- Do not bake system inset values into design tokens.
- Recalculate content bounds when inset visibility or window configuration changes.

See [Pixel-Measurements.md](Pixel-Measurements.md) for the existing inset rules and official Compose references.

## 12. Compose implementation guidance

This is layout guidance, not a dependency mandate.

- Read the current application window dimensions and derive layout decisions from them.
- Keep adaptive decisions centralized and pass the resulting layout state down to screen components.
- Prefer reusable, stateless composables with explicit parameters for pane visibility, grid count, and content constraints.
- Use ordinary Compose layout primitives and custom Marlin components; do not introduce Material or Material 3 components.
- Avoid scattering unrelated width checks throughout deeply nested composables.
- Keep state separate from layout so resizing does not reset the document or editing session.
- Use constraints and measured available space rather than assuming the device's full screen is available.
- Do not add an adaptive-layout dependency without checking its API, license, compatibility, size, and whether it violates Marlin's no-Material restriction.
- In particular, do not treat a Material 3 adaptive component as acceptable merely because it solves a window-size problem. Select a compatible non-Material implementation approach.

## 13. Validation matrix

A layout is not validated merely because it looks correct on one development phone. Test representative configurations, including boundary widths around the selected breakpoints.

| Test configuration | What to verify |
|---|---|
| Compact portrait phone | Primary task, readable content, usable touch targets, no clipped controls |
| Compact landscape phone | Compact-height behavior, visible canvas, no excessive vertical chrome |
| Medium portrait window | Grid and pane transition, useful card widths, no cramped inspector |
| Expanded landscape tablet | Canvas priority, panel widths, balanced workspace |
| Large tablet window | Maximum content widths, no uncontrolled stretching |
| Split-screen window | Correct reflow using the reduced app width |
| Folded/unfolded device (if supported) | State continuity and safe handling of changing bounds |
| Window resized while editing | No lost document, selection, tool, or panel state |
| Increased font scale | No clipped labels or inaccessible controls |
| System insets and keyboard visible | Content remains visible and interactive |

### 13.1 Breakpoint boundary checks

At minimum, inspect layouts just below, at, and just above each breakpoint used by the implementation. Do not test only one representative width per class.

For the Android width classes, pay particular attention around 600 dp, 840 dp, 1200 dp, and 1600 dp. For height-sensitive behavior, inspect around 480 dp and 900 dp.

### 13.2 Acceptance checklist

- [ ] Layout decisions use available app-window dimensions, not a device-name check.
- [ ] Compact windows do not show unusably narrow permanent side panels.
- [ ] Wider windows use additional space meaningfully.
- [ ] Canvas retains practical working space and visual priority.
- [ ] Grid columns and card widths adapt without awkward gaps or clipping.
- [ ] Spacing follows the shared Marlin scale or documents a justified exception.
- [ ] All spatial dimensions are specified in dp.
- [ ] All text sizes are specified in sp.
- [ ] Touch targets remain accessible.
- [ ] System insets are dynamic.
- [ ] Orientation, resizing, and multi-window transitions preserve editing state.
- [ ] No Material Design or Material 3 component, API, theme, or visual pattern has been introduced.
- [ ] The layouts have been checked on more than one physical device or representative emulator configuration before being called validated.

## 14. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md) — component dimensions, touch targets, bars, panels, and measurement conventions.
- [Design-Tokens.md](Design-Tokens.md) — shared design values (planned).
- [Typography.md](Typography.md) — text hierarchy and type rules (planned).
- [Icons.md](Icons.md) — Lucide usage (planned).
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md) — mandatory project and reference-library rules.

Do not assume a planned document exists until it has been created and verified.

## 15. Related design-system documents

- [Design-Tokens.md](Design-Tokens.md) — semantic token architecture.
- [Pixel-Measurements.md](Pixel-Measurements.md) — component geometry and dp baselines.
- [Typography.md](Typography.md) — text sizing and adaptive typography.
- [Colors.md](Colors.md) — semantic interface color roles.
- [Icons.md](Icons.md) — Lucide glyph sizes and target geometry.
- [Shapes-and-Radii.md](Shapes-and-Radii.md) — interface corner geometry.
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md) — overlays and depth behavior.

## 16. Official references

The following Android documentation supports the platform-level adaptive behavior described above. It does not prescribe Marlin's proposed grid, spacing, pane proportions, or visual design.

1. [Use window size classes — Android Developers](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes)
   - Defines available-window width and height classes, their breakpoints, and why classes are dynamic rather than fixed device categories.
2. [Adapt layouts — Android Developers](https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout)
   - Explains pane-based adaptation and how content can move, hide, expand, or rearrange across window sizes.
3. [Canonical layouts — Android Developers](https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts)
   - Describes list-detail and supporting-pane relationships across window sizes. Use the concepts only; Marlin must not adopt Material visual styling or components.
4. [Get started with adaptive apps — Android Developers](https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps)
   - Covers adaptive behavior, multi-window configurations, and continuity as available space changes.

## 17. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established Marlin grid, spacing, adaptive window, pane, orientation, and validation guidance for phones and tablets. |

---

**Validation note:** This document is an initial design-system specification. Its proposed grid, margins, gutters, pane proportions, and content-width ranges have not yet been validated against every Marlin screen or every target device. Update them only after documenting the screen, tested window configuration, and reason for the change.
