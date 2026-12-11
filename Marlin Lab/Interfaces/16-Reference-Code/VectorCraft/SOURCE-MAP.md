# VectorCraft — Interface Source Map

## Upstream project

- Repository: https://github.com/mohammadyahia398-design/vectorcraft
- Upstream project: VectorCraft, a Rust vector-art application.
- Upstream UI framework: egui, with the project's own UI abstractions and application modules.
- Source ref used for this import: `main` at the time of retrieval (2026-12-11).
- License files copied unchanged: [MIT](LICENSE-MIT) and [Apache-2.0](LICENSE-APACHE).

## Imported files — preserved verbatim

| Marlin grouping | Original upstream path | Source blob |
|---|---|---|
| Studio / app view | `crates/ui-egui/src/app/view.rs` | `a1ab70c78880650a3150ec6dedb430579f9d9aa7` |
| Studio / home surface | `crates/ui-egui/src/canvas/home.rs` | `5034e23f17b8d97ba23e2e6af6a3f825661e9c1d` |
| Canvas host | `crates/ui-egui/src/canvas.rs` | `73b97bce0f37dc66229934ae5a01f51b3370eb05` |
| Canvas selection widgets | `crates/ui-egui/src/canvas/selection_widgets.rs` | `921a9e73e404da1e71592aea16fdcfcdee1cefdd` |
| Canvas panes | `crates/ui-egui/src/canvas/panes.rs` | `2fff6194da34ddacce26d052388a70c5e9348502` |
| Toolbar | `crates/ui-egui/src/canvas/task_bar.rs` | `56657ef670f2a0d17b8ef10e21fa255d0cac565f` |
| Context menu | `crates/ui-egui/src/canvas/context_menu.rs` | `bfef665bb87abf22e3a5f289948d95bdf56786a7` |

## Relationship map

```text
VectorCraft application
└── ui-egui
    ├── app/view.rs
    │   └── app-level view orchestration
    └── canvas.rs
        ├── canvas/home.rs
        ├── canvas/task_bar.rs
        ├── canvas/context_menu.rs
        ├── canvas/selection_widgets.rs
        └── canvas/panes.rs
```

The Marlin folder grouping is a navigation aid only. It does not change the original module relationships or make the files independent of VectorCraft's upstream crates.

## Usage constraints

1. Keep every imported source file byte-for-byte unchanged unless a separate, explicitly approved derivative is created later.
2. Keep the upstream copyright notices and both license texts with the source.
3. Before redistributing or adapting any substantial portion, review the applicable license and any third-party notices in the upstream repository.
4. Do not treat these Rust/egui files as Android-ready Kotlin/Compose code.
5. Do not copy VectorCraft branding, product identity, or unrelated assets into Marlin.
6. The source is a reference snapshot. For current upstream changes, compare against the original repository rather than overwriting this snapshot silently.

## Not included in this first pass

This is not a complete VectorCraft source checkout. It is a focused set of interface files for the Studio, Canvas, toolbar, selection widgets, panes, and context menu. The remaining screens and supporting modules are intentionally not copied yet.
