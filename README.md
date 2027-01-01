# Rustite Modules

The official extension and companion-app ecosystem for the [Rustite Android browser](https://github.com/mohammedlway3-coder/Rustite).

Rustite modules are not generic downloads. HTML extensions run inside Rustite's restricted extension host. Native companion apps use Rustite's authenticated, permission-controlled Android Binder API.

## Five HTML extensions

- **Markdown Desk**: edit and preview Markdown, export a file, or send the document to Rustite's clipboard.
- **JSON Workshop**: validate, format, and minify JSON, then send formatted JSON to Rustite.
- **UnitLab**: convert length, mass, and temperature, then send the conversion result to Rustite.
- **Color Studio**: build palettes and send generated CSS variables to Rustite.
- **Focus Deck**: manage a focus timer and task list, then send a focus summary to Rustite.

All five run locally inside Rustite. No Chrome handoff, third-party HTML viewer, or remote JavaScript dependency is needed.

## Five Android companion apps

- **Device Observatory** compares its device snapshot with Rustite's host-device information.
- **QR Studio** scans QR codes and can open a scanned website directly in a Rustite tab.
- **File Pilot** selects files, receives files from other companions through Android's share sheet, and can send selected files through Rustite.
- **Voice Notes** records private audio notes and can send the latest recording to Rustite's share sheet.
- **Network Observatory** compares its network snapshot with Rustite's host network status.

## Local API

The shared component API is a permission broker, not an unrestricted localhost server. The current modules demonstrate:

| Service | Purpose |
|---|---|
| `browser.open` | Open a validated HTTP(S) URL in a Rustite tab or Void |
| `component.list` | Discover installed Rustite components |
| `device.info.read` | Read Rustite's host-device model and Android version |
| `network.status.read` | Read connection transport and validated-internet state |
| `clipboard.write` | Send component-generated text to the Android clipboard |
| `file.share` | Open Android's share sheet for a selected content URI |

Each capability is separately approved by the user and receives a short-lived, component-scoped grant. The broker does not read clipboard contents, inspect network traffic, or scan arbitrary files. File-sharing components grant Rustite temporary read access only to the URI the user selected.

See the [Local API developer contract](https://github.com/mohammedlway3-coder/Rustite/blob/main/docs/developer/LOCAL_API.md) and [contribution guide](CONTRIBUTING.md).

## Build and publishing

- HTML source changes trigger versioned ZIP packaging and a Marketplace publication pull request.
- Companion source changes trigger signed APK builds using the protected shared Android signing identity.
- After publication PRs are reviewed and merged, the protected Ed25519 workflow validates module artifacts, signs manifests, and rebuilds the Marketplace index.

The repository does not contain private signing keys. Contributors must never submit keys, passwords, tokens, or personal data.

## Repository layout

```
index.json
modules/<component-id>/
  manifest.json
  releases/<version>/<artifact>
module-sources/
  html/<component-id>/index.html
  companions/
    <companion-app>/
    sdk/
```

The source is provided for review and contribution. A valid Marketplace signature proves approved provenance and artifact integrity, not that software is harmless. Review each module's source and permissions before installing it.
