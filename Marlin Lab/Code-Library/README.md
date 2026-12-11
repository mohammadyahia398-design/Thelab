# Marlin Code Library

A portable, source-first Kotlin/Jetpack Compose code library for Marlin. This library lives in Thelab and remains separate from the Marlin application repository.

## Current delivery: batch 1 of 4 — rebuilt after source research

1. `Architecture/` — editor contracts, immutable UI state, typed intents, and reducer.
2. `Core/` — visual tokens and Lucide icon registry contract.
3. `Studio/` — responsive studio entry screen and project gallery surface.
4. `Canvas/` — document-space viewport, pan/zoom, coordinate conversion.
5. `Toolbars/` — adaptive contextual toolbar and semantic actions.

Do not start batch 2 until the user explicitly says **"أتمم"**.

## Technology contract

- Kotlin + Jetpack Compose Foundation/UI.
- No Material Design / Material 3 components, themes, tokens, or patterns.
- Spatial dimensions use `dp`; text uses `sp`.
- Icons are injected as Lucide `ImageVector` values from one host-owned registry.
- No new third-party runtime dependency was added in batch 1.

## Source research and legal provenance

See [REFERENCES-AND-LICENSES.md](REFERENCES-AND-LICENSES.md) for projects reviewed, licensing decisions, source-derived design choices, and excluded code. DrawBox (Apache-2.0) informed the MVI/viewport contracts; EZCanvas (MIT) informed gesture and adaptive toolbar review. Their full libraries were not added as dependencies. CanvaX was not copied because no clear license was found. Material UI code from any project is excluded.

## Copy into Marlin

Copy the Kotlin files into the matching package directories under the app source set, preserving package names or updating them consistently as one operation. Confirm the host app's Compose dependencies and Lucide registry mappings before integration. Do not copy this library into the Marlin repository automatically.

## Validation status

The source files were updated and checked in GitHub. They have **not** been compiled in the Marlin Android project and have not been device-tested. A successful GitHub commit is not a successful Android build. Validate on a dedicated integration branch before treating these files as drop-in production code.
