# Contributing a module

## 1. Choose the module type

Rustite Marketplace currently accepts Android APK modules. Each module must have a unique lowercase stable ID, such as `example.reader-tools`.

For Android apps, submit the module's source project and build instructions for maintainer review. Approved APKs are built and signed by Rustite's central release workflow.

## 2. Add a module folder

Use:

```
modules/<publisher>.<module-name>/
  manifest.json
  releases/
    <version>/
      <artifact-file>
```

The manifest must follow [module.schema.json](module.schema.json). Required metadata includes:
- schema version, ID, name, semantic version and description
- component type and publisher display name
- minimum Rustite version code and Android API
- artifact relative path, exact byte size and SHA-256
- Android package name, version code and signing-certificate SHA-256

The artifact path must remain inside your module's own `releases/` directory. The current release limit is 90 MB.

## 3. Android signing policy

All Android Marketplace modules are signed by one Rustite-controlled Android signing identity. This avoids creating a GitHub secret for every module and keeps the private key away from contributors.

- Developers must never request, receive, or upload the central signing key.
- Do not add a `signature` field. Trusted Ed25519 manifest and index signatures are added by the maintainer workflow after review.
- The central Android signing secret is stored once in repository Actions secrets as `RUSTITE_ANDROID_MODULE_SIGNING_JSON`.
- Only trusted workflows running from the protected `main` branch may access it.
- The Android signing certificate fingerprint in every published manifest must match the central Rustite certificate.
- Keep each module's Android package name unique. The package name plus central certificate identifies its installed app/update lineage.

## 4. Open a pull request

Your PR should add or update only your module's folder and its source/build materials. Do not edit `index.json`, signing tools, workflows, schemas, or another publisher's module.

Automated checks validate the manifest, paths, artifact existence, exact size and SHA-256. Maintainers review source, permissions, package identity, and build provenance before publishing.

After approval, a trusted build workflow creates the APK using the central signing identity. The signed artifact is reviewed and merged, then the Marketplace workflow signs the manifest and rebuilds the signed index. Rustite discovers the module on the next Marketplace refresh.

## 5. Publish updates

Use the same Android package name and central signing identity for every update to a module. Increase the Android version code and semantic version, add a new version folder, update the manifest, and retain previous release files.

## Safety

Modules are third-party software. A valid signature establishes approved provenance and file integrity, not that an app is harmless. Review requested permissions and publisher information before installing.
