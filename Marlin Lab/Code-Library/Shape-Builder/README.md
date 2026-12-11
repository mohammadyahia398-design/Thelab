# Shape Builder

A renderer-neutral vector boolean engine for compound shape construction.

## Operations
- Union: merge filled operands.
- Intersection: keep only the common filled region.
- Subtract: keep the first operand outside every later operand.
- Exclude: symmetric difference across operands.

## Pipeline
1. Flatten quadratic/cubic curves to line contours using a configurable geometric tolerance.
2. Build a segment arrangement and split proper cross-operand intersections.
3. Classify each split edge by sampling immediately to its left and right against the boolean predicate.
4. Keep only boundary edges and orient them with the result interior on the left.
5. Stitch directed edges into closed contours.

## API
- \`ShapeBuilderEngine.flattenPath(path, tolerance)\`
- \`ShapeBuilderEngine.combine(operands, operation, options)\`

The engine uses document-space \`Vec2\` and never mutates source objects. The caller converts a successful result into a new vector object and commits that as one undoable command.

## Engineering limits — read before production use
This is a substantial polygon boolean foundation, **not yet an Illustrator-grade exact topology engine**. Pairwise intersection scanning is O(n²) and protected by a segment ceiling. Proper non-parallel intersections are split; collinear overlapping edges, exact tangencies, highly self-intersecting contours, and numerically degenerate arrangements require a robust sweep-line / planar half-edge implementation. Curves are approximated within flattening tolerance, not retained as exact Béziers. An empty or failed reconstruction must never silently replace the source artwork. Keep originals intact until the operation is validated and committed.

No Material UI and no third-party runtime dependency.
