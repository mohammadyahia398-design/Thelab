# Advanced Geometry — Group 1

## Modules
1. Boolean-Geometry — sweep-line polygon boolean adapter.
2. Path-Engine — cubic splitting, adaptive flattening, bounds, length and closest-point queries.
3. Pen-Tool — deterministic anchor/handle creation reducer.
4. Node-Editor — anchor/handle editing, smoothness, segment splitting and deletion.
5. Shape-Recognition — heuristic stroke recognition for lines, rectangles, ellipses and polygons.

## Integration boundaries
- Geometry remains the canonical source for Vec2, CubicBezier and VectorPath.
- Pen Tool and Node Editor share immutable anchor data and do not own document history.
- Boolean Geometry returns new contours; the host validates and commits one atomic undoable command.
- Shape Recognition proposes a candidate and never destructively replaces a user's stroke on its own.
- No Material APIs, Android View APIs, Compose UI APIs or external binary dependencies are introduced by these engines.

## Completed hardening
- Shape recognition now estimates a principal-axis frame and recognizes rotated rectangles and ellipses.
- Boolean results preserve PolyBool's inverted flag and contour winding; signed area can account for inner boundary loops.
- Added regressions for subtraction holes, three disjoint regions, edge-touching rectangles, rotated shapes and an S-curve nearest-point query.
- Cubic nearest-point search now uses adaptive de Casteljau subdivision, control-bounds pruning and constrained Newton refinement.
- Pen Tool does not yet implement pressure, snapping, auto-pan or close-on-first-anchor gestures.
- Node deletion is a topology edit and may alter curve geometry.
- Shape recognition is heuristic; it needs real touch/stylus sample tuning.

## Remaining limitations
- Boolean output uses floating-point coordinates; extreme scales, near-coincident edges and arbitrary self-intersections still need broader fuzzing.
- PolyBool's multi-contour fill behavior must be confirmed against the host document's chosen fill rule before using nested contours as authored holes.
- Path bounds remain flatten-based approximations rather than exact derivative-root extrema.
- Pen Tool still lacks pressure curves, snapping, auto-pan and close-on-first-anchor gestures.
- Node deletion may alter local curve geometry.
- Shape Recognition remains heuristic and needs a corpus of real stylus/touch strokes.

## Validation
A standalone Kotlin/JVM validation project and GitHub Actions workflow were added at `Validation/Advanced-Geometry`. Local execution was unavailable in this environment; check the workflow run before treating the 26 tests as passing. Compose/Android host integration remains separate.
