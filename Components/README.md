# Components

Small reusable Compose Foundation/UI primitives for the editor shell.

- MarlinIconAction: injected Lucide ImageVector action surface with selected/disabled states and a 48 dp minimum touch target.
- MarlinColorSwatch: accessible color selection target.
- MarlinSegmentedControl: compact selectable row with radio semantics.

These are intentionally independent of Material 2/3 and receive callbacks/state from the host. They do not own editor state, theme state, navigation or icon loading. All labels/descriptions should be localized by the host. Test keyboard, TalkBack, RTL, high contrast, font scaling and compact widths before shipping.
