# MARLIN INTERFACES
## Start Here — Interface Reference Library

> **A practical entry point for researching, understanding, and designing Marlin's interfaces.**

This directory is the starting point for the interface reference library inside **Thelab / Marlin Lab**. It brings together design-system guidance, interface references, technical source snapshots, measurements, and documented analysis to support the design of a professional creative application.

**Product:** Marlin — a touch-first Android application for professional logo and visual-identity creation.  
**Implementation target:** Kotlin + Jetpack Compose.  
**Reference scope:** Android, iOS, web, and desktop.  
**Non-negotiable design constraint:** No Material Design or Material 3.

---

## 1. What this library is for

Use this library to make informed interface decisions—not to collect screenshots without context or copy another product's appearance.

It is intended to help a designer or developer:

- understand the purpose, structure, and behavior of creative-tool interfaces;
- study how professional applications organize canvases, tools, panels, layers, typography, geometry, color, and export workflows;
- find documented measurements and distinguish verified values from estimates and proposals;
- trace every reference back to its original source;
- inspect preserved source code without confusing it with production-ready Marlin code;
- translate useful interaction ideas into original, touch-first Android experiences;
- maintain a coherent interface system across Marlin's screens.

The library is a **reference and design-support package**. It is not the Marlin application source code, and its presence does not mean that a referenced feature has already been implemented in Marlin.

## 2. Read these files first

Follow this order when starting a new session or handing the library to an AI assistant:

1. **[CLAUDE-INSTRUCTIONS.md](CLAUDE-INSTRUCTIONS.md)** — read the complete operating rules before researching, documenting, designing, or implementing anything. It defines source protection, licensing, measurement, platform, and design constraints.
2. **[Interfaces library index](../README.md)** — understand the current preserved source collection and its technical boundaries.
3. **[Design System](../01-Design-System/)** — consult the relevant tokens and specifications before proposing interface dimensions or styles. Read [Design-Tokens.md](../01-Design-System/Design-Tokens.md), [Pixel-Measurements.md](../01-Design-System/Pixel-Measurements.md), [Grid-and-Spacing.md](../01-Design-System/Grid-and-Spacing.md), [Typography.md](../01-Design-System/Typography.md), [Colors.md](../01-Design-System/Colors.md), [Icons.md](../01-Design-System/Icons.md), [Shapes-and-Radii.md](../01-Design-System/Shapes-and-Radii.md), and [Elevation-and-Shadows.md](../01-Design-System/Elevation-and-Shadows.md) as the current design-system baseline. For example-based palette research, also read [Template-Color-Studies.md](../09-Colors-and-Palettes/Template-Color-Studies.md). Some values remain proposed pending app/device validation; do not treat them as production-validated.
4. **The relevant interface area** — open only the folders related to the task, then follow their source links and analysis documents.
5. **[Reference Code](../16-Reference-Code/)** and its [VectorCraft source map](../16-Reference-Code/VectorCraft/SOURCE-MAP.md) — use these when a task requires understanding the preserved implementation files, their provenance, or their relationships.

Do not skip the instructions file just because the task appears small.

## 3. Library map

The folders are organized by responsibility:

| Folder | What belongs there |
|---|---|
| [01 — Design System](../01-Design-System/) | Tokens, measurements, spacing, typography, colors, icons, shapes, and shadows |
| [02 — Studio](../02-Studio/) | Project gallery, project creation, and project management |
| [03 — Canvas](../03-Canvas/) | Canvas, artboards, viewport, selection, and workspace behavior |
| [04 — Toolbars](../04-Toolbars/) | Primary, secondary, and contextual toolbars |
| [05 — Shape Builder](../05-Shape-Builder/) | Shape construction and boolean-operation workflows |
| [06 — Paths and Geometry](../06-Paths-and-Geometry/) | Paths, nodes, curves, alignment, snapping, and guides |
| [07 — Typography Editor](../07-Typography-Editor/) | Text editing, font controls, and text-on-path |
| [08 — Layers](../08-Layers/) | Layer hierarchy, grouping, visibility, locking, and ordering |
| [09 — Colors and Palettes](../09-Colors-and-Palettes/) | Fills, strokes, gradients, swatches, and color selection |
| [10 — Effects](../10-Effects/) | Effects, appearance controls, filters, and previews |
| [11 — Assets](../11-Assets/) | Reusable assets, symbols, imports, and resources |
| [12 — Export](../12-Export/) | Export formats, output settings, and workflows |
| [13 — Panels and Dialogs](../13-Panels-and-Dialogs/) | Inspectors, contextual menus, dialogs, popovers, and sheets |
| [14 — Navigation](../14-Navigation/) | Navigation between major application areas |
| [15 — Components](../15-Components/) | Reusable component references, grouped by type |
| [16 — Reference Code](../16-Reference-Code/) | Preserved upstream source snapshots and provenance records |
| [17 — Interface Examples](../17-Interface-Examples/) | Complete interface examples and separate written analyses |
| [18 — Sources and Licenses](../18-Sources-and-Licenses/) | Source index, licenses, attribution, and usage notes |

A folder's presence in this map describes the intended library structure; it does **not** guarantee that the folder already contains a complete reference collection. Check the actual files before relying on a section.

## 4. How to use the library for a design task

Use this workflow for each requested screen, component, or interaction:

### Step 1 — Define the task

Identify the exact Marlin screen or workflow being designed. Clarify its user goal, entry point, primary action, secondary actions, and important states. Do not redesign unrelated screens unless requested.

### Step 2 — Read the applicable rules

Read [CLAUDE-INSTRUCTIONS.md](CLAUDE-INSTRUCTIONS.md) and the relevant Design System documents. Apply the no-Material rule and the measurement policy from the beginning—not as a final styling pass.

### Step 3 — Find relevant references

Inspect the folders that correspond to the task. Prefer references that demonstrate the same user problem or creative workflow. A visually attractive reference is not automatically a suitable functional reference.

### Step 4 — Verify the evidence

For every important conclusion, establish whether it comes from:
- an original source or implementation;
- an official guideline;
- a directly observed interface;
- a measured screenshot or recording;
- or a design proposal.

Keep facts, interpretations, estimates, and recommendations distinct. If evidence is missing, say so.

### Step 5 — Design for Marlin

Create an original design that fits Marlin's phone-first creative workflow. Adapt useful concepts rather than copying another application's layout, branding, assets, or distinctive visual identity.

### Step 6 — Specify behavior and states

Document the interaction, not only the static appearance. Include relevant default, selected, pressed, disabled, loading, empty, error, and expanded/collapsed states. Consider touch, stylus where supported, gestures, precision, accessibility, and limited screen space.

### Step 7 — Validate and cross-link

Check consistency with the relevant Marlin design-system specifications and neighboring screens. Link the analysis to its source, related components, and measurement documents. Keep proposed implementation separate from preserved reference code.

## 5. Measurement standard

For **new Marlin Android specifications**:

- Use **dp** for spatial dimensions: widths, heights, spacing, padding, margins, icon containers, touch targets, bars, panels, borders, and corner radii.
- Use **sp** for text sizes.
- Do not specify new Android layout dimensions in physical pixels (`px`).
- Do not convert a reference's original measurements and present the converted values as if they were observed source values.

Always distinguish an **observed value**, **official guidance**, **estimate**, and **proposed Marlin value**. A screenshot without a reliable scale is not sufficient evidence for an exact dp measurement. Record uncertainty instead of inventing precision.

The full measurement and evidence rules are defined in [CLAUDE-INSTRUCTIONS.md](CLAUDE-INSTRUCTIONS.md). Detailed specifications belong in [01-Design-System](../01-Design-System/).

## 6. Source code: inspect, do not casually modify

Some folders contain source code from external projects. Such code is included as a technical reference, not as ready-to-use Marlin implementation.

Before relying on a source file:

1. Open its source map and identify the exact upstream repository and revision.
2. Check the applicable license and attribution requirements.
3. Identify its language, framework, dependencies, and platform.
4. Inspect related files and call relationships; an isolated file may not work independently.
5. Preserve the original content. Put explanations, measurements, adaptations, and ports in separate documents or folders.

**Never edit, reformat, refactor, restyle, or silently replace preserved upstream files.** Do not assume that a Rust/egui or desktop implementation can be dropped into Kotlin/Compose. Any Android adaptation must be a separate, clearly identified implementation.

Current source inventory and technical caveats are documented in the [Interfaces library index](../README.md). The VectorCraft collection has its own [source map and provenance notes](../16-Reference-Code/VectorCraft/SOURCE-MAP.md).

## 7. Design principles for Marlin

Use these principles when evaluating references and making design decisions:

- **Canvas first:** the artwork and editing area must remain central; interface chrome should not consume space without a clear purpose.
- **Professional capability:** support precise, meaningful creative workflows rather than reducing the product to a collection of shallow templates.
- **Touch-first precision:** controls and gestures must work reliably on a phone, with clear ways to select, adjust, and manipulate objects.
- **Clear hierarchy:** tools, contextual options, document controls, and object properties should be understandable without visual clutter.
- **Context-aware tools:** show relevant controls when they help the current task; avoid overwhelming the user with unrelated options.
- **Consistent behavior:** similar controls and states should behave consistently across screens.
- **Original visual identity:** Marlin must not inherit Material Design or imitate another product's distinctive appearance.
- **Evidence-led decisions:** prefer tested behavior and documented measurements over unsupported assumptions.

These are decision principles, not a substitute for the detailed design-system specifications.

## 8. Important boundaries

- This library does not prove that a feature exists in the Marlin application.
- A reference screenshot does not prove how an interaction works.
- A source file does not prove that its entire upstream project has been imported.
- A license in one repository does not automatically clear every bundled asset or third-party dependency.
- A folder listed here may be planned, empty, or incomplete.
- Researching or documenting a screen does not authorize changes to the Marlin application repository.
- Do not add dependencies, create implementation files, or modify project code unless the user explicitly requests that work.

When something is unknown, incomplete, unverified, or unavailable, state that clearly.

## 9. Keeping this library useful

When adding material, keep the library traceable and maintainable:

- use descriptive, stable file and folder names;
- add relative links between related documents;
- record source URLs, revisions, licenses, and retrieval context;
- keep one canonical copy of each source file;
- place analysis and proposed adaptations in separate files;
- update the relevant index when a new collection is added;
- check links and paths after moving or adding files;
- never label a partial collection as complete.

## 10. Quick task prompts

Use these as starting points when assigning work with this library:

- **Research:** “Research the [screen/component] for Marlin. Inspect relevant references, verify their sources, and produce a separate evidence-based analysis. Do not modify application code or preserved source files.”
- **Measure:** “Document the observed dimensions and interaction states of [reference]. Distinguish exact measurements, estimates, and unknowns. Keep original units in the source analysis and use dp/sp only for proposed Android specifications.”
- **Design:** “Design an original, touch-first Marlin [screen/component] using the applicable library references and design-system documents. Do not use Material Design or Material 3. Explain the hierarchy, behavior, states, and dp/sp dimensions.”
- **Review:** “Review this Marlin interface against the relevant library references and design-system rules. Identify concrete usability, consistency, hierarchy, and touch-interaction issues. Do not change files.”
- **Port:** “Study [reference source] and propose a separate Kotlin + Jetpack Compose adaptation for Marlin. Preserve the upstream source unchanged, verify licensing, and do not claim the port is complete until it has been implemented and validated.”

---

**Start with [CLAUDE-INSTRUCTIONS.md](CLAUDE-INSTRUCTIONS.md).** Then use the library map to open only the references and specifications relevant to the task.
