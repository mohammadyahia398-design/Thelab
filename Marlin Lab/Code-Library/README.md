# Marlin Code Library

A portable, source-first Kotlin/Jetpack Compose code library for Marlin. This library is stored in Thelab and is kept separate from the Marlin application repository.

## First delivery: batch 1 of 4

This batch contains exactly the first five domains:
1. `Architecture/` — shared editor contracts and state boundaries.
2. `Core/` — visual tokens and icon contracts.
3. `Studio/` — a responsive, premium studio entry screen.
4. `Canvas/` — an interactive canvas viewport with pan/zoom foundations.
5. `Toolbars/` — a contextual editor toolbar.

The next batch is intentionally not included. Wait for the user's explicit instruction **"أتمم"** before starting batch 2.

## Technology contract

- Kotlin + Jetpack Compose (Foundation and UI APIs).
- No Material Design / Material 3 components, themes, tokens, or patterns.
- Spatial dimensions use `dp`; text uses `sp`.
- Icons are supplied as Lucide `ImageVector` assets by the host app; this keeps icon names explicit and avoids bundling a second icon renderer.
- No third-party UI framework is required by these source files.
- Source package root: `com.marlin.codelibrary`.

## Copy into Marlin

Copy the Kotlin files into the matching package directories under the app's source set, preserving package names or updating them consistently as one operation. Add the Compose BOM and Foundation/UI dependencies if absent. Do not copy this library into the Marlin repository automatically.

## Validation status

These are portable source modules, not yet compiled inside the Marlin Android project. The current Marlin app has its own build configuration and dependencies; this library deliberately does not modify it. Run compilation and device tests after integrating the files into a dedicated branch.

## Licensing and provenance

New source in this batch is original implementation written for this library. No third-party source files were copied into these five modules. Lucide icons remain subject to Lucide's own license and must be obtained through the approved Lucide library.
