# Contributing a module

## 1. Choose the module type

Rustite Marketplace follows an **HTML-first rule**.

A new module must be an HTML bundle (HTML, CSS, and JavaScript) hosted and executed inside Rustite's browser when all of the following are true:

- Its complete packaged release is smaller than 3 MB (3,000,000 bytes).
- It has lightweight CPU, memory, and background-work requirements.
- Its functionality can be implemented safely within the browser runtime.
- It does not require privileged Android APIs, persistent native background services, or other capabilities unavailable to browser modules.

Use an HTML module even if an APK would also work. Examples include calculators, unit converters, note tools, simple games, text utilities, dashboards, and lightweight productivity tools.

An Android APK is permitted when the module genuinely needs native Android capabilities, sustained background execution, hardware integration unavailable to the browser runtime, or substantial processing/resources that make browser execution unsuitable. The 3 MB threshold is a default decision rule, not a loophole: a small module that needs native capabilities may still be an APK, and a large but lightweight web experience should be reviewed rather than automatically treated as native.

For HTML modules, submit a self-contained HTML bundle with a clear entry point. Keep dependencies bundled or use only explicitly approved remote resources. Declare required capabilities and network use. Modules must not attempt to escape the browser sandbox or access Rustite's private app data.

**Current schema and runtime limitation:** Rustite's Marketplace UI can recognize `web_component` metadata, but this repository's current `module.schema.json` and `tools/validate_modules.py` accept only `android_app` manifests, and the in-app restricted HTML runtime is not enabled. An HTML submission therefore cannot currently pass repository CI or be published as a launchable Marketplace module. The HTML-first policy is the intended future rule; it becomes enforceable only when the schema, validator, signed-bundle pipeline, and Rustite runtime are released together. Do not submit an APK as a workaround for a lightweight HTML module. Keep it in development until HTML submissions are explicitly enabled. The existing Calculator APK is a grandfathered legacy proof-of-concept.

## 2. Add a module folder

Use:

```
modules/<publisher>.<module-name>/
  manifest.json
  releases/
    <version>/
      <artifact-file>
```

For current submissions, the manifest must follow [module.schema.json](module.schema.json), which currently defines Android APK modules only. Required metadata includes:
- schema version, ID, name, semantic version and description
- component type and publisher display name
- minimum Rustite version code and Android API
- artifact relative path, exact byte size and SHA-256
- canonical HTTPS artifact URL under this repository's `raw.githubusercontent.com/.../modules/<module-id>/releases/<version>/` path
- For Android apps only: Android package name, version code and signing-certificate SHA-256
- A future HTML manifest schema will define a local HTML entry point inside the verified bundle; this field is not accepted by the current validator

The artifact path must remain inside your module's own `releases/` directory. The current release limit is 90 MB. HTML-first eligibility is assessed using the complete packaged artifact size.

## 3. Android signing policy

All Android Marketplace modules are signed by one Rustite-controlled Android signing identity. This avoids creating a GitHub secret for every module and keeps the private key away from contributors.

- Developers must never request, receive, or upload the central signing key.
- Do not add a `signature` field. Trusted Ed25519 manifest and index signatures are added by the maintainer workflow after review.
- The central Android signing secret is stored once in repository Actions secrets as `RUSTITE_ANDROID_MODULE_SIGNING_JSON`.
- Only trusted workflows running from the protected `main` branch may access it.
- The Android signing certificate fingerprint in every published manifest must match the central Rustite certificate.
- Keep each module's Android package name unique. The package name plus central certificate identifies its installed app/update lineage.

HTML modules do not receive an Android APK signature. Their bundle hash is covered by the signed manifest and signed Marketplace index, and Rustite must verify the bundle before opening it in its restricted browser runtime.

## 4. Open a pull request

Your PR should add or update only your module's folder and its source/build materials. Do not edit `index.json`, signing tools, workflows, schemas, or another publisher's module.

Automated checks validate the manifest, paths, artifact existence, exact size and SHA-256. Maintainers review source, permissions/capabilities, package identity where applicable, and build provenance before publishing.

After approval, a trusted workflow signs the manifest and rebuilds the signed index. Rustite discovers the module on the next Marketplace refresh.

## 5. Publish updates

Keep the same module ID and component type for updates. Increase the semantic version, add a new version folder, update the manifest, and retain previous release files. Android modules must also keep the same Android package name and central signing identity and increase the Android version code.

## Safety

Modules are third-party software. A valid signature establishes approved provenance and file integrity, not that a module is harmless. HTML modules must run in Rustite's restricted browser context, with no access to app-private files or native bridges unless a narrowly scoped capability is explicitly reviewed and granted. Review requested permissions, capabilities, network access, and publisher information before installing.
