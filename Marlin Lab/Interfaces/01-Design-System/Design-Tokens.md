# DESIGN TOKENS
## Marlin Android — Semantic Design-Token Architecture

> **Role:** Shared naming, ownership, structure, and lifecycle for Marlin interface design decisions.
> **Status:** Initial architecture baseline. Names and example values are proposals until implemented and validated.
> **Target:** Android phones and tablets; Kotlin + Jetpack Compose.
> **Units:** dp for spatial dimensions; sp for interface text.
> **Restriction:** No Material Design, Material 3, Material token names, themes, schemes, or component defaults.

---

## 1. Purpose and scope

Design tokens are named design decisions. They prevent Marlin from becoming a collection of unrelated values and allow the interface to evolve consistently across screens, themes, and window sizes.

This specification defines token principles, naming, categories, theme behavior, relationships to specialized documents, implementation guidance, and change control. It does not finalize every color, font, measurement, radius, or shadow. The specialized design-system documents remain authoritative for their domains.

## 2. Authority and source of truth

Use this hierarchy:

1. **Specialized specification** defines the design decision for its domain.
2. **Semantic token** gives that decision a stable implementation name.
3. **Component specification** explains how a component consumes the token.
4. **Screen specification** explains where and why the component appears.

Examples:
- Space tokens must agree with Grid-and-Spacing and Pixel-Measurements.
- Color tokens must agree with Colors.md.
- Typography tokens must agree with Typography.md.
- Shape tokens must agree with Shapes-and-Radii.md.
- Elevation and shadow tokens must agree with Elevation-and-Shadows.md.

If two documents conflict, do not silently choose one. Record the conflict, resolve it in the specialized document, and update dependent references.

## 3. Non-negotiable rules

1. Tokens are Marlin-owned. Never import Material token systems or rename Material tokens.
2. Prefer semantic names over raw values or visual descriptions.
3. Centralize repeated values; do not scatter literals through screen code.
4. A token must have one clear meaning and documented role.
5. Do not create a token for every one-off value. Use one when it is reused, semantically important, or expected to change as a system.
6. Do not use token names to conceal unvalidated assumptions.
7. Keep interface tokens separate from user document and artwork data.
8. Keep platform/system values—such as insets, density, font scale, and window size—dynamic.
9. Never shrink an interactive target because its visible glyph is small.
10. Avoid circular aliases and unnecessary abstraction.
11. Do not create theme-specific names where one semantic role can express the intent.
12. Keep the no-Material constraint in code, dependencies, examples, and visual references.

## 4. Three-layer token architecture

### 4.1 Primitive tokens

Raw reusable values with no component-specific meaning: neutral color values, spacing steps, type sizes, radius values, or shadow parameters. Keep this layer limited.

### 4.2 Semantic tokens

Names that describe what a value means in the interface. These are the preferred interface between the design system and UI code.

Examples:
- color.surface.workspace
- color.text.primary
- space.panel.inset
- type.control.label
- shape.panel.standard
- shadow.overlay

### 4.3 Component tokens

Use only when a component has a genuinely distinct need that cannot be expressed clearly with an existing semantic role.

Examples:
- component.colorPicker.swatch.border
- component.layerRow.selected.indicator
- component.canvasToolbar.item.gap

Component tokens should reference semantic tokens or approved primitives. Do not create them merely to duplicate existing roles.

## 5. Naming convention

Use lowercase dot-separated names.

Recommended pattern: category.role.variant.state. Not every segment is required. Keep names short but unambiguous.

| Good | Avoid | Reason |
|---|---|---|
| color.surface.panel | gray800 | Role is clearer than hue |
| space.toolbar.gap | gap7 | Context is explicit |
| shape.dialog.standard | rounded16 | Component role is explicit |
| shadow.overlay | shadow2 | Layer intent is explicit |
| type.control.label | fontSmall | Text purpose is explicit |

Avoid color names as the only semantic identifier, device marketing labels, vague terms, duplicate synonyms, and embedding current numeric values in token names.

## 6. Token categories

### 6.1 Color

Use Colors.md as the authority. Example roles:
- color.surface.workspace
- color.surface.panel
- color.surface.overlay
- color.text.primary
- color.text.secondary
- color.icon.primary
- color.border.subtle
- color.accent.primary
- color.state.selected
- color.status.error

Theme-specific values may differ, but the semantic role remains stable.

### 6.2 Spatial dimensions

Use dp for Android spatial values. Example roles:
- space.inline.xs
- space.inline.sm
- space.section.md
- space.panel.inset
- size.icon.default
- size.target.minimum
- size.toolbar.height
- size.panel.minimumWidth

Use Grid-and-Spacing and Pixel-Measurements as the value authorities.

### 6.3 Typography

Use sp for interface font size. Example roles:
- type.screen.title
- type.section.title
- type.body.primary
- type.control.label
- type.metadata
- type.numeric.value

Typography tokens may also carry line height, weight, letter spacing, and family role where the implementation model supports them. See Typography.md.

### 6.4 Iconography

Example roles:
- icon.size.inline
- icon.size.compact
- icon.size.default
- icon.size.prominent
- icon.stroke.default
- icon.color.primary
- icon.color.secondary

Lucide source geometry is not an Android dp token. See Icons.md.

### 6.5 Shapes

Example roles:
- shape.control.compact
- shape.control.standard
- shape.card.standard
- shape.panel.standard
- shape.dialog.standard
- shape.sheet.top
- shape.pill

See Shapes-and-Radii.md. Do not round the artboard, paths, or user artwork because an interface token exists.

### 6.6 Elevation and shadows

Example roles:
- layer.content
- layer.panel
- layer.floatingControl
- layer.overlay
- shadow.floatingControl
- shadow.overlay

Drawing order and shadow appearance are separate concerns. See Elevation-and-Shadows.md.

### 6.7 Motion — reserved

Motion tokens may be added later when Marlin's interaction and animation system is documented. Do not invent a full motion system here. Future motion tokens must define duration, easing, reduced-motion behavior, and the interaction they support.

## 7. Evidence and validation status

Every token must have an explicit evidence status.

| Status | Meaning |
|---|---|
| Official platform guidance | Directly supported by current Android or accessibility documentation |
| Library specification | Defined by an external library such as Lucide |
| Measured reference | Measured from an identifiable source at a known scale |
| Marlin proposed | Recommendation awaiting validation |
| Validated in app | Implemented and tested in Marlin on documented configurations |
| Deprecated | Retained temporarily for migration; not for new work |

A proposal is not validated merely because it looks correct in a mockup.

## 8. Theme strategy

- Keep semantic token names stable across light and dark themes.
- Store theme-specific values as mappings for the same role.
- Do not create unrelated names for the same meaning in different themes.
- Check text, icon, border, focus, selection, and status contrast in each theme.
- User artwork colors must never be remapped by the interface theme.
- Theme changes must not alter document colors or export output.

## 9. Responsive tokens

Do not duplicate the entire token set for phones and tablets. Prefer semantic roles with layout-aware values.

A compact toolbar and expanded toolbar may use different dimensions, but the role remains the same. Breakpoints must use available window dimensions, not device labels. System insets and font scale remain runtime inputs.

Document responsive variants only when behavior truly changes. Avoid phoneRadius/tabletRadius-style names without a clear tested need.

## 10. Token lifecycle

1. Identify a repeated or important design decision.
2. Check whether an existing token already covers the role.
3. Consult the specialized design-system document.
4. Define a semantic name and evidence source.
5. Record theme and responsive behavior where relevant.
6. Validate the token in consuming components.
7. Add or update examples and tests.
8. Deprecate old names carefully; never silently repurpose them.

## 11. Compose implementation guidance

The following is illustrative architecture, not a mandate to modify the application in this task.

~~~kotlin
@Immutable
data class MarlinColorTokens(
    val workspace: Color,
    val panel: Color,
    val overlay: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentPrimary: Color,
)

@Immutable
data class MarlinShapeTokens(
    val controlStandard: Shape,
    val panelStandard: Shape,
    val dialogStandard: Shape,
)

@Immutable
data class MarlinDimensions(
    val toolbarHeight: Dp,
    val panelInset: Dp,
    val iconSize: Dp,
    val minimumTouchTarget: Dp,
)
~~~

Implementation rules:
- Keep definitions in a Marlin-owned package.
- Expose immutable values to composables.
- Do not use MaterialTheme or Material color, typography, or shape schemes.
- Keep document-model colors outside UI tokens.
- Resolve theme and window-dependent values at a clear boundary.
- Do not create a universal object that mixes document data, app state, system insets, and visual styles.

## 12. Governance and review

Every token change must answer:
- What role does it serve?
- Why is an existing token insufficient?
- Which screens and components consume it?
- Does it affect light/dark themes or compact/expanded layouts?
- Have contrast, touch geometry, or artwork separation changed?
- Which specialized documents must be updated?
- Is the previous token deprecated or still valid?

## 13. Acceptance checklist

- [ ] Every token has one semantic role.
- [ ] No Material token names or systems are used.
- [ ] Specialized documents remain authoritative for their domains.
- [ ] Repeated raw values are not scattered through components.
- [ ] User artwork/document data is not stored in interface tokens.
- [ ] Theme variants preserve semantic meaning.
- [ ] Responsive variants use available window size.
- [ ] Evidence status is explicit.
- [ ] Deprecated tokens have a migration path.
- [ ] Tokens are validated in real components before being called production-ready.

## 14. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md)
- [Grid-and-Spacing.md](Grid-and-Spacing.md)
- [Typography.md](Typography.md)
- [Colors.md](Colors.md)
- [Icons.md](Icons.md)
- [Shapes-and-Radii.md](Shapes-and-Radii.md)
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md)
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md)

## 15. References

- Compose modifiers: https://developer.android.com/develop/ui/compose/modifiers
- Compose graphics: https://developer.android.com/develop/ui/compose/graphics/draw/overview
- Lucide design principles: https://lucide.dev/contribute/icons/design-principles

## 16. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established semantic token architecture, naming, evidence labels, theme behavior, lifecycle, and governance. |

**Validation note:** This defines the token architecture. It does not claim that Marlin has implemented or validated a production token package.
