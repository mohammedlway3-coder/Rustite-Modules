# Rustite component source workspace

This workspace contains the first five HTML extensions and five Android companion apps for the Rustite ecosystem.

## HTML extensions

- **Markdown Desk**: live Markdown preview and Markdown export.
- **JSON Workshop**: JSON validation, formatting, and minification.
- **UnitLab**: offline length, mass, and temperature conversion.
- **Color Studio**: HEX color editing, palette generation, and CSS variable copy.
- **Focus Deck**: focus timer and local task pad.

Each HTML extension is a self-contained `index.html` with no remote dependencies. It runs only inside Rustite's verified extension host and uses the injected `window.Rustite` bridge. The current bridge supports installed-component discovery and approved browser navigation.

## Android companion apps

Five native companion source projects are in [companions](companions/README.md): Device Observatory, QR Studio, File Pilot, Voice Notes, and Network Observatory. Each app includes the shared Local API SDK and user-visible controls for component discovery and approved URL opening in Rustite.

## Publishing

The HTML packaging workflow creates ZIP artifacts and a Marketplace publication pull request. The companion build workflow compiles and signs all five APKs using the protected shared signing key, then creates a publication pull request with APKs and manifests. After review and merge, the protected signing workflow validates and signs the Marketplace metadata.

The Android Local API transport and HTML bridge are implemented in Rustite. The companion approval flow and the browser navigation handoff still require end-to-end testing on physical devices. File sharing, device data APIs, and production component-to-component service registrations remain future capabilities.
