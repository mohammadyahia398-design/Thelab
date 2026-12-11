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

## Known limitations
- Boolean output uses floating-point coordinates; near-coincident edges and extreme scales need a regression corpus.
- Path bounds are flatten-based approximations, not exact derivative-root extrema.
- Closest-point queries use sampling followed by local refinement.
- Pen Tool does not yet implement pressure, snapping, auto-pan or close-on-first-anchor gestures.
- Node deletion is a topology edit and may alter curve geometry.
- Shape recognition is heuristic; it needs real touch/stylus sample tuning.

## Validation
Source authored and committed, but not compiled or executed in a host Gradle project. No build or test pass is claimed.
