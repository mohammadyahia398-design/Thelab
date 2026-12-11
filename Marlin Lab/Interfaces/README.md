# Marlin Interfaces — Source Library

This directory is the interface-source collection for Marlin Lab.

## Scope of this first pass

This pass contains original, unmodified interface source files from VectorCraft, grouped by the interface area they implement. The source files are copied verbatim; only their destination paths are organized. No visual properties, styling values, layout rules, or behavior were edited.

## Current source set

| Marlin area | Preserved source file |
|---|---|
| Studio / app view | [VectorCraft app view](02-Studio/VectorCraft/crates/ui-egui/src/app/view.rs) |
| Studio / home surface | [VectorCraft canvas home](02-Studio/VectorCraft/crates/ui-egui/src/canvas/home.rs) |
| Canvas host | [VectorCraft canvas](03-Canvas/VectorCraft/crates/ui-egui/src/canvas.rs) |
| Canvas selection widgets | [Selection widgets](03-Canvas/VectorCraft/crates/ui-egui/src/canvas/selection_widgets.rs) |
| Canvas panes | [Canvas panes](03-Canvas/VectorCraft/crates/ui-egui/src/canvas/panes.rs) |
| Toolbar | [Canvas task bar](04-Toolbars/VectorCraft/crates/ui-egui/src/canvas/task_bar.rs) |
| Context menu | [Canvas context menu](13-Panels-and-Dialogs/VectorCraft/crates/ui-egui/src/canvas/context_menu.rs) |

## Important technical boundary

These files belong to VectorCraft's Rust + egui application. They are preserved as source references, not presented as plug-and-play Android Compose components. Their imports, framework contracts, state types, and supporting modules remain upstream dependencies. Claude should inspect the source and its call graph before attempting any port; it must not silently rewrite the originals.

## Current design-system documents

The initial Marlin interface design-system baseline is documented separately:
- [Design tokens](01-Design-System/Design-Tokens.md)
- [Pixel measurements](01-Design-System/Pixel-Measurements.md)
- [Grid and spacing](01-Design-System/Grid-and-Spacing.md)
- [Typography](01-Design-System/Typography.md)
- [Colors](01-Design-System/Colors.md)
- [Icons — Lucide](01-Design-System/Icons.md)
- [Shapes and radii](01-Design-System/Shapes-and-Radii.md)
- [Elevation and shadows](01-Design-System/Elevation-and-Shadows.md)

The supplied template collection has a separate [33-entry 60–30–10 color study](09-Colors-and-Palettes/Template-Color-Studies.md). These are reference recommendations, not Marlin theme tokens.

These documents contain proposed Marlin specifications unless a value is explicitly identified as an observed source value or official platform guidance. They are not production-validated until the documented validation work is completed.

## Design and measurement policy for later analysis

- Do not apply Material Design or Material 3.
- Do not change the visual appearance of copied source files.
- Any future layout/spacing analysis must be documented separately from the source.
- Marlin's Android measurement documentation uses dp for spatial dimensions; text sizing uses sp.
- Do not convert or replace upstream numeric values inside preserved source files.

## Provenance and licensing

See [VectorCraft source map and license notes](16-Reference-Code/VectorCraft/SOURCE-MAP.md). The upstream repository provides MIT and Apache-2.0 license texts. Preserve both license files with this copied source set.
