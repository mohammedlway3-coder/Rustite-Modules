# Rustite Modules

The community module repository for the [Rustite browser](https://github.com/mohammedlway3-coder/Rustite).

Third-party developers contribute modules by opening pull requests here. After review and merge, Rustite discovers them when the Marketplace is refreshed and downloads only the selected module's release files from this repository.

## HTML-first policy (rollout pending)

Small, lightweight modules are intended to run as HTML, CSS, and JavaScript inside Rustite rather than being shipped as separate Android apps.

The intended rule is to use HTML for modules under **3 MB (3,000,000 bytes)** that have lightweight processing and memory needs and can operate safely in the browser sandbox without privileged Android APIs or native background services. Android APKs are reserved for genuine native requirements or workloads unsuitable for the browser runtime.

**Current submission limitation:** the published `module.schema.json` and `tools/validate_modules.py` currently accept only `android_app` manifests. Rustite's restricted HTML runtime is also not enabled. HTML modules therefore cannot currently pass repository validation or be published as launchable Marketplace modules. The HTML-first rule becomes enforceable when the matching schema, validator, and runtime are released together. Do not submit an APK as a workaround for a lightweight HTML module; keep it in development until that support lands.

The existing Calculator APK is a grandfathered proof-of-concept. See [CONTRIBUTING.md](CONTRIBUTING.md) for the current submission contract.

## Layout

```
index.json
modules/<publisher>.<module-id>/
  manifest.json
  releases/<version>/<artifact>
```

The index is generated and signed by the repository maintainer workflow. Contributors submit their module folder, not the index or signing material.

## Publishing

Read [CONTRIBUTING.md](CONTRIBUTING.md). Every module needs a unique stable ID, valid manifest, versioned release artifact, canonical raw-content download URL, exact size and SHA-256, compatibility declarations, and publisher identity.

Pull requests are validated automatically. Maintainers review submissions and the protected signing workflow adds trusted signatures after merge.

## Security

- Never submit private keys, passwords, access tokens, or personal data.
- Do not add unrelated application source code or modify another publisher's module.
- Rustite currently verifies signed metadata and artifact hashes before handing Android APK modules to Android's installer. HTML bundle execution is not enabled yet.
- A valid signature proves approved provenance and integrity, not that software is harmless. Review permissions and publisher details before installing.

The repository-level GPL-3.0 license covers the repository's own infrastructure and documentation where applicable. Each submitted module must declare its own license in its manifest; publishers are responsible for having the rights to distribute that module.

## Module submission validation

Module manifests are checked by `tools/validate_modules.py` before publication. Validation rejects symlinks, unexpected schema fields, non-integer numeric values, duplicate Android package names, non-canonical artifact paths or URLs, artifact checksum mismatches, and malformed Ed25519 signature metadata. Run the regression suite with `python tools/test_validate_modules.py` before submitting changes.
