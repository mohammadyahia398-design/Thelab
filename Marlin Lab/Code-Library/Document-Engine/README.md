# Document Engine

A renderer-independent document aggregate and immutable edit pipeline.

- Document identity, title, canvas dimensions/unit/background, vector scene and revision metadata.
- Typed edits for add, replace, remove, reorder, rename, canvas resize and background changes.
- Validation checks unique object IDs and basic geometry constraints.
- Every accepted edit returns a new document snapshot and increments its revision.
- Rejected edits return a reason and leave the input snapshot unchanged.

The engine deliberately does not own selection, viewport transforms, undo history, file I/O or UI state. Wrap each accepted edit in one DocumentCommand so multi-object operations become a single undo step. nowEpochMillis is supplied by the host; deterministic tests should pass a fixed timestamp.

The current document stores Compose Color and renderer scene objects. Before committing to a long-lived interchange format, define a platform-neutral serialized DTO schema and explicit migrations rather than serializing Kotlin/Compose implementation classes directly.
