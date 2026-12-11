# Layers

Immutable nested layer hierarchy represented by stable IDs and parent IDs.

## Files
- `LayerStack.kt`: content/group layers, sibling ordering, visibility, lock, opacity, blend-mode metadata, subtree removal, and flattened render order.

## Rules
- Lower sibling order is behind higher sibling order.
- Groups are containers and cannot own document pixels/paths directly.
- Parent IDs must reference groups; cycles and duplicate IDs are rejected.
- Effective visibility and editability include all ancestors.
- Blend modes are metadata here; the rendering/compositing batch must map them to supported Android graphics blend modes and test export parity.
