# Undo / Redo

A generic immutable command-history engine.

- Commands capture enough immutable data to apply and revert a document edit.
- Every successful edit clears redo.
- Undo and redo move commands between stacks and return new document snapshots.
- History is bounded by a configurable entry limit.
- Adjacent commands coalesce only with an explicit shared merge key, monotonic timestamps within the merge window, and a successful \`mergeWith\` implementation.
- \`CompositeCommand\` applies a multi-step operation as one history entry and reverts children in reverse order.
- Saved state is tracked by revisions; marking saved does not clear history.

Commands must be deterministic and atomic. Capture before/after values or stable operation parameters, never UI references, Canvas objects, mutable state closures or screen coordinates. Persist document snapshots separately; history persistence is a later feature.
