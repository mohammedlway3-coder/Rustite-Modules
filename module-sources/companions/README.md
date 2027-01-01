# Native companion source projects

Five Android companion apps are included as a multi-module Gradle project:

- **Device Observatory**: compares its read-only device model, Android version, battery, and memory snapshot with Rustite's host-device information.
- **QR Studio**: generates and scans QR codes locally, then opens a scanned HTTP(S) website in a Rustite tab.
- **File Pilot**: selects files through Android's Storage Access Framework, receives files from other companions through the Android share sheet, and can send the selected content URI to Rustite's share sheet.
- **Voice Notes**: records and plays notes in app-private storage and can share the latest recording through Rustite.
- **Network Observatory**: compares its current network state with Rustite's host network status.

Build with JDK 17, Gradle 8.9, and Android SDK platform 35:

```sh
gradle testDebugUnitTest assembleDebug --no-daemon
```

QR Studio uses ZXing Android Embedded from Maven Central. Voice Notes uses AndroidX FileProvider to grant Rustite temporary read access to its latest private recording only when the user requests sharing.

## Rustite Local API

The shared SDK is in `sdk/src/main/java/dev/rustite/companion/sdk/`. It binds only to Rustite's explicit package and Binder action, sends bounded requests on a worker thread, and supports:

- `browser.open`
- `component.list`
- `device.info.read`
- `network.status.read`
- `file.share`

Every capability is separately approved in Rustite and receives a short-lived component-scoped token. A first request may return `approval_required`; the user approves it in Rustite and retries the app's action. File sharing grants Rustite read access only to the user-selected content URI.

The APKs must be signed with the protected shared signing identity so Android's signature-level Local API permission can authenticate them. The Binder flow is compiled and packaged, but its real-device approval and share-sheet behavior still require hands-on testing.
