# NIMO

Quick access to the things you use most, from anywhere on your phone.

**Nimo** is a native Android Jetpack Compose + Material 3 Expressive floating radial shortcut assistant designed with OS-grade battery efficiency and Material You dynamic theming.

## Features
- **Floating Rounded-Square Assistant**: Smoothly morphs into a circular radial hub with up to 6 customizable shortcuts plus pinned Home.
- **Material 3 Expressive & Dynamic Color**: Native `ButtonGroup` physics, instant press morphing, Light/Dark/System modes, and Android 13+ Themed App Icons.
- **OLED Screen Blackout**: True `#000000` edge-to-edge blackout with 5-second single-finger wake and palm/multi-touch rejection.
- **OS-Grade Battery Efficiency**: Zero background accessibility event wakeups (`eventTypes = 0`), instant screen-off sleep, and GPU-phase animations.

## Build (Android)
```bash
cd android
./gradlew assembleRelease
```

See [CHANGELOG.md](CHANGELOG.md) for release history (`v1.0.0`).
