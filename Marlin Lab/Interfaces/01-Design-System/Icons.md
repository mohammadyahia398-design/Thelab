# ICONS
## Marlin Android — Lucide Iconography and Usage Specification

> **Role:** Selection, sizing, placement, accessibility, consistency, and implementation rules for Marlin icons.
> **Status:** Initial baseline. Marlin rendering sizes are proposed; Lucide source-design rules are attributed to Lucide.
> **Target:** Android phones and tablets; Kotlin + Jetpack Compose.
> **Approved icon family:** Lucide.
> **Restriction:** No Material Icons, Material Symbols, emoji, or unrelated icon packs.

---

## 1. Purpose

Icons are functional visual language. In Marlin they help users identify tools and actions in a dense creative workspace, but must never become decorative noise or replace clear interaction design.

This document covers Lucide source geometry, Android rendering, sizing, stroke consistency, naming, icon-only controls, accessibility, interaction states, RTL behavior, and implementation checks. It does not define the complete geometry of icon buttons; see Pixel-Measurements and the component specifications.

## 2. Non-negotiable rules

1. Lucide is the approved general-purpose icon family.
2. Never use Material Icons or Material Symbols.
3. Do not mix unrelated icon families in one interface.
4. Use an official Lucide icon when an appropriate one exists.
5. Never invent an icon name or assume it exists in the installed package.
6. Preserve Lucide visual construction; do not distort or independently redraw glyphs.
7. Do not change stroke weight for one icon merely to make it prominent.
8. Visible glyph size and touch-target size are separate.
9. Actionable icons require accessible names and focusable semantic controls.
10. Do not rely on icon color alone to indicate state.
11. Do not use icons without a clear purpose.
12. Do not add icons beside every text label automatically.
13. Keep document artwork symbols separate from interface icons.
14. Review license, maintenance, compatibility, and package impact before adding dependencies or assets.

## 3. Lucide source geometry

Lucide's published design guidance specifies:
- a 24 × 24 source canvas;
- a 1-unit safe zone from the canvas edge;
- a default 2-unit stroke;
- centered strokes;
- round caps and joins;
- consistent visual weight and low visual density.

These are Lucide source-coordinate conventions, not physical Android screen dimensions.

Official references:
- https://lucide.dev/contribute/icons/design-principles
- https://lucide.dev/guide/lucide/basics/sizing
- https://lucide.dev/guide/lucide/basics/stroke-width

### 3.1 Android rendering

For Marlin, render the standard Lucide artwork in a 24 dp × 24 dp box by default. Vector artwork scales into the Android layout size. Do not describe source SVG coordinates as physical Android pixels.

### 3.2 Stroke behavior

- Preserve Lucide's standard stroke appearance by default.
- Vector scaling may change apparent stroke thickness at different rendered sizes.
- Do not apply per-icon stroke adjustments to fix inconsistent visual weight.
- If a custom rendering pipeline exposes stroke control, validate the entire family at all approved sizes.
- Keep caps and joins consistent with Lucide.
- Avoid clipping the source safe area.

## 4. Approved Marlin icon-size scale

All values below are proposed Android rendering dimensions.

| Glyph size | Intended use | Guidance |
|---:|---|---|
| 16 dp | Inline metadata and subtle secondary indicators | Rare; never for primary tools |
| 20 dp | Compact controls, layer-row actions, secondary toolbar | Compact default |
| 24 dp | Primary toolbars, headers, navigation, standard actions | Main default |
| 28 dp | Emphasized action where 24 dp is insufficient | Contextual |
| 32 dp | Prominent feature action or larger control | Occasional |
| 40 dp | Empty-state illustration details or prominent standalone symbol | Not routine |
| 48 dp | Exceptional large icon artwork | Not a touch-target substitute |

### 4.1 Placement guide

| Marlin location | Starting glyph size |
|---|---:|
| Main application header | 24 dp |
| Primary toolbar | 24 dp |
| Secondary toolbar | 20 dp |
| Canvas tool controls | 20–24 dp |
| Layer-row actions | 20 dp |
| Property inspector controls | 20 dp |
| Dialog actions | 20–24 dp |
| Bottom navigation/action area | 24 dp |
| Small status indicator | 16 dp |
| Large empty state | 32–40 dp |

Use 24 dp by default. Change the size only when hierarchy, available space, and visual balance justify it.

## 5. Glyph, container, and target are different

An icon control has three geometries:

1. **Glyph box:** visible vector artwork, normally 20 or 24 dp.
2. **Visual container:** optional background, border, or selected-state surface.
3. **Interactive target:** complete clickable, focusable, accessible area.

Marlin baseline:
- default glyph: 24 dp;
- compact glyph: 20 dp;
- touch target: at least 48 dp × 48 dp wherever possible;
- target spacing: preferably 8 dp or more;
- glyph centered optically within the target.

A 24 dp glyph inside a 48 dp target is intentional. Do not shrink the target to match the icon.

Dense canvas toolbars must reorganize, scroll, group, or expose secondary actions in a contextual panel rather than overlap hit targets or create tiny touch areas.

## 6. Icon selection and semantic consistency

### 6.1 One meaning, one visual choice

- Use the same icon for the same action across Marlin.
- Do not use the same icon for unrelated actions in the same context.
- Prefer the most recognizable official Lucide glyph, not the most decorative one.
- When two meanings are easily confused, use a visible text label.
- Verify icon names against the exact Lucide version used by the app.

### 6.2 Naming registry

Maintain one project-level registry mapping semantic action names to verified Lucide identifiers.

| Semantic action | Candidate Lucide identifier | Verification |
|---|---|---|
| Undo | undo-2 | Verify package version |
| Redo | redo-2 | Verify package version |
| Search | search | Verify package version |
| Settings | settings | Verify package version |
| Layers | layers | Verify package version |
| Add | plus | Verify package version |
| Close | x | Verify package version |
| More actions | ellipsis | Verify package version |

This is a starting list, not proof that identifiers exist in a particular dependency version. Check the installed artifact before implementation.

### 6.3 Avoid ambiguous metaphors

For high-impact actions—delete, replace, flatten, merge, export, overwrite, unlink—pair the icon with a label in menus, dialogs, or contexts where the consequence may be unclear.

## 7. Labels and icon-only controls

Prefer an icon with a visible text label when:
- the action is unfamiliar;
- the icon has multiple common interpretations;
- the action is destructive or irreversible;
- the control appears in onboarding or a first-use flow;
- the user must distinguish similar tools;
- the action is central to the current workflow.

Icon-only controls may be appropriate in established toolbars when the symbol is recognizable in context, space is genuinely constrained, the control has an accessible name, and an explanation is available through tooltip/focus/tap.

Do not put labels under every toolbar icon automatically. Use labels where they improve recognition.

## 8. Accessibility

Follow Lucide accessibility guidance and Android accessibility semantics.

- Every actionable icon must be inside a semantic interactive component.
- Give icon-only actions a meaningful content description.
- Avoid duplicate announcements when a visible label already names the action.
- Decorative icons should not create redundant screen-reader output.
- Expose selected, checked, expanded, and disabled states semantically—not only visually.
- Provide keyboard focus and visible focus feedback.
- Maintain adequate icon/background contrast.
- Never use color alone to identify selected, active, invalid, or destructive states.
- Ensure targets are large enough; Marlin's Android touch baseline is in Pixel-Measurements.
- Test TalkBack traversal order and action names.

Lucide's accessibility page specifies a minimum 44 × 44 CSS-pixel target in its web context. Marlin's Android touch baseline is 48 dp as specified in Pixel-Measurements. Do not equate CSS px and dp.

Reference: https://lucide.dev/how-to/accessibility

## 9. Interaction states

| State | Icon treatment |
|---|---|
| Default | Standard semantic icon color |
| Hover | Subtle feedback where pointer input exists |
| Pressed | Immediate restrained feedback |
| Focused | Visible focus treatment around the control |
| Selected | Consistent selected container/indicator plus semantic state |
| Disabled | Reduced emphasis while remaining understandable |
| Loading | Progress representation only while the action is pending |
| Destructive | Destructive semantic color and clear label/context |

Do not recolor the same icon differently on every screen. Resolve state through shared tokens and component rules.

## 10. Icon usage by Marlin area

| Area | Icon policy |
|---|---|
| Studio | Recognizable project actions; label less familiar actions |
| Canvas | Prioritize tool recognition, stable placement, and target size |
| Toolbars | Consistent glyph sizes and spacing; group related actions |
| Shape Builder | Distinguish operation modes; do not rely on subtle glyph differences alone |
| Paths and Geometry | Pair abstract operations with labels or contextual help |
| Typography Editor | Familiar formatting symbols; full names in menus |
| Layers | Consistent visibility, lock, group, and reorder metaphors |
| Colors | Icons support the workflow; show actual color swatches separately |
| Effects | Make enabled state clear and provide effect names |
| Assets | Prefer useful thumbnails or file-type indicators when more informative |
| Export | Pair output-format symbols with explicit format names |
| Dialogs | Use icons sparingly; never let them compete with action text |
| Navigation | Keep destination icon and label consistent across window classes |

## 11. RTL and localization

- Icons representing physical direction may need mirroring in RTL; action identity icons usually do not.
- Do not mirror logos, artwork, undo/redo metaphors, or non-directional tools automatically.
- Test back/forward, indent/outdent, alignment, and directional navigation separately.
- Keep semantic action and accessibility description correct in Arabic and English.
- Do not encode locale differences by changing icon meaning.

## 12. Compose implementation guidance

Illustrative component contract; actual rendering depends on the verified Lucide Android/vector integration.

~~~kotlin
@Composable
fun MarlinIconAction(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    icon: @Composable () -> Unit,
) {
    // Provide a 48.dp minimum target.
    // Expose semantic click, selected, and enabled state.
    // Provide visible focus and pressed feedback.
    // Render a 20.dp or 24.dp Lucide glyph.
}
~~~

Implementation rules:
- Keep target size separate from glyph size.
- Use a reusable Marlin icon-action component where behavior is shared.
- Provide meaningful descriptions from the caller, not generic text such as "icon".
- Do not use Material IconButton or Material components.
- Avoid raster screenshots as production icons.
- Use vector resources or a verified Lucide-compatible integration.
- Check package version, license, and icon identifiers before dependency changes.

## 13. Quality review checklist

- [ ] Lucide is the only general-purpose interface icon family.
- [ ] No Material Icons or Material Symbols are present.
- [ ] Every identifier exists in the selected Lucide version.
- [ ] The same action uses the same icon consistently.
- [ ] Glyph size is distinct from interactive target size.
- [ ] Touch targets follow Pixel-Measurements.
- [ ] Icon-only actions have meaningful accessible names.
- [ ] Decorative icons do not create redundant announcements.
- [ ] Focus, selected, disabled, and destructive states are understandable.
- [ ] Contrast is checked in light and dark themes.
- [ ] RTL behavior is intentional, not blindly mirrored.
- [ ] Icons remain recognizable at actual rendered size.
- [ ] No icon dependency or asset has been added without review.

## 14. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md)
- [Colors.md](Colors.md)
- [Typography.md](Typography.md)
- [Grid-and-Spacing.md](Grid-and-Spacing.md)
- [Design-Tokens.md](Design-Tokens.md)
- [Shapes-and-Radii.md](Shapes-and-Radii.md)
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md)

## 15. References

- Lucide design principles: https://lucide.dev/contribute/icons/design-principles
- Lucide sizing: https://lucide.dev/guide/lucide/basics/sizing
- Lucide stroke width: https://lucide.dev/guide/lucide/basics/stroke-width
- Lucide accessibility: https://lucide.dev/how-to/accessibility
- Android Compose accessibility: https://developer.android.com/develop/ui/compose/accessibility

## 16. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established Lucide-only icon family, Android glyph scale, target separation, semantics, accessibility, RTL, and implementation guidance. |

**Validation note:** Each icon identifier and Android integration must be checked against the actual dependency version before implementation.
