# Test Strategy

## Goals

1. Catch correctness regressions in document geometry and vector boolean operations.
2. Exercise numeric boundaries and invalid inputs, not only happy paths.
3. Keep tests deterministic and fast enough for local development on mobile hardware.
4. Separate current supported behavior from known algorithmic limitations.
5. Make failures actionable through small reproducible fixtures.

## Test layers

### Unit tests
Test each public engine with small in-memory values. Avoid Android framework services, filesystem access, network access and UI rendering unless a module explicitly requires them.

### Property-oriented checks
Where useful, verify invariants across deterministic generated inputs:
- Vector arithmetic remains finite for bounded finite inputs.
- Rectangle union contains both source rectangles.
- Boolean output contours contain finite points and have at least three vertices.
- Color conversion round-trips within channel tolerance.
- Immutable effect-stack operations do not mutate the original stack.
- History undo followed by redo restores the exact prior document snapshot.
- Selection operations preserve set semantics.
- Layer moves preserve unique IDs and valid group ancestry.
- Document edits increment revisions exactly once and never move timestamps backwards.

### Regression fixtures
Every discovered defect should become a named, minimal fixture with:
- input geometry or model state,
- operation and options,
- expected invariant,
- a short note describing the failure it prevents.

### Stress and fuzz work
Reserved for Batch 4. Keep generated seeds fixed in ordinary CI tests. Run larger randomized campaigns separately and preserve any failing seed as a regression fixture.

## Shape Builder test policy

Shape Builder is the highest-risk geometry module and receives the strongest test emphasis.

Cover:
- union, intersection, subtraction and symmetric difference;
- disjoint, crossing and nested operands;
- multiple operands and source-ID preservation;
- curve flattening and closed/open contour behavior;
- degenerate edges and duplicate adjacent points;
- segment-ceiling protection;
- finite output, closed contour reconstruction and deterministic output;
- near-coincident boundaries, collinear overlaps, exact tangencies and self-intersections as explicit known-risk/regression targets.

Important: the current implementation is a polygonal boundary-extraction foundation, not a robust exact planar-arrangement engine. Tests must not disguise unsupported topology as supported behavior. Cases involving collinear overlaps, exact tangencies, highly self-intersecting paths and numerically degenerate arrangements should be tracked as known limitations until the algorithm is upgraded. Do not weaken expected results merely to make a fragile algorithm appear correct.

## History, selection, layers and document contracts

- History tests cover state transitions, merge boundaries, composite order, redo invalidation, bounded history and saved-snapshot equality.
- Selection tests cover topmost eligible hits, tolerance boundaries, marquee containment and set operations.
- Layer tests cover valid parent groups, cycle prevention, inherited visibility/locking, sibling ordering and subtree deletion.
- Document tests cover immutable edits, duplicate IDs, revision/timestamp invariants, invalid operations and stable object identity.

## Numeric assertions

- Use tolerances appropriate to the scale and operation.
- Do not compare floating-point geometry by string formatting.
- Test very small and large coordinate scales in a dedicated numeric suite before claiming scale-independent robustness.
- Distinguish exact model invariants from approximations introduced by curve flattening.

## Failure handling

A test failure is evidence that the contract is not currently met. Do not alter expected values without investigating the implementation and the mathematical fixture. If the implementation is defective, fix it in its owning module and add a regression test.

## Execution status

Batch 1 and Batch 2 files have been authored and statically reviewed only. They have not been executed against a Gradle host project. No test pass or build pass is claimed.
