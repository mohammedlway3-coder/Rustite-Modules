# Native companion source projects

Five Android companion apps are included as a multi-module Gradle project:

- **Device Observatory**: read-only device model, Android version, battery percentage, and memory snapshot.
- **QR Studio**: local QR generation and camera scanning (ZXing).
- **File Pilot**: user-selected file access through Android's Storage Access Framework and safe URI sharing.
- **Voice Notes**: microphone recording and playback in app-private storage.
- **Network Observatory**: read-only active network and connectivity capability snapshot.

Build with JDK 17, Gradle 8.9, and Android SDK platform 35:

```sh
gradle testDebugUnitTest assembleDebug --no-daemon
```

QR Studio uses ZXing Android Embedded from Maven Central.

## Rustite integration status

These apps currently work as standalone Android companions. Rustite's authenticated Android IPC transport, package/signing-certificate verification, and user-grant UI are not yet shipped. They therefore do not claim Local API connectivity. Do not publish these APKs to Marketplace until Rustite can verify and approve their component identity and grant scoped Local API sessions.
