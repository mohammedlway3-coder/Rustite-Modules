# Rustite component source workspace

This directory contains working source projects for the first Rustite ecosystem component set.

## HTML extensions

- **Markdown Desk**: live Markdown preview and Markdown export.
- **JSON Workshop**: JSON validation, formatting, minification, and copy.
- **UnitLab**: offline length, mass, and temperature conversion.
- **Color Studio**: HEX color editing, palette generation, CSS variable copy.
- **Focus Deck**: focus timer and local task pad.

Each extension is a self-contained `index.html` with no remote dependencies. The pages call `window.Rustite.request(...)` only when Rustite injects its verified extension bridge. They do not create their own localhost connections or fall back to an unauthenticated endpoint.

**Publishing status:** these are functional source previews, not yet Marketplace-installable packages. Rustite's restricted HTML runtime, bundle verification, and HTML manifest/index support must be completed before publication. Do not load these pages as ordinary websites and expect the Rustite bridge to exist.

## Native companion apps

The Android companion app source projects are being added separately. Their Local API integration is gated on Rustite's authenticated Android IPC and user approval flow. A native app must not spoof a component ID or attempt to connect to an undocumented port.
