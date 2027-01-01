# Rustite Modules

The official module repository for the [Rustite Android browser](https://github.com/mohammedlway3-coder/Rustite). It contains lightweight HTML extensions and native Android companion apps that connect to Rustite through its permission-controlled Local API.

## The ecosystem

### HTML extensions

HTML extensions run **inside Rustite**, in its private, restricted WebView host. They are not ordinary HTML files intended to open in Chrome or a generic viewer.

The initial extension collection includes:

- **Markdown Desk**: write and preview Markdown, then export a `.md` file.
- **JSON Workshop**: validate, format, and minify JSON.
- **UnitLab**: convert length, mass, and temperature.
- **Color Studio**: generate palettes and export CSS variables.
- **Focus Deck**: use a focus timer and lightweight task list.

The extensions are self-contained and do not need remote libraries or services. Rustite validates the archive hash and extracts the bundle into private app storage before launching its root `index.html`.

### Native companion apps

Native companions are reserved for Android capabilities that benefit from a separate app:

- **Device Observatory**: read-only device, Android version, battery, and memory snapshot.
- **QR Studio**: generate QR codes locally and scan them with the camera.
- **File Pilot**: select files through Android's system picker and share selected URIs.
- **Voice Notes**: record and play notes stored in app-private storage.
- **Network Observatory**: read-only network connectivity snapshot.

Each companion includes a Rustite connection panel. The shared SDK currently demonstrates:
- `component.list`: list installed Rustite companion apps and HTML extensions.
- `browser.open`: request that Rustite open an HTTP or HTTPS URL in a regular browser tab.

Each capability requires explicit approval in Rustite. Companion APKs must be signed with the protected shared signing identity so Android's signature-level Local API permission can authenticate them.

## Local API and developer integration

Rustite's Local API is a broker, not an unrestricted localhost server. It uses component-scoped, short-lived grants and capability checks. HTML extensions receive a main-frame, origin-scoped JavaScript bridge. Android companions use authenticated Binder IPC.

The current public SDK source is in `module-sources/companions/sdk/`. See the [Local API developer contract](https://github.com/mohammedlway3-coder/Rustite/blob/main/docs/developer/LOCAL_API.md) for request envelopes, security boundaries, and implementation status.

The currently enabled APIs are intentionally narrow. File sharing, device data APIs, and production component-to-component service registrations are not yet enabled.

## Repository layout

```
index.json
modules/<publisher>.<module-id>/
  manifest.json
  releases/<version>/<artifact>

module-sources/
  html/<component-id>/index.html
  companions/
    <app-module>/
    sdk/
```

The Marketplace index and manifests are signed by the repository's protected Ed25519 signing workflow. Contributors must not modify signatures or submit private signing material.

## Build and publishing

- HTML extensions are packaged into ZIP bundles and a publication pull request is created automatically.
- Companion apps are built as signed APKs with the protected shared Android signing key. A publication pull request is created with the APKs and their manifests.
- After a publication PR is reviewed and merged, the signing workflow validates the modules, signs their manifests, and regenerates `index.json`.

For native companion development, use JDK 17, Gradle 8.9, and Android SDK platform 35:

```sh
cd module-sources/companions
gradle testDebugUnitTest assembleDebug --no-daemon
```

For the submission contract, see [CONTRIBUTING.md](CONTRIBUTING.md). Validation checks manifest fields, canonical artifact URLs, file sizes, SHA-256 hashes, signatures, and safe HTML ZIP contents.

## Security notes

- Never commit private keys, passwords, access tokens, or personal data.
- Do not add symlinks or path-traversal entries to HTML archives.
- HTML extensions have no arbitrary network access in Rustite's restricted host.
- Android companion IPC requires the shared signing identity and explicit capability approval.
- A valid signature proves provenance and integrity, not that a component is harmless. Review each module before installing it.

The repository-level GPL-3.0 license covers repository infrastructure and documentation where applicable. Each module declares its own license in its manifest.
