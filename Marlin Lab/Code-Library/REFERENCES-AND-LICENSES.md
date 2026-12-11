# Research Sources, Reuse Decisions & Licenses

Last reviewed: 2026-12-11. Commit IDs pin the exact source snapshots inspected.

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
- Reviewed: domain/EditElement.kt, domain/RenderOrder.kt, geometry/ImageGeometry.kt, history/HistoryManager.kt, canvas/EditorCanvas.kt, canvas/DraggableElement.kt, and geometry/history tests.
- Applied: document coordinates, z-order, hit/gesture boundaries and geometry tests. No full file was copied.

### Pathway — Apache-2.0
- https://github.com/romainguy/pathway
- Commit: e855ff3e93b99fb7662095e72cda14e863bb538b
- Reviewed: Geometry.kt, Paths.kt, Contours.kt, Svg.kt and tests.
- Applied: renderer-neutral path commands and curve/contour concerns. No JNI/native code copied.

### Compose-Drawing-App — MIT
- https://github.com/SmartToolFactory/Compose-Drawing-App
- Commit: e4dbf072f2f20afec9d0a5af063e9e0e6d82edef
- Reviewed: stroke/path models, pointer gesture modifiers, save/load and tests.
- Applied: separation of transient pointer samples and committed path data. Material UI not reused.

### CiDrawing — Apache-2.0
- https://github.com/ruochao/cidrawing
- Commit: 5dddc247d51e7ee49d499c1ba8747f72f79974d7
- Reviewed: vector operations, selection, layer arrangement and path operations.
- Conceptual reference only; no source copied.

## Advanced Geometry — Group 1

### PolyBool-Kotlin — MIT (vendored source)
- Repository: https://github.com/StefanOltmann/polybool-kotlin
- Pinned commit: 7646ef2ec4729a95db891fff702e19b678534410
- Vendored source: Third-Party/PolyBool-Kotlin/src/commonMain/kotlin/de/stefan_oltmann/polybool/
- Copied upstream common source files with original copyright headers: Epsilon.kt, EpsilonIntersectionResult.kt, PolyBool.kt, internal/AbstractIntersecter.kt, IntersecterContent.kt, LinkedList.kt, NonSelfIntersecter.kt, SegmentChainer.kt, SegmentChainerMatch.kt, SegmentSelector.kt, SelfIntersecter.kt, models/Polygon.kt and models/Segment.kt.
- Full upstream MIT license is retained at Third-Party/PolyBool-Kotlin/LICENSE.
- Adaptation: BooleanGeometryEngine maps immutable Vec2 contours to the upstream polygon model, applies an input vertex budget, maps output back to Vec2 and returns typed outcomes. The vendored algorithm source remains unchanged.

### Graphite — Apache-2.0 (research reference only)
- Repository: https://github.com/GraphiteEditor/Graphite
- Pinned commit: b254380a5b419ad57f46e2546b32f45e0d5b54f7
- Reviewed: editor/src/messages/tool/tool_messages/pen_tool.rs
- Applied as a behavioral reference for separating pen state, handle manipulation, overlays and host message routing. No Rust source copied.

### Jas — Apache-2.0 (research reference only)
- Repository: https://github.com/jyh/jas
- Pinned commit: 707afc5237e2f3e1820776f0f84b504e280ddb2c
- Reviewed: JasSwift/Sources/Algorithms/Boolean.swift and JasSwift/Sources/Geometry/PathOps.swift, plus related tests.
- Applied as a reference for path-edit operations and geometry regression concerns. No Swift source copied.

### Vectopen — MIT (research reference only)
- Repository: https://github.com/malabo1990/-Vectopen
- Pinned commit: b88468eeb40e27c70a1f81e67394352e63a77024
- Reviewed: script_gdscript/shapes/VectorBoolean.gd, script_gdscript/tools/PenTool.gd and script_gdscript/data/EditorCurve.gd.
- Applied as a reference for separating geometry, pen interaction and node state. No GDScript source copied.

### paths-editor/paths — excluded from source reuse
- Repository: https://github.com/paths-editor/paths
- GitHub repository metadata reports NOASSERTION; a clear permissive license was not verified. No source copied or adapted.

## Earlier implementation provenance
- Shape Builder, Typography, Colors, Effects, Undo-Redo, Document Engine, Persistence, Export, Components and Utilities were authored as new source for this library.
- No upstream source file was copied for those modules.
- Android-specific file access, raster/PDF renderers and serialization libraries remain host integration responsibilities.

## Reviewed but excluded
### CanvaX
- https://github.com/CoddeM/CanvaX
- Commit: 6ed43226dbf4a29ef831edc622a87bffd579e763
- No verified root license; do not copy or adapt its source until licensing is resolved.

### KSVG / Vekt
- https://github.com/oraveczandrew/ksvg
- https://github.com/xuwakao/Vekt
- Considered for SVG parsing/rendering; verify license, platform compatibility and Kotlin toolchain before incorporation.

### FreePaint
- https://github.com/pastthepixels/FreePaint
- GPL-3.0; excluded from source incorporation unless distribution strategy explicitly accepts GPL obligations.

## Reuse rules
1. Inspect the exact source file, repository license and file-level notices before copying.
2. Keep unmodified upstream snapshots separate from adapted Marlin code.
3. Add attribution headers to directly copied/adapted files where required.
4. Preserve copyright, patent, trademark, NOTICE and license requirements.
5. Record repository URL, pinned commit, source path, license, local destination and modifications.
6. Verify Android/Kotlin/Compose compatibility, maintenance, binary size, API level and license before adding dependencies.
7. Never bring Material Design UI code into Marlin.
8. Distinguish conceptual inspiration from direct source reuse.
