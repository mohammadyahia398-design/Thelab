# Research Sources, Reuse Decisions & Licenses

Last reviewed: 2026-12-11. Commit IDs below pin the reviewed repository snapshots; re-check upstream before future reuse.

## Sources informing batch 1

### DrawBox — Apache-2.0
- Repository: https://github.com/akshay2211/DrawBox
- Reviewed commit: `6fcc7c77f7742fbf74fde5c6e0e6fcb5f45b36ce`
- Examined: immutable MVI state/intents, pure reducer boundaries, viewport coordinate conversion, focal-point zoom, geometry helpers, and tests.
- Applied: the editor state/intent/reducer contract and viewport document/screen mapping with focal-point zoom.
- Reuse status: concepts and algorithms independently adapted into Marlin's package/API. No complete DrawBox module is included as a runtime dependency.
- License: Apache License 2.0. Any direct source reuse must preserve required notices and include the license text.

### EZCanvas — MIT
- Repository: https://github.com/RotemBar18/EZCanvas
- Reviewed commit: `a19f010c42a1e1fc5ab90bc567aebcc27ca68cc9`
- Examined: Compose canvas interactions, separation of live gesture state from committed state, tool configurability, and toolbar adaptation to constrained width/height.
- Applied: gesture and responsive-control design review only.
- Excluded: its built-in toolbar imports Material Icons and Material 3 components. Those UI parts are not copied or used.
- License: MIT. Direct source reuse must retain its copyright and license notice.

## Additional projects examined for later batches

### CanvaX — no clear license found
- Repository: https://github.com/CoddeM/CanvaX
- Reviewed commit: `6ed43226dbf4a29ef831edc622a87bffd579e763`
- Examined: document/element renderers, reuse of renderers for editor and thumbnails, persistence, and Clean Architecture boundaries.
- Reuse status: architecture study only. No source code is copied because no clear repository license was found. Do not copy/adapt source without permission or a valid license.

### CiDrawing — Apache-2.0
- Repository: https://github.com/ruochao/cidrawing
- Reviewed commit: `5dddc247d51e7ee49d499c1ba8747f72f79974d7`
- Examined: vector element model, selection, transforms, layers, grouping, arrangement, path operations, and undo/redo.
- Planned use: evaluate algorithms/contracts for Selection, Layers, Geometry, and Shape Builder. Its legacy Android View UI is not a fit for Marlin's Compose interface.
- Batch 1 reuse: none.

### Pathway — Apache-2.0
- Repository: https://github.com/romainguy/pathway
- Reviewed commit: `e855ff3e93b99fb7662095e72cda14e863bb538b`
- Examined: Android Path utilities, contour division, path iteration, SVG conversion, and bitmap-to-path extraction.
- Planned use: evaluate for Geometry, Shape Builder, and vectorization.
- Batch 1 reuse: none.

### KSVG — Apache-2.0
- Repository: https://github.com/oraveczandrew/ksvg
- Reviewed commit: `aad66572e7937e611f281e32265e73fa106b5516`
- Examined: SVG parsing/rendering, clipping, masks, gradients, filters, and Compose rendering integration.
- Planned use: evaluate for SVG import/rendering and Effects. Its published artifacts document a Kotlin 2.4+ consumer requirement; verify compatibility with Marlin's exact toolchain before adding it.
- Batch 1 reuse: none.

### FreePaint — GPL-3.0
- Repository: https://github.com/pastthepixels/FreePaint
- Reviewed commit: `f0c8dc3d0962a282c2304c8acbef1b2cfccb6f20`
- Examined: Android vector editing, path erasing, pan/zoom, and selection.
- Reuse status: excluded from source incorporation unless Marlin's licensing strategy explicitly accepts GPL-3.0 obligations. Behavioral study only.

## Reuse rules

1. Inspect the exact source file, repository license, and file-level notices before copying.
2. Keep unmodified upstream snapshots separate from adapted Marlin code.
3. Add attribution headers to directly copied/adapted files where required.
4. Preserve copyright, patent, trademark, and NOTICE requirements.
5. Record repository URL, pinned commit, source path, original license, local destination, and modifications in a source map.
6. Verify Android support, Kotlin/Compose compatibility, maintenance, binary size, API level, and license before adding a runtime dependency.
7. Never bring Material UI code into Marlin. Study algorithms separately from a project's UI layer.
8. No external third-party runtime dependency was added to the first five source modules in this rebuild.
