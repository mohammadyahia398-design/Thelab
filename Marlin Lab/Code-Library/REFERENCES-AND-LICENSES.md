# Research Sources, Reuse Decisions & Licenses

Last reviewed: 2026-12-11

This document records the source projects examined while rebuilding the first Code-Library batch. A project being listed here does not mean its code has been copied or that it is a runtime dependency.

## Sources used to shape batch 1

### DrawBox — Apache-2.0
- Repository: https://github.com/akshay2211/DrawBox
- Relevant areas examined: immutable MVI state and intents, reducer boundaries, viewport coordinate conversion, focal-point zoom, geometry helpers, and tests.
- Applied in this library: the editor state/intent/reducer contract and the viewport's document-to-screen / screen-to-document model and focal-point zoom behavior.
- Reuse status: concepts and algorithms were independently adapted into the Marlin package and API. No complete DrawBox module is included as a dependency.
- License: Apache License 2.0. If any source file is copied or adapted directly in a future batch, preserve the required notices and include the license text.

### EZCanvas — MIT
- Repository: https://github.com/RotemBar18/EZCanvas
- Relevant areas examined: Compose canvas interaction, separating live gesture state from committed state, tool configurability, and toolbar adaptation to constrained screen height/width.
- Applied in this library: interaction and responsive-control design review only.
- Explicit exclusion: EZCanvas toolbar source imports Material Icons and Material 3 components. Those UI parts are not copied or used because Marlin's interface rule excludes Material Design and Material 3.
- License: MIT. Any direct source reuse must retain its copyright and license notice.

## Additional projects examined for later batches

### CanvaX — license not declared in repository metadata or root tree
- Repository: https://github.com/CoddeM/CanvaX
- Relevant areas: document/element renderers, shared renderer use for editor and thumbnails, project persistence, and Clean Architecture boundaries.
- Reuse status: architecture study only. No source code is copied because a clear repository license was not found during this review. Do not copy or adapt its source unless the owner supplies permission or a valid license is added.

### CiDrawing — Apache-2.0
- Repository: https://github.com/ruochao/cidrawing
- Relevant areas: vector element model, selection, transforms, layers, grouping, arrangement, path operations, and undo/redo.
- Planned use: evaluate algorithms and contracts for Selection, Layers, Geometry, and Shape Builder. Its legacy Android View UI is not a fit for Marlin's Compose interface.
- Reuse status in batch 1: none.

### Pathway — Apache-2.0
- Repository: https://github.com/romainguy/pathway
- Relevant areas: Android Path utilities, contour division, path iteration, SVG conversion, and bitmap-to-path extraction.
- Planned use: evaluate for Geometry, Shape Builder, and vectorization. It is not needed by the first five domains.
- Reuse status in batch 1: none.

### KSVG — Apache-2.0
- Repository: https://github.com/oraveczandrew/ksvg
- Relevant areas: SVG parsing/rendering, clipping, masks, gradients, filters, and Compose rendering integration.
- Planned use: evaluate for SVG import/rendering and Effects. Its published artifacts require a Kotlin 2.4+ consumer according to the repository documentation; verify Marlin's exact toolchain compatibility before adding it.
- Reuse status in batch 1: none.

### FreePaint — GPL-3.0
- Repository: https://github.com/pastthepixels/FreePaint
- Relevant areas: Android vector editing, path erasing, panning/zooming, and selection.
- Reuse status: excluded from source incorporation unless the licensing strategy for Marlin explicitly accepts GPL-3.0 obligations. Use as a behavioral study reference only.

## Rules for future reuse

1. Inspect the exact source file, repository license, and any file-level notices before copying.
2. Keep unmodified upstream snapshots separate from adapted Marlin code.
3. Add an attribution header to every directly copied or adapted file where required.
4. Preserve copyright, patent, trademark, and NOTICE requirements of the applicable license.
5. Record repository URL, commit SHA, source path, original license, local destination, and changes in a source map.
6. Do not import a library solely because it is popular; verify Android support, Kotlin/Compose compatibility, maintenance, binary size, API level, and license.
7. Never bring Material UI code into Marlin. A source project's algorithms may be studied independently of its UI layer.
8. No external library dependency was added to the first five source modules in this rebuild. Their code remains based on AndroidX Compose APIs already present in the Marlin app's general stack.
