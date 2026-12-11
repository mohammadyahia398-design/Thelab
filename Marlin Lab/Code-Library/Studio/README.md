# Studio

A responsive studio landing surface for recent projects, project creation, and discovery. It is deliberately a composable feature, not an Activity and not coupled to navigation or storage.

## Files
- `StudioScreen.kt`: state-driven studio screen and project cards.

## Host responsibilities
Provide project data, handle create/open/search callbacks, and decide navigation. The screen never writes files or creates sample projects on its own.
