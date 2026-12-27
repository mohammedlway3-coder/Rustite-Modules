# Rustite Modules

The community module repository for the [Rustite browser](https://github.com/mohammedlway3-coder/Rustite).

Third-party developers contribute modules by opening pull requests here. After review and merge, Rustite discovers them when the Marketplace is refreshed and downloads only the selected module's release files from this repository.

## Layout

```
index.json
modules/<publisher>.<module-id>/
  manifest.json
  releases/<version>/<artifact>
```

The index is generated and signed by the repository maintainer workflow. Contributors submit only their module folder, not the index or signing material.

## Publishing

Read [CONTRIBUTING.md](CONTRIBUTING.md). Every module needs a unique stable ID, valid manifest, versioned release artifact, exact size and SHA-256, compatibility declarations, and publisher identity.

Pull requests are validated automatically. Maintainers review submissions and the protected signing workflow adds trusted signatures after merge.

## Security

- Never submit private keys, passwords, access tokens, or personal data.
- Do not add unrelated application source code or modify another publisher's module.
- Rustite verifies signed metadata and artifact hashes before handing an APK to Android's installer.
- A valid signature proves approved provenance and integrity, not that software is harmless. Review permissions and publisher details before installing.

The initial index is empty. Android companion-app modules are the first supported artifact type.

The repository-level GPL-3.0 license covers the repository's own infrastructure and documentation where applicable. Each submitted module must declare its own license in its manifest; publishers are responsible for having the rights to distribute that module.
