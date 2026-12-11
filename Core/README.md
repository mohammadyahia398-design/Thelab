# Core

Shared visual foundations for all Marlin code-library features.

## Files
- `MarlinVisuals.kt`: semantic palette, spacing scale, shape roles, Lucide identifiers, and strict icon-registry lookup.

## Icon policy
Lucide is the only approved icon family. The host app injects its Lucide `ImageVector` values through `MarlinIconRegistry`. Missing mappings fail fast instead of silently displaying emoji, text substitutes, or icons from another family.

## Design policy
- No Material Design or Material 3 tokens, themes, components, or defaults.
- Keep spacing in dp and text sizing in sp.
- Feature components consume semantic palette roles; they do not hardcode brand colors.
- Palette values in this starter are working defaults and must be reconciled with the approved Marlin color system before production.
