# Contributing a Rustite module

Rustite supports two component types: **web_component** and **android_app**. Prefer HTML when a feature can run safely inside Rustite's restricted WebView host. Use an Android app only when the feature genuinely needs native Android APIs or a separate app lifecycle.

## 1. HTML extensions

HTML extensions are installed and launched by Rustite. They are not generic HTML downloads and must not depend on Chrome or a third-party viewer.

- Put source in `module-sources/html/<module-id>/index.html`.
- Keep the bundle self-contained. Do not rely on remote scripts or arbitrary network access.
- The package workflow creates a ZIP with a root `index.html`, computes its exact size and SHA-256, and prepares a Marketplace manifest.
- Rustite installs the verified archive into private storage and runs it in its restricted extension host.
- Use only the injected `window.Rustite` bridge for supported host capabilities. Do not create your own localhost connection.

The current HTML bridge supports `clipboard.write` for extension-generated output, alongside `component.list` and approved `browser.open`. Each extension should expose the clipboard action as a clear, user-initiated feature related to its own output.

## 2. Native companion apps

Native companions are for genuine Android capabilities. Five example projects are in `module-sources/companions/`: Device Observatory, QR Studio, File Pilot, Voice Notes, and Network Observatory.

- Build with JDK 17, Gradle 8.9, and Android SDK platform 35.
- The shared SDK lives in `module-sources/companions/sdk/`.
- Companion apps must declare `dev.rustite.permission.LOCAL_API`.
- APKs must be signed by the protected shared Rustite signing identity. Contributors never receive or upload the private signing key.
- Package names must be unique and must match the trusted Rustite companion registry.

The current companion SDK supports `browser.open`, `component.list`, `device.info.read`, `network.status.read`, and `file.share`. Use the API that matches the companion's purpose: QR Studio opens scanned links, Device Observatory and Network Observatory compare host snapshots, and File Pilot and Voice Notes share user-selected content. Each capability is separately approved in Rustite and granted with a short-lived component-scoped token.

## 3. Manifest and release layout

Use:

```
modules/<publisher>.<module-name>/
  manifest.json
  releases/
    <version>/
      <artifact-file>
```

Manifests follow [module.schema.json](module.schema.json). Both component types require schema version, stable ID, name, semantic version, description, license, publisher, compatibility, and a full artifact record containing canonical URL, exact byte size, and SHA-256.

- `android_app` manifests additionally require Android package name, version code, and signing-certificate SHA-256.
- `web_component` manifests must not include Android APK metadata.
- Artifact paths must remain inside the module's own `releases/<version>/` directory.
- HTML ZIPs must contain a root `index.html`, avoid symlinks and traversal paths, contain no more than 120 entries, and expand to no more than 20 MiB.
- The maximum artifact size is 90 MB.

## 4. Automated publishing

- HTML source changes trigger the HTML packaging workflow, which opens a publication PR with ZIP artifacts and manifests.
- Companion source changes trigger the signed APK build workflow, which uses the protected shared Android signing key and opens a publication PR with APKs and manifests.
- After a publication PR is reviewed and merged, the protected Ed25519 workflow validates the module artifacts, signs each manifest, and regenerates `index.json`.

Do not edit `index.json`, publisher signing material, or generated signatures manually. Do not submit private keys, passwords, access tokens, or personal data.

## 5. Updates and safety

Keep the same module ID and component type for updates. Increase the semantic version and add a new versioned release artifact. Android apps must also keep the same package name and signing identity and increase their Android version code.

A valid signature proves approved provenance and integrity, not that software is harmless. Maintainers review source, requested capabilities, permissions, network use, and build provenance. HTML modules must remain inside Rustite's restricted browser context. Native companion APIs are capability-gated and must not access cookies, credentials, authenticator secrets, or unrestricted app storage.
