# SHAPES AND RADII
## Marlin Android — Interface Geometry and Corner Treatment

> **Role:** Geometry, corner-radius hierarchy, clipping behavior, and shape usage for Marlin's application interface.
> **Status:** Initial baseline. Values are Marlin proposals and must be validated in actual screens.
> **Target:** Android phones and tablets; Kotlin + Jetpack Compose.
> **Spatial unit:** dp only.
> **Restriction:** No Material Design shape system, tokens, component defaults, or visual language.

---

## 1. Purpose and scope

Shapes give Marlin's interface a recognizable geometry and distinguish controls, panels, floating surfaces, and contextual tools. The shape language must feel deliberate without making the interface soft, generic, or excessively rounded.

This document governs interface controls, icon-button containers, cards, project tiles, panels, inspectors, dialogs, popovers, sheets, chips, tags, tooltips, and clipping behavior.

It does **not** govern user artwork. Vector paths, logo corners, artboards, geometric objects, imported images, and document shapes must preserve the geometry defined by the user's work.

## 2. Non-negotiable rules

1. Use dp for every Android corner radius and spatial dimension.
2. Keep interface shapes role-based and consistent.
3. Do not round every element by default.
4. Do not use a radius token to alter document or canvas geometry.
5. Do not use Material shape schemes or component defaults.
6. A container's clipping shape, border shape, background shape, and shadow outline must agree unless a deliberate layered treatment is documented.
7. Do not clip interactive content, focus rings, or shadows unintentionally.
8. Do not use pill shape for every button or field.
9. Do not create a new radius for one component without a clear need.
10. Do not let decorative rounding reduce usable canvas space or control clarity.
11. Preserve accessible hit areas independently of visual corner radius.
12. Validate shapes in both themes and across window sizes.

## 3. Marlin shape language

Use three broad shape families.

### 3.1 Structured geometry

- Square or lightly rounded corners for dense precision tools.
- Clear rectangular boundaries for inspectors, panels, and data-heavy controls.
- Consistent corner behavior for repeated rows and groups.
- Minimal rounding where the function benefits from an exact, technical feel.

### 3.2 Softened containers

- Moderate corner rounding for cards, dialogs, panels, and grouped surfaces.
- Choose radius by component size and purpose.
- Keep adjacent surfaces visually coherent.
- Avoid stacked rounded containers without a hierarchy reason.

### 3.3 Fully rounded forms

- Reserve pills and circles for controls whose semantics support them: compact tags, color swatches, circular handles, status indicators, or intentionally capsule-shaped chips.
- Do not make large panels, standard text fields, or every button fully rounded by default.
- Circular icon containers must retain a sufficiently large touch target.

## 4. Marlin radius scale

Values below are proposed Marlin interface radii and align with the current Pixel-Measurements baseline.

| Token | Radius | Intended use |
|---|---:|---|
| radius.xs | 4 dp | Small compact details and dense controls |
| radius.sm | 8 dp | Compact controls and small surfaces |
| radius.md | 12 dp | Standard controls and contained surfaces |
| radius.lg | 16 dp | Larger cards and panels |
| radius.xl | 20 dp | Large overlays and prominent sheet surfaces |
| radius.2xl | 24 dp | Exceptional large interface surfaces |
| radius.pill | Fully rounded | Pills and intentionally capsule-shaped elements |
| radius.circle | 50% of smaller dimension | Circular controls and indicators |

Pill and circle describe shape behavior, not a fixed numeric radius to apply indiscriminately. A true circle requires a square container or a shape that produces a circle.

### 4.1 Default decision

Use 12 dp for standard contained controls as an initial default. Use 8 dp for compact dense controls and 16 dp for larger surfaces. Component role overrides a generic preference.

### 4.2 Radius is not proportional decoration

Do not increase corner radius merely because the screen is larger. Choose a radius by component role, not device class.

## 5. Component shape map

| Component | Proposed shape | Notes |
|---|---|---|
| Standard button | 8–12 dp | Depends on density and hierarchy |
| Compact tool button | 8 dp | Precision-oriented |
| Selected tool container | Same as button family | State must not cause layout shift |
| Text input | 8–12 dp | Border and clipping must align |
| Slider track | Custom capsule/track geometry | Handle is separate |
| Project thumbnail | 8–12 dp | Clip preview only |
| Project card | 12–16 dp | Avoid nested card framing |
| Inspector panel | 12–16 dp on exposed edges | Internal edges may remain square |
| Dialog | 16–20 dp | Consistent overlay family |
| Bottom sheet | 20 dp top corners as proposal | Bottom depends on edge-to-edge layout |
| Popover | 8–12 dp | Preserve anchor context |
| Tooltip | 4–8 dp | Compact, not card-like |
| Tag/chip | Pill or 8 dp | Choose by semantic purpose |
| Color swatch | 4–8 dp or circle | Separate from document color value |
| Selection handles | Geometry-specific | Not interface cards |

These are proposals, not measurements from external references. Component specifications may refine them with a documented reason.

## 6. Nested shapes and grouping

- Prefer one clear outer container rather than several nested rounded surfaces.
- When nesting is necessary, establish hierarchy through spacing, surface contrast, or a subtle divider before adding another border and radius.
- Avoid equal radii on nested surfaces when they create a stacked-card appearance.
- Align nested geometry so inner surfaces do not appear cramped against outer curves.
- Do not use a border around every row inside a bordered panel.
- Group controls with spacing and alignment before adding extra rounded backgrounds.

## 7. Borders, outlines, and shape agreement

- Background, border, and clipping geometry should use the same shape object or equivalent geometry when they must align.
- Focus rings must remain visible outside the control boundary where needed.
- Selected outlines should not change the measured size of a component.
- Use border thickness rules in Pixel-Measurements.
- Do not rely on radius or border alone to communicate selection.
- Clip pressed overlays to the control shape without clipping its focus indicator.

## 8. Clipping policy

Clipping is a functional decision, not an automatic consequence of rounded corners.

Clip when:
- an image thumbnail must stay inside its preview frame;
- a panel's content must respect its rounded outer boundary;
- a color preview must remain inside a swatch;
- an intentional reveal or mask is part of component behavior.

Do not clip when:
- a focus ring must extend outside the control;
- a shadow must render beyond component bounds;
- a drag handle or selection indicator intentionally overhangs;
- the canvas must show vector geometry beyond an interface container;
- an overlay needs to cross its parent's bounds.

Use separate layers/containers when content needs clipping but shadow or focus ring must remain uncut.

## 9. Canvas and artwork boundaries

- The artboard boundary is defined by the document and must not inherit panel/card radii.
- User-created rounded rectangles and paths are document geometry.
- Selection bounds and transform handles follow selected-object geometry.
- Canvas clipping is tied to viewport/artboard behavior, not the surrounding toolbar or inspector shape.
- Do not apply interface corner smoothing to exported artwork.
- Preview thumbnails may be clipped for presentation, but the source document must remain unchanged.

## 10. Adaptive behavior

- Keep semantic shape roles consistent across phones and tablets.
- A bottom sheet that becomes a side panel may change which edges are rounded, while retaining the same surface family.
- Avoid rounding every edge when a panel is docked against another surface.
- In split-screen and resized windows, prevent dialogs and clipping from causing content loss.
- Do not scale radii mechanically with screen density or window width.
- Keep touch-target geometry intact when visual containers become compact.
- Test portrait, landscape, multi-window, and foldable configurations where supported.

## 11. RTL behavior

Corner geometry is generally not directional. Do not mirror a shape merely because layout direction changes.

Directional asymmetry may be appropriate for a connected menu, anchored popover, or sheet attached to a control. In those cases resolve the anchor using layout direction, preserve the same semantic shape, verify LTR and RTL, and avoid hard-coded left/right assumptions.

## 12. Compose implementation guidance

Compose supports built-in shape types and custom Shape implementations. Use a Marlin-owned shape registry. The example is illustrative and does not import Material.

~~~kotlin
object MarlinShapes {
    val compactControl = RoundedCornerShape(8.dp)
    val standardControl = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(16.dp)
    val dialog = RoundedCornerShape(20.dp)
    val pill = RoundedCornerShape(50)
}
~~~

Implementation guidance:
- Use RoundedCornerShape or a custom Compose Shape where appropriate.
- Keep shape definitions centralized.
- Use the same shape for background, border, and clipping when they must align.
- Avoid creating new shape instances in hot drawing paths unnecessarily.
- Remember that clip changes what can draw outside bounds.
- Keep focus indication and shadow layers separate where clipping would hide them.
- Do not use Material shape classes or MaterialTheme.
- Add custom polygon/morphing dependencies only when the interaction truly needs them; review version, license, performance, and APK impact first.

Official Compose reference: https://developer.android.com/develop/ui/compose/graphics/shapes

## 13. Validation matrix

| Test | What to inspect |
|---|---|
| Compact phone | Controls remain precise, not over-rounded |
| Large phone | Cards and panels retain proportion |
| Tablet | Docked panel edges and dialog geometry |
| Portrait/landscape | Sheets and overlays adapt correctly |
| Light/dark themes | Shape boundaries remain perceptible |
| Arabic/RTL | Anchored surfaces and directional corners |
| Font scaling | Text does not clip inside rounded controls |
| Keyboard focus | Focus ring is not clipped |
| Shadows | Shadows are not unintentionally cut off |
| Canvas | Artboard and document geometry remain independent |
| Drag/reorder | Handles and overhanging affordances remain visible |

## 14. Acceptance checklist

- [ ] All radii are specified in dp.
- [ ] Radius values align with Pixel-Measurements or have an explicit reason to differ.
- [ ] No Material shape system is used.
- [ ] Compact, standard, large, pill, and circular roles are distinguished.
- [ ] Background, border, and clipping shapes agree where required.
- [ ] Focus rings and shadows are not accidentally clipped.
- [ ] User artwork and artboard geometry are independent of interface shapes.
- [ ] Responsive panels and sheets use intentional edge-specific rounding.
- [ ] RTL and font-scale behavior is tested.
- [ ] Values remain proposed until validated in Marlin.

## 15. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md)
- [Grid-and-Spacing.md](Grid-and-Spacing.md)
- [Colors.md](Colors.md)
- [Design-Tokens.md](Design-Tokens.md)
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md)

## 16. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established Marlin shape language, radius scale, component mapping, clipping, artwork separation, and adaptive behavior. |

**Validation note:** The radius scale is a Marlin proposal aligned with Pixel-Measurements. It has not yet been validated against all production components and device configurations.
