# Changelog

All notable changes to **Nimo** are documented in this file.

## [1.0.0] - 2026-12-06

### Added
- **Pure Native Jetpack Compose + Material 3 Expressive UI**:
  - Full edge-to-edge layout with Material 3 Expressive (`material3:1.5.0`) motion physics, `ButtonGroup` neighbor-pushing, instant frame-0 press morphing, and `PlateLiftToast` morphing pill notifications.
  - System-aware **Light / Dark / System** theme switcher (single-row icon-only `ButtonGroup`) powered by **Material 3 Dynamic Color (`dynamicDarkColorScheme`)** on Android 12+ and adaptive `<monochrome>` Pixel Themed Icons.
  - Editorial typography pairing **Organize** (display headers) with **Allo** variable font + Apple HIG iOS scale, plus an auto-scrolling radial arc shortcut marquee.
- **Floating Rounded-Square Assistant (`FloatingAssistantService`)**:
  - Rounded-square floating assistant with M3 Dynamic Color support in Dark Mode and fluid shape-morphing into a circular radial shortcut hub.
  - Live-previewing Assistant Settings: bubble size (`Small / Medium / Large`), radial hub theme (`Dark / Blue / Light`), bubble opacity (`40%–100%`), snap-to-edge, hardware haptics, and auto-dim when idle.
  - Customizable radial shortcuts (up to 6 active actions around pinned Home) including Flashlight, OLED Screen Blackout (5-second single-finger hold to wake with palm & multi-touch rejection), Screenshot, Lock Screen, Power Menu, Notifications, Quick Settings, Back, Recents, Split Screen, App Drawer, Accessibility Menu, and Close Shade.
- **OS-Grade Battery Optimization**:
  - Zero accessibility Binder event wakeups (`eventTypes = 0`), instant `ACTION_SCREEN_OFF` sleep, downsampled overlay textures, 0-recomposition GPU-phase animations, and async coalesced preferences writes.
- **Feedback & Legal**:
  - Added `Suggest a feature`, `Report an issue`, `Terms of service`, `Privacy policy`, and live version indicator in Assistant Settings.
