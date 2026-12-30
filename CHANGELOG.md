# Changelog

## 2.4.0 — 2026-12-30

### Motion
- Tapping a card in the list morphs its thumbnail into the detail card (shared-element transition).
- Wallet rows are a single line again; the card opens on tap instead of expanding in place.
- The wallet list state survives the round trip to a card and back.
- Expressive shape tokens on the dock, the search field and the filter toggle buttons.

## 2.3.0 — 2026-12-30

### Material 3 Expressive
- Compose BOM 2026.11.01 with MaterialExpressiveTheme: expressive motion, shapes and a soft press ripple.
- Scan uses the ML Kit document scanner (auto edge detection, crop and rotate) instead of the in-app camera.
- Expressive loading indicators and shape tokens across the screens.
- compileSdk 37.1, opt-in to the Material 3 Expressive API.

## 2.2.0 — 2026-12-30

### Latest
- Dark mode: follows the system, with a toggle on the home screen.
- Offline card reader rewritten: repairs split links, matches names to emails, picks a category.
- Card orientation follows your toggle; camera photos are cropped to the card guide.
- Faster page switches, shorter AI wait (12 s), no duplicate cards from double taps.

## 2.1.0 — 2026-12-30

### Redesign
- New home screen: large heading, pill search, colourful cards that expand in place with a 3D card and morphing action buttons.
- Persistent floating dock with an expanding selected tab and a morphing scan button.
- Warm light theme replaces the black fintech look.

## 2.0.1 — 2026-12-30

### Crash on launch
- The app no longer crashes when built without `google-services.json`; it runs in guest mode.
- CI writes that file from the `GOOGLE_SERVICES_JSON` secret.

## 2.0.0 — 2026-12-30

### Motion and touch
- Cards, buttons and chips tilt toward your finger and spring back; the wallet list animates reorders.

### Onboarding
- Three reasons to use CardWallet, then two setup choices. Skippable, shown once.
- Shorter sign-in screen; new mascot-card vector art.

### Icons
- Rounded icon set across the app.

### Sync and data safety
- Saving, editing and deleting no longer wait for the server, so they work offline.
- Guest mode no longer shows cards cached from a signed-in account.
- Local saves are atomic (no wiped wallet if the app dies mid-save).

### Met at
- New "Met at" field: editable, searchable, synced, and added to the follow-up reminder.

### Screens
- Rounder shapes on Scan, Detail, Settings and AI Finder.

### Performance
- Removed the per-card motion sensor (tilt-with-phone effect is gone).
- Card flips and press animations are read in the draw phase.
- Card image orientation is cached; search filtering runs off the UI thread.
- Gallery photos are downsampled before scanning.

### Fixed
- System back now returns to the wallet instead of closing the app.
- WhatsApp adds the country code (from the phone's region) to local numbers.
- Search matches phone numbers and email addresses.

### Design
- Material 3 Expressive-style palette and larger corner shapes.
- Wallet cards squish on press and morph corners on focus.
- Bottom navigation stretches the selected tab; screens spring-slide.

### Added
- "Remind me to follow up in 3 days" on card details (opens your calendar, prefilled).
