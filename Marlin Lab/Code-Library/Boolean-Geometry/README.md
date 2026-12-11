# Boolean Geometry

Production-facing adapter for polygon boolean operations. Uses the vendored PolyBool Kotlin sweep-line implementation for union, intersection, subtraction and XOR across multiple operands.

Inputs are immutable and output is returned through typed success/failure values. The adapter enforces an input vertex budget and does not mutate or delete source artwork.

Floating-point geometry is not exact arithmetic. Test at the coordinate scales used by the host, especially near-coincident edges, very small features and self-intersecting contours.
