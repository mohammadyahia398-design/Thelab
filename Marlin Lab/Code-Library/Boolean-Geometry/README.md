# Boolean Geometry

Adapter for polygon union, intersection, subtraction and XOR using the vendored MIT PolyBool sweep-line implementation.

- Supports multi-operand operations and multiple contours per operand.
- Preserves PolyBool's inverted-fill metadata and contour winding; use signed area rather than summing absolute contour areas when inner loops are possible.
- Inputs are immutable, IDs must be unique, and an input-vertex budget bounds work.
- Output is floating-point geometry, not exact arithmetic. Near-coincident edges, extreme scales and arbitrary self-intersections still require regression/fuzz coverage.
- Nested contour fill semantics must match the host document's fill rule. Do not assume all imported multi-contour paths encode holes identically.
