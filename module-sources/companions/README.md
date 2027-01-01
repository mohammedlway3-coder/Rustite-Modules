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

A shared Binder client and visible connection panel are wired into all five app modules through `sdk/src/main/java/dev/rustite/companion/sdk/`. Each app includes a **Connect to Rustite** control. It binds only to Rustite's explicit package and action, performs a bounded Binder transaction on a worker thread, and exposes `component.list` and `browser.open`. Each service has a separate Rustite approval. A request can return `approval_required`; approve the request in Rustite, then retry from the companion.

Companion apps must declare:

```xml
<uses-permission android:name="dev.rustite.permission.LOCAL_API" />
```

The permission is signature-protected. APKs must be signed with the same protected signing identity as Rustite. The SDK source is now included in all five app builds. Signed Marketplace component manifests and APK artifacts still require the protected signing workflow and publication review. The Binder approval flow and each app's connection controls still need end-to-end testing on a device before these are called production-ready.
