# Studio

A responsive studio entry surface for recent projects and project creation. It is a composable feature, not an Activity, and is not coupled to navigation, file storage, or a database.

## Files
- `StudioScreen.kt`: studio header, search action, create-design feature card, adaptive recent-project grid, empty state, and vector preview placeholder.

## Host responsibilities
- Supply project summaries and a complete Lucide icon registry.
- Implement create, open, and search callbacks.
- Replace the temporary geometric preview with cached document thumbnails when the Document Renderer and thumbnail pipeline are available.
- Own loading, sorting, filtering, favorites, and navigation states in the app layer.

## Layout behavior
The project grid uses adaptive cells so column count changes with available width. All spatial measurements are dp; text uses sp. The host should test compact phones, landscape, tablets, split-screen, RTL, and font scaling.
