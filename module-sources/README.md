# Rustite component source workspace

## HTML extensions

- **Markdown Desk**: live Markdown preview and Markdown export.
- **JSON Workshop**: JSON validation, formatting, minification, and copy.
- **UnitLab**: offline length, mass, and temperature conversion.
- **Color Studio**: HEX color editing, palette generation, and CSS variable copy.
- **Focus Deck**: focus timer and local task pad.

Each is a self-contained `index.html` with no remote dependencies. Pages call `window.Rustite.request(...)` only when Rustite injects its verified extension bridge. They do not create their own localhost connections or fall back to an unauthenticated endpoint.

## Android companion apps

Five native companion source projects are in [companions](companions/README.md): Device Observatory, QR Studio, File Pilot, Voice Notes, and Network Observatory.

## Publishing status

These are functional source projects, not yet Marketplace-installable packages. Rustite's restricted HTML runtime, verified bundle pipeline, Android IPC identity verification, and user approval flow must be completed before publication. The components should not be advertised as Local API-connected until those pieces ship.
