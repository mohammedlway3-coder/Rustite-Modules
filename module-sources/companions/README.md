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

## Rustite Local API

A shared Binder client source is provided in `sdk/src/main/java/dev/rustite/companion/sdk/RustiteLocalApiClient.kt`. It binds only to Rustite's explicit package and action, performs a bounded synchronous Binder transaction, and currently exposes only `component.list`. Call it from a worker thread. The first call can return `approval_required`; retry after the Rustite approval screen.

Companion apps must declare:

```xml
<uses-permission android:name="dev.rustite.permission.LOCAL_API" />
```

The permission is signature-protected. APKs must be signed with the same protected signing identity as Rustite. The SDK source is not yet wired as a Gradle dependency into each app module, and signed Marketplace component manifests are not yet published. Do not distribute these companion APKs as Local API-enabled releases until both steps and end-to-end tests are complete.
