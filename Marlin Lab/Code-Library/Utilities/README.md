# Utilities

Pure helper functions and small value types shared by editor modules.

- UUID document IDs.
- Safe file-name stems.
- Aspect-preserving fit scale and centered offsets.
- Bounded output pixel sizing to prevent accidental huge bitmap allocations.
- Document-unit conversion between px/mm/in using an explicit DPI.
- Explicit dp↔pixel conversion using Compose Density; artwork geometry must not be converted to dp implicitly.

The default DPI is 96 only as a declared conversion assumption, not a universal print standard. For print-ready work, persist the document's intended physical size and export DPI/profile explicitly. Do not use safeFileStem as a substitute for Android Storage Access Framework URI handling.
