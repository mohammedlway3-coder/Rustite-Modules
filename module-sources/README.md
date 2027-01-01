# Rustite component source workspace

This workspace contains five Rustite-only HTML extensions and five native Android companion apps. The Local API examples are now tied to the actual job of each component.

## HTML extensions

- **Markdown Desk**: edit Markdown, preview it locally, export a .md file, or explicitly send the document text to Rustite's clipboard.
- **JSON Workshop**: validate, format, and minify JSON, then send formatted JSON to Rustite's clipboard.
- **UnitLab**: convert length, mass, and temperature, then send the displayed conversion result to Rustite's clipboard.
- **Color Studio**: generate a color palette and send the resulting CSS variables to Rustite's clipboard.
- **Focus Deck**: use a focus timer and task list, then send a timer/task summary to Rustite's clipboard.

These are self-contained HTML extensions, installed and launched only by Rustite's restricted extension host. They do not call Chrome, a generic HTML viewer, arbitrary web origins, or a custom localhost endpoint. Clipboard access is capability-gated and only occurs when the user presses the relevant send action.

## Android companion apps

- **Device Observatory**: compare its read-only device snapshot with Rustite's host-device snapshot using `device.info.read`.
- **QR Studio**: scan a QR code and, after checking the content, open a scanned HTTP(S) website directly in a Rustite tab using `browser.open`.
- **File Pilot**: select or receive files through Android's system picker and share sheet, and request Rustite to open its share sheet using `file.share`.
- **Voice Notes**: record and play private audio notes, then request Rustite to share the latest recording using `file.share`.
- **Network Observatory**: compare the companion's connection state with Rustite's host network state using `network.status.read`.

The shared SDK lives in `companions/sdk/`. It authenticates to Rustite's explicit Binder endpoint and performs requests on worker threads. Each capability has its own Rustite approval. File-sharing requests grant Rustite temporary read access only to the selected content URI.

## Local API

The host services currently demonstrated by these modules are:

- `browser.open`: open a validated HTTP(S) URL in a regular tab or Void.
- `component.list`: discover installed components.
- `device.info.read`: read Rustite's device model and Android version.
- `network.status.read`: read network transport, validated-internet, and metered state.
- `clipboard.write`: write component-supplied text to the clipboard after approval.
- `file.share`: open Android's share sheet for a selected content URI after approval.

Each permission is separate. The broker never reads clipboard contents, captures network traffic, or scans arbitrary files. See the [Local API contract](https://github.com/mohammedlway3-coder/Rustite/blob/main/docs/developer/LOCAL_API.md).

## Publishing

HTML packaging produces versioned ZIP bundles and a publication PR. Companion publishing compiles and signs five APKs using the protected shared Android signing key, then creates a publication PR with APKs and manifests. After review and merge, the protected metadata workflow validates the module artifacts, signs their manifests, and regenerates `index.json`.

Do not commit signing keys, passwords, access tokens, or private data. A valid signature establishes approved provenance and integrity, not that a component is harmless. Review source, permissions, requested capabilities, and build provenance.
