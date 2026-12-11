# Effects Renderer

Ordered effect-pass planner and backend dispatcher for preview/export renderers.

- Converts the non-destructive effect stack into explicit isolation, effect and composite passes.
- Requests offscreen isolation for blur, shadows and non-normal blend modes.
- Backend failures are returned as typed partial/failure results; unsupported effects are never silently reported as rendered.
- The portable module defines execution contracts. A platform backend must implement actual blur kernels, geometry-aware stroke expansion, shadows and blend compositing.
