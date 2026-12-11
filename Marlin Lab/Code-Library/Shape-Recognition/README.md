# Shape Recognition

Heuristic recognizer for freehand lines, rotated rectangles, rotated ellipses, triangles and general polygons.

- Closed-shape fitting estimates a principal-axis frame, evaluates geometry in local coordinates and maps recognized geometry back into document space.
- The result exposes its estimated rotation in radians and an axis-aligned bounds box.
- Confidence is a heuristic score, not a probability. This engine proposes geometry; the host should let users accept or reject corrections and retain undo history.
- Stylus/touch noise, self-crossing strokes, near-circular shapes and ambiguous square orientations need real sample-corpus tuning.
