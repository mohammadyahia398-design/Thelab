# TYPOGRAPHY
## Marlin Android — Interface Type System and Text Behavior Specification

> **Document role:** Defines the typographic system for Marlin's application interface, including font selection, hierarchy, text metrics, localization, Arabic/English behavior, accessibility, and adaptive layouts.
> **Status:** Initial design-system baseline — proposed styles and font choices require visual and device validation.
> **Target:** Android phones and tablets, Kotlin + Jetpack Compose.
> **Text-size unit:** sp only for interface text.
> **Spatial unit:** dp only for layout dimensions.
> **Design restriction:** No Material Design or Material 3 typography, components, tokens, or visual language.

---

## 1. Purpose and scope

Marlin is a professional visual-creation application. Its typography must make complex tools understandable without competing with the artwork. It must work across phones and tablets, portrait and landscape windows, Arabic and English, and different user font-scale settings.

This specification governs **application-interface typography**:

- screen titles and section headings;
- navigation labels and toolbar text;
- buttons, tabs, menus, and dialog actions;
- project names, layer names, asset names, and metadata;
- property labels, numeric controls, and inspector values;
- helper text, validation messages, tooltips, and accessibility labels;
- empty states, onboarding, and longer explanatory content.

It does **not** define the typography of the user's artwork. Text placed on the design canvas is document content and must follow the separate rules in Section 14.

Use this document with:

- [Pixel-Measurements.md](Pixel-Measurements.md) for component dimensions and measurement rules;
- [Grid-and-Spacing.md](Grid-and-Spacing.md) for responsive window and pane behavior;
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md) for mandatory project constraints.

## 2. Non-negotiable rules

1. Use **sp** for interface font sizes. Do not specify interface font sizes in dp or physical px.
2. Use **dp** for spatial layout dimensions: padding, margins, component sizes, offsets, and related geometry.
3. Never use Material typography, Material type-scale names as an implementation dependency, Material themes, or Material components.
4. Do not assume a font that looks good in English will render Arabic correctly.
5. Do not force Arabic and English into identical glyph metrics when their scripts have different visual requirements.
6. Do not use letter spacing designed for Latin uppercase text on Arabic shaping.
7. Do not truncate critical numeric values, units, error messages, or destructive-action labels without an explicit safe behavior.
8. Do not rely on color, weight, or capitalization alone to communicate meaning.
9. Do not use fixed-height text containers that clip when font scaling, localization, or font fallback changes line metrics.
10. Do not shrink text merely to fit a narrow phone or tablet pane. Reflow, wrap, abbreviate only when safe, or move secondary information.
11. Do not disable system font scaling globally.
12. Do not use the interface font as the default font for text objects on the design canvas.
13. Do not add a font dependency or bundle a font file without reviewing its license, language coverage, file size, variable-font axes, and maintenance implications.
14. Treat all numerical values in this document as **Marlin proposed baselines** unless explicitly labeled Android platform behavior.

## 3. Typography principles

### 3.1 Hierarchy before decoration

Use a small, deliberate set of text roles. Establish hierarchy through a controlled combination of size, weight, line height, spacing, and placement.

- Screen titles identify the current destination or task.
- Section headings divide meaningful groups.
- Body text explains or describes.
- Labels identify controls and properties.
- Values show the current setting or result.
- Supporting text provides secondary context.
- Micro labels are reserved for nonessential metadata in dense tool areas.

Do not create a new text style for every component. Reuse semantic roles and vary only when a real hierarchy or interaction need exists.

### 3.2 Quiet interface, prominent artwork

- Keep the canvas visually dominant.
- Use strong typography for important screen-level structure, not for every toolbar control.
- Avoid oversized headings inside precision editing panels.
- Keep numeric values easy to scan and compare.
- Avoid excessive bold text, all-caps labels, decorative italics, and multiple competing typefaces.
- Do not use typography to imitate another design system.

### 3.3 Consistency with flexibility

The same semantic role should remain recognizable across devices. Its container may reflow, wrap, or change arrangement, but the text should not be arbitrarily resized just because the window is wider.

## 4. Font-family strategy

### 4.1 Font-family roles

Marlin should begin with a restrained font strategy:

| Role | Policy |
|---|---|
| Primary interface family | One highly legible sans-serif family with complete required script coverage |
| Arabic interface fallback | A tested Arabic-capable sans-serif fallback with correct shaping and metrics |
| Latin fallback | A compatible sans-serif fallback for missing glyphs |
| Monospaced values | A monospaced family only where fixed-width character alignment improves scanning |
| Artwork fonts | User-selected/document fonts, separate from the application UI family |

A single family may cover Arabic and Latin sufficiently. If separate fallback families are needed, their x-height, weight, baseline, and perceived size must be visually balanced.

### 4.2 Candidate evaluation, not premature font selection

Do not lock a font family based on a name or a single English screenshot. Evaluate candidate families on actual Android devices and target scripts.

The evaluation set must include:

- Arabic connected letterforms in initial, medial, final, and isolated forms;
- Arabic diacritics and marks;
- Arabic numerals and Western digits;
- punctuation and parentheses in mixed-direction strings;
- Latin uppercase and lowercase;
- common symbols and mathematical operators used in design controls;
- bold and semibold weights;
- long project names and layer names;
- font fallback when a glyph is unavailable.

**Candidate direction:** Noto Sans Arabic is a reasonable Arabic UI candidate to test, not an approved final dependency. Compare it with the device's system sans-serif and any existing project font before choosing. Do not bundle it until the font license, exact files, language coverage, and project requirements have been reviewed.

### 4.3 Font weights

Use a limited weight set:

| Weight | Intended role | Marlin status |
|---|---|---|
| 400 — Regular | Body text, descriptions, most values | Proposed default |
| 500 — Medium | Control labels, tabs, selected navigation, emphasized values | Proposed |
| 600 — SemiBold | Screen titles, important section headings, primary emphasis | Proposed |
| 700 — Bold | Rare high-emphasis headings or critical short values | Context-dependent |

Avoid using 300/light for essential interface text, especially on dark surfaces or at small sizes. Avoid using 700 for every label. Confirm that the selected family actually provides the requested weight; do not assume synthetic bold is visually equivalent to a real font weight.

### 4.4 Variable fonts

If a variable font is considered:

- verify its supported axes and Android/Compose compatibility;
- use only axes that have a clear visual purpose;
- keep axis choices consistent across the interface;
- test fallback behavior and rendering on the minimum supported Android version;
- do not add a font solely because variable-font support is available.

## 5. Marlin interface type scale

The following scale is a **Marlin proposed baseline**, not an Android or Material type scale. It is intentionally authored for a professional creative editor.

| Style token | Font size | Suggested line height | Weight | Typical use |
|---|---:|---:|---:|---|
| `display` | 40 sp | 48 sp | 600 | Rare welcome or feature headline |
| `screenTitleLarge` | 32 sp | 40 sp | 600 | Major studio or destination heading |
| `screenTitle` | 28 sp | 36 sp | 600 | Standard screen title |
| `sectionTitle` | 22 sp | 30 sp | 600 | Main section heading |
| `subsectionTitle` | 18 sp | 26 sp | 600 | Panel and grouped-section heading |
| `emphasizedBody` | 16 sp | 24 sp | 500 | Important descriptions and prominent values |
| `body` | 14 sp | 21 sp | 400 | Default interface body and explanatory text |
| `bodyCompact` | 13 sp | 19 sp | 400 | Dense secondary descriptions |
| `controlLabel` | 13 sp | 18 sp | 500 | Tool, tab, and compact control labels |
| `controlValue` | 14 sp | 20 sp | 500 | Inspector values and editable settings |
| `supporting` | 12 sp | 17 sp | 400 | Secondary metadata and helper text |
| `micro` | 11 sp | 15 sp | 500 | Nonessential compact metadata only |

### 5.1 Scale rules

- `body` at 14 sp is the proposed default for normal interface reading.
- Use 16 sp for important explanatory text or content that needs stronger readability.
- Use 12 sp only for secondary information that is not essential to completing a task.
- Use 11 sp sparingly, never for primary navigation, essential control labels, warnings, or values needed to edit accurately.
- Do not use the smallest styles simply because a tablet or phone has a dense screen.
- A screen may use fewer styles than this table. The scale is a controlled set of options, not a checklist requiring every style.
- If a language or font family requires a different line height, document and validate the adjustment.

### 5.2 No automatic Material mapping

Do not map these tokens to Material `display`, `headline`, `title`, `body`, or `label` APIs. The names in this document are Marlin-owned semantic tokens. Implement them using Marlin's own style definitions and ordinary Compose text APIs.

## 6. Line height, baseline, and paragraph behavior

### 6.1 Line-height guidance

The line heights in Section 5 are proposed values. Their purpose is to preserve legibility and predictable rhythm, not to force every font to identical metrics.

- Use the table as a starting point for the selected font.
- Test Arabic and Latin separately; Arabic marks and ascenders/descenders may need additional room.
- Avoid clipping diacritics, accents, or glyph descenders.
- Do not use negative padding to force text into a visually tight container.
- Let multiline content determine its required height.
- Keep labels vertically centered only when the control's interaction and font metrics support it.

### 6.2 Paragraph spacing

- Separate paragraphs through layout spacing rather than repeated blank lines.
- Keep related sentences in the same paragraph.
- Use a consistent paragraph gap in explanatory surfaces.
- Avoid long uninterrupted paragraphs in narrow inspector panes.
- Prefer concise helper text with a clear action or explanation.

### 6.3 Compose font padding

Jetpack Compose's text font-padding behavior depends on the Compose version and configuration. Compose documentation notes that `includeFontPadding` defaults to false starting with Compose BOM 2024.01.01.

Marlin must not rely on an assumed default without checking the actual Compose version used by the app.

- Choose and document the font-padding policy centrally.
- Test the result with Arabic marks, Latin accents, and mixed-script strings.
- If using `LineHeightStyle` trimming, verify the required font-padding configuration and test first-line and last-line behavior.
- Do not apply arbitrary per-component offsets to compensate for inconsistent text metrics.

Official reference: [Style paragraph — Jetpack Compose](https://developer.android.com/develop/ui/compose/text/style-paragraph).

## 7. Letter spacing and shaping

### 7.1 Letter spacing

Letter spacing is not a decorative setting to apply uniformly.

- Keep default tracking neutral unless the selected font and role require a small adjustment.
- Avoid positive tracking on Arabic connected text; it can damage the visual relationship between joined letters.
- Do not apply Latin uppercase tracking to Arabic labels.
- Use extra spacing only for a documented Latin-specific treatment, such as a short uppercase category marker, and test it at the actual rendered size.
- Do not use letter spacing to compensate for a font family that is too wide or poorly matched.

### 7.2 Script shaping

Arabic is a joining script. Preserve shaping, ligatures, diacritics, and contextual letter forms. Never split a word into independently rendered characters to control layout.

- Use platform text shaping.
- Do not manually reverse Arabic strings.
- Do not reverse arrays of words to simulate RTL.
- Do not insert directional marks casually as a visual workaround.
- Test punctuation, parentheses, numerals, and embedded Latin strings in their actual sentence context.

## 8. Arabic, English, RTL, and bidirectional text

Marlin must treat Arabic and English as first-class interface languages.

### 8.1 Layout direction versus text direction

These are related but different concepts:

- **Layout direction** determines the logical start and end of interface arrangements.
- **Text direction** determines the ordering and shaping of characters inside a text run.

Do not assume every text element has the same direction as the surrounding screen. An Arabic interface can contain an English file name, a URL, a hex color, a vector expression, or a numeric value that must remain readable in its proper direction.

### 8.2 Compose layout rules

- Prefer logical `start` and `end` alignment over hard-coded left and right placement for directional interface content.
- Let Compose use locale-aware layout direction where appropriate.
- Set an explicit text direction only when the content's semantics require it.
- Keep code, URLs, file paths, hex values, and other inherently LTR strings in a deliberate LTR text run.
- Do not mirror artwork, canvas coordinates, geometry, or tool semantics simply because the interface is RTL.
- Distinguish directional navigation controls from non-directional tools; not every icon should be mirrored.

Official reference: [Localize the UI with Translations Editor — Android Developers](https://developer.android.com/studio/write/translations-editor).

### 8.3 Mixed-direction content test set

Validate strings such as:

- Arabic sentence with an English product name.
- Arabic layer name containing Latin letters and digits.
- English sentence containing Arabic user-generated text.
- Arabic label followed by a numeric value and unit.
- File path or URL displayed inside an Arabic dialog.
- Parentheses, brackets, slash, colon, decimal point, plus/minus, and percentage around mixed-direction text.
- Hex color value such as `#E01A4F`.
- Vector expression and coordinate pairs.

Do not judge bidirectional correctness from isolated words alone.

### 8.4 Arabic copy quality

- Use correct Arabic spelling and punctuation.
- Avoid forcing Arabic labels into English abbreviations.
- Keep labels concise without removing meaning.
- Do not use decorative kashida or manual elongation to make text fill a row.
- Avoid unnecessary diacritics in ordinary UI copy; preserve them where they are meaningful or needed for clarity.
- Verify Arabic numerals, decimal separators, and units according to the active locale and the intended technical context.

## 9. Numeric and technical typography

Marlin exposes precise values for geometry, dimensions, transforms, opacity, stroke width, rotation, and export settings. These values need excellent scanability.

- Keep numeric values visually distinct from descriptive labels.
- Align comparable numeric values consistently within a column or property group.
- Use tabular numerals when the chosen font and Compose implementation support them and the values are compared vertically.
- Do not force a monospaced font for all numeric content; use it only when fixed-width alignment materially helps.
- Keep units adjacent to their values with an unambiguous separation.
- Preserve meaningful signs, decimal precision, and negative values.
- Do not truncate a numeric value if doing so could change the user's understanding of the setting.
- Keep the minus sign, decimal separator, percent sign, and unit in a predictable relationship under RTL and LTR.
- Test values with different digit widths and locale-specific formatting.

Example semantic presentation:

| Content | Typography behavior |
|---|---|
| Property label | `controlLabel` |
| Editable numeric value | `controlValue` |
| Unit suffix | Same baseline and readable relationship to the value |
| Disabled value | Reduced emphasis, but still legible |
| Validation error | Clear text plus a non-color status cue |

## 10. Text behavior across phones and tablets

Typography must remain stable while its layout adapts to available window size.

### 10.1 Compact phone windows

- Keep screen titles concise.
- Allow long titles to wrap or use a deliberate compact title treatment.
- Avoid putting multiple long labels in one toolbar row.
- Move secondary descriptions into a detail surface when the row becomes too dense.
- Allow project names and layer names to use more than one line when that improves identification.
- Do not reduce the base font scale just to fit more controls.

### 10.2 Medium and expanded windows

- Use additional width to improve grouping and expose useful supporting descriptions.
- Do not increase every font size just because the screen is larger.
- Keep panel headings, labels, and values consistent with the semantic type scale.
- Avoid long text lines across an entire tablet; constrain reading-oriented content to a useful measure.
- Use additional room for clearer separation and more information, not oversized text by default.

### 10.3 Large windows and multi-pane editors

- Keep text hierarchy consistent across panes.
- Avoid excessively long line lengths in settings, help, and explanatory content.
- Use truncation only where the full text remains available through a safe secondary interaction.
- Ensure that side panels do not force labels or values into unreadable narrow columns.
- If a panel becomes narrow, reflow label/value pairs vertically or move secondary metadata.

### 10.4 Responsive text is not arbitrary resizing

Do not create separate unrelated font scales for phone and tablet. Use the same semantic styles as the baseline; change arrangement, wrapping, available width, and visibility first. A documented style adjustment is acceptable only when it improves a real task and passes accessibility checks.

## 11. Font scaling and accessibility

### 11.1 Respect system font scaling

Android supports user-controlled font scaling, including nonlinear scaling behavior on modern versions. Do not assume that a font-scale multiplier maps linearly to the apparent size of every text style.

- Use sp for interface text.
- Do not override or cap the user's system font scale globally.
- Do not calculate text size by multiplying a dp value manually.
- Let containers grow or reflow when text becomes larger.
- Avoid fixed-height labels and buttons that clip.
- Test large font settings on every major screen category.
- Keep critical actions, values, warnings, and errors visible and understandable.

Official reference: [Support user-scalable content — Jetpack Compose](https://developer.android.com/develop/ui/compose/accessibility/scalable-content).

### 11.2 Accessibility minimums and Marlin policy

Android accessibility guidance recommends scalable text and discusses a 12 sp minimum for body text in its design guidance. Marlin's proposed normal body size is 14 sp. The 12 sp supporting style is reserved for secondary information; 11 sp micro text is exceptional and nonessential.

Do not interpret a nominal size as proof of readability. Actual legibility depends on font design, contrast, weight, display conditions, and user settings.

### 11.3 Contrast and non-text cues

- Validate text contrast against the actual surface color in every theme.
- Do not rely on low-opacity text for essential information.
- Do not use color alone to indicate errors, success, selection, or disabled states.
- Pair status color with wording, shape, icon, or another distinguishable cue.
- Check thin font weights on dark surfaces and low-brightness displays.

Official reference: [Accessibility — Android design guidance](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility).

## 12. Truncation, wrapping, and overflow

### 12.1 Safe truncation

Truncation is acceptable only when it does not remove information needed to act safely.

Potentially truncatable:
- long project titles in a compact card, if the full title is available on the detail screen;
- long layer names in a constrained row, if the full name is accessible through selection or editing;
- secondary metadata.

Do not truncate:
- numeric property values;
- units or precision-critical settings;
- destructive-action labels;
- validation errors;
- file extensions when they distinguish formats;
- text whose omission changes the meaning of a warning or instruction.

### 12.2 Wrapping

- Prefer wrapping for explanatory text and long names where vertical space is available.
- Avoid wrapping short control labels into awkward two-line fragments.
- Keep label/value relationships understandable when they wrap.
- Use minimum row heights rather than fixed heights for variable text.
- Re-check wrapping in Arabic, English, and mixed-script strings.

### 12.3 Ellipsis

Use ellipsis only as a visible indication that content is shortened. Ensure the full value can be inspected or edited through an obvious interaction. Do not use ellipsis as a substitute for an accessible label.

## 13. Text roles by Marlin interface area

| Interface area | Primary typography | Supporting typography | Notes |
|---|---|---|---|
| Studio/project gallery | `screenTitle`, `body` | `supporting` | Project names must remain identifiable |
| Project creation | `screenTitle`, `controlLabel` | `supporting` | Dimensions and units must be unambiguous |
| Canvas workspace | `controlLabel`, `controlValue` | `supporting` | Artwork remains dominant |
| Primary toolbar | `controlLabel` when labels are present | — | Icon-only actions need accessible descriptions |
| Secondary/contextual toolbar | `controlLabel` | `supporting` | Avoid excessive text density |
| Layers panel | `body`, `controlLabel` | `supporting` | Names, nesting, and states must remain clear |
| Properties inspector | `controlLabel`, `controlValue` | `supporting` | Numeric alignment is important |
| Typography editor controls | `controlLabel`, `controlValue` | `supporting` | Distinguish UI labels from font previews |
| Color and effects panels | `controlLabel`, `controlValue` | `supporting` | Preserve units and numeric precision |
| Dialogs and sheets | `subsectionTitle`, `body` | `supporting` | Actions must remain readable at large font scale |
| Menus and contextual actions | `body` | — | Avoid tiny menu labels |
| Empty states and onboarding | `sectionTitle`, `body` | `supporting` | Keep instructions concise and actionable |

This mapping is a role guide, not a rigid rule. The content and task determine the final style.

## 14. Canvas typography is a separate system

The text the user creates on the canvas is artwork—not application-interface text.

Never apply the interface type scale in Section 5 to the user's document text.

Canvas text must have its own document model and editing behavior, including as appropriate:

- font family and font file/reference;
- font weight and style;
- font size in the document's own unit system;
- line height and paragraph spacing;
- letter spacing and word spacing;
- text alignment and direction;
- baseline, rotation, and transform;
- text-on-path behavior;
- font availability and substitution;
- embedding, outlining, or licensing behavior during export.

### 14.1 Unit separation

- Interface text sizes use **sp**.
- Canvas text sizes use the document's explicitly defined design-unit system.
- Do not silently convert a document font size into sp.
- Do not let Android accessibility font scaling change the actual artwork.
- Canvas zoom changes the viewport presentation of artwork; it must not mutate the document's stored typography values.

### 14.2 Font previews

The typography editor may show a preview of the selected artwork font. Keep the preview visually distinct from interface labels and controls. A missing font must be clearly identified; do not silently substitute a visually unrelated typeface without communicating the substitution.

## 15. Compose implementation guidance

This section describes implementation direction, not a dependency mandate.

- Define Marlin-owned semantic text-style tokens in one centralized, non-Material typography system.
- Use ordinary Compose text APIs and custom Marlin components.
- Keep font family, weight, size, line height, letter spacing, and direction decisions explicit where needed.
- Use `sp` for interface font sizes.
- Use `start` and `end` for directional layout alignment.
- Use content-aware sizing and wrapping rather than fixed-height text containers.
- Check the actual Compose version before relying on defaults such as font padding.
- Use locale-aware shaping and formatting; do not manually reorder script characters.
- Keep the UI font system independent from the canvas document font system.
- Avoid adding a typography framework or font dependency without a concrete need and a license/maintenance review.
- Do not import Material typography APIs or use a Material theme as a container for Marlin's styles.

## 16. Validation matrix

Typography is not validated by checking one English screen on one phone. Test the actual application screens with representative scripts, window sizes, font scales, and content.

| Test case | What to verify |
|---|---|
| Arabic UI on compact phone | Connected shaping, wrapping, no clipped marks, logical alignment |
| English UI on compact phone | Consistent hierarchy and no clipped labels |
| Arabic UI on tablet | Balanced line lengths and pane labels |
| English UI on tablet | No uncontrolled stretching or oversized text |
| Mixed Arabic/English text | Correct bidirectional ordering and punctuation |
| Long project and layer names | Safe wrapping/truncation and access to full text |
| Numeric properties | Stable digit alignment, signs, decimals, and units |
| Large system font scale | No clipped text, hidden actions, or unusable controls |
| Bold/semibold weights | Correct font files and no unexpected synthetic weight |
| Dark and light surfaces | Adequate contrast and legibility |
| Font fallback | Missing glyphs do not break baseline, line height, or shaping |
| Canvas text preview | Document font and size remain separate from UI typography |
| Orientation and window resize | Text reflows without losing editing state |
| Keyboard visible | Focused fields and validation messages remain visible |

### 16.1 Acceptance checklist

- [ ] Interface font sizes use sp only.
- [ ] Layout dimensions use dp only.
- [ ] Marlin semantic styles are independent of Material typography.
- [ ] Primary interface family and fallback are documented after actual evaluation.
- [ ] Arabic shaping and mixed-direction strings are tested.
- [ ] English and Arabic weights look balanced.
- [ ] No arbitrary Latin tracking is applied to Arabic.
- [ ] Long labels and names have safe wrapping or truncation behavior.
- [ ] Numeric values and units remain unambiguous.
- [ ] Font scaling is respected without global caps.
- [ ] Text containers do not clip at supported font scales.
- [ ] Contrast and non-color status cues are checked.
- [ ] Phone and tablet layouts use the same semantic hierarchy and adapt their arrangement.
- [ ] Canvas typography is independent from interface typography.
- [ ] Font licenses and bundled assets are reviewed before dependency changes.
- [ ] Tests cover real screens and representative devices before the system is marked validated.

## 17. Official references

These sources support Android and Compose behavior. They do not define Marlin's proposed type scale, font choice, or visual identity.

1. [Work with fonts — Jetpack Compose](https://developer.android.com/develop/ui/compose/text/fonts)
   - Font families, font weights, variable fonts, and downloadable font considerations.
2. [Style paragraph — Jetpack Compose](https://developer.android.com/develop/ui/compose/text/style-paragraph)
   - Line height, font padding, paragraph styling, and line-height alignment.
3. [Support user-scalable content — Jetpack Compose](https://developer.android.com/develop/ui/compose/accessibility/scalable-content)
   - Font scaling and user-scalable content behavior.
4. [Localize the UI with Translations Editor — Android Developers](https://developer.android.com/studio/write/translations-editor)
   - RTL support, Compose layout direction, text direction, and pseudolocale testing.
5. [Support different languages and cultures — Android Developers](https://developer.android.com/training/basics/supporting-devices/languages)
   - Localization, RTL scripts, and bidirectional formatted text.
6. [Accessibility — Android design guidance](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility)
   - Scalable text, legibility, and contrast guidance.

## 18. Related documents

- [Pixel-Measurements.md](Pixel-Measurements.md) — spatial dimensions, component measurements, and touch targets.
- [Grid-and-Spacing.md](Grid-and-Spacing.md) — responsive layouts across phones, tablets, and window sizes.
- [Colors.md](Colors.md) — interface color system.
- [Design-Tokens.md](Design-Tokens.md) — shared semantic token architecture.
- [Icons.md](Icons.md) — Lucide icon usage and accessibility.
- [Shapes-and-Radii.md](Shapes-and-Radii.md) — interface geometry and corner treatments.
- [Elevation-and-Shadows.md](Elevation-and-Shadows.md) — visual depth and layering.
- [CLAUDE-INSTRUCTIONS.md](../00-START-HERE/CLAUDE-INSTRUCTIONS.md) — mandatory project constraints and source-handling rules.

Do not assume a planned document exists until it has been created and verified.

## 19. Change log

| Version | Status | Change |
|---|---|---|
| 1.0 | Initial baseline | Established Marlin interface type scale, Arabic/English rules, font strategy, accessibility, responsive behavior, and canvas typography separation. |

---

**Validation note:** This is an initial typography specification. The proposed sizes, weights, line heights, and candidate font family have not yet been validated against every Marlin screen, the final font assets, or the full range of target devices and font-scale settings. Do not describe them as production-validated until those checks have been completed.
