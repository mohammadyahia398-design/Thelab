# Typography

Typography contracts for editable vector text, independent from Material typography.

- \`MarlinTextStyle\`: family, weight, style, font size, line height, tracking and uppercase behavior.
- \`TextBoxSpec\`: document-space frame, insets, alignment and overflow policy.
- \`shrinkFontSizeToFit\`: deterministic binary search driven by the host's real text measurement callback.
- Font sizes and line heights use sp. Text-frame geometry and insets use document units.

Character-count line estimates are hints only. Real layout must use Compose text measurement / paragraph APIs and account for glyph shaping, font fallback, bidi, line breaking and glyph bounds. Preserve editable text and font metadata; do not rasterize text during normal editing.
