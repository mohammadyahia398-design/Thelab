# Research Sources, Reuse Decisions & Licenses

Last reviewed: 2026-12-11. Commit IDs pin the source snapshots inspected during the earlier batches.

## Batch 1 sources
### DrawBox — Apache-2.0
- https://github.com/akshay2211/DrawBox
- Commit: 6fcc7c77f7742fbf74fde5c6e0e6fcb5f45b36ce
- Reviewed: MVI state/intents/reducer and viewport math.
- Applied as independently adapted contracts and focal-point zoom ideas; no vendored dependency.

### EZCanvas — MIT
- https://github.com/RotemBar18/EZCanvas
- Commit: a19f010c42a1e1fc5ab90bc567aebcc27ca68cc9
- Reviewed: Compose gestures and adaptive toolbar ideas.
- Material-based UI code was explicitly excluded.

## Batch 2 sources
### photoEditor — Apache-2.0
- https://github.com/Muzamilabdallah/photoEditor
- Commit: 9d14540d06d7583feaeaf65043ae315c56769850
- Exact areas inspected: domain/EditElement.kt, domain/RenderOrder.kt, geometry/ImageGeometry.kt, history/HistoryManager.kt, canvas/EditorCanvas.kt, canvas/DraggableElement.kt, and geometry/history tests.
- Applied: separation of persistent document coordinates from screen coordinates, stable z-order, explicit hit/gesture boundaries, and geometry tests as design patterns. No full file was copied.

### Pathway — Apache-2.0
- https://github.com/romainguy/pathway
- Commit: e855ff3e93b99fb7662095e72cda14e863bb538b
- Exact areas inspected: Geometry.kt, Paths.kt, Contours.kt, Svg.kt, and associated tests.
- Applied: renderer-neutral path command modeling and curve/contour concerns. No native library or JNI code was copied.

### Compose-Drawing-App — MIT
- https://github.com/SmartToolFactory/Compose-Drawing-App
- Commit: e4dbf072f2f20afec9d0a5af063e9e0e6d82edef
- Exact areas inspected: stroke/path models, pointer gesture modifiers, save/load and tests.
- Applied: transient pointer samples vs committed stroke data and input separation. Material-themed UI was not reused.

### CiDrawing — Apache-2.0
- https://github.com/ruochao/cidrawing
- Commit: 5dddc247d51e7ee49d499c1ba8747f72f79974d7
- Reviewed: vector object operations, selection, layer arrangement and path operations.
- Applied as conceptual reference only; no Kotlin source was copied.

## Batch 3 implementation provenance
- Shape Builder, Typography, Colors, Effects and Undo-Redo were authored as new Kotlin source for this library in Batch 3.
- No upstream source file was copied or vendored for Batch 3.
- Shape Builder uses a polygon arrangement / boundary-classification approach; this is an original implementation and is not represented as a port of a named boolean-geometry library.
- The limitations documented in each module are part of the implementation contract and must not be removed from future documentation.

## Batch 4 implementation provenance
- Document Engine, Persistence, Export, Components and Utilities were authored as new source for this library.
- No upstream source file was copied or vendored for Batch 4.
- Android-specific file access, raster/PDF renderers and serialization libraries remain host integration responsibilities.

## Reviewed but excluded
### CanvaX
- https://github.com/CoddeM/CanvaX
- Commit: 6ed43226dbf4a29ef831edc622a87bffd579e763
- GitHub repository metadata did not expose a license and the inspected tree had no root LICENSE/COPYING file. Although a web search snippet reported MIT, that conflict is unresolved. Do not copy or adapt its source without explicit permission or a verified license.

### KSVG / Vekt
- https://github.com/oraveczandrew/ksvg
- https://github.com/xuwakao/Vekt
- Considered for SVG parsing/rendering; not incorporated. Confirm repository license, platform compatibility and Kotlin toolchain before any future use.

### FreePaint
- https://github.com/pastthepixels/FreePaint
- GPL-3.0; excluded from source incorporation unless Marlin's distribution strategy explicitly accepts GPL obligations.

## Reuse rules
1. Inspect the exact source file, repository license and file-level notices before copying.
2. Keep unmodified upstream snapshots separate from adapted Marlin code.
3. Add attribution headers to directly copied/adapted files where required.
4. Preserve copyright, patent, trademark and NOTICE requirements.
5. Record repository URL, pinned commit, source path, license, local destination and modifications.
6. Verify Android/Kotlin/Compose compatibility, maintenance, binary size, API level and license before adding dependencies.
7. Never bring Material Design UI code into Marlin.
8. Distinguish conceptually inspired code from direct source reuse.
