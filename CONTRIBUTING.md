# Contributing a module

## 1. Create your module folder

Use:

```
modules/<publisher>.<module-name>/
  manifest.json
  releases/
    <version>/
      <artifact-file>
```

Use a unique lowercase stable ID such as `example.reader-tools`. The folder name and manifest ID must match.

## 2. Add a manifest

Follow [module.schema.json](module.schema.json). Required metadata includes:
- schema version, ID, name, semantic version and description
- component type and publisher display name
- minimum Rustite version code and Android API
- artifact relative path, exact byte size and SHA-256
- Android package name, version code and signing-certificate SHA-256

The artifact path must remain inside your module's own `releases/` directory. The current release limit is 90 MB.

Do not add a `signature` field. Trusted signatures are added by the maintainer workflow after review. Never request or include the Marketplace private key.

## 3. Open a pull request

Your PR should add or update only your module's folder. Do not edit `index.json`, signing tools, workflows, schemas, or another publisher's module.

Automated checks validate the manifest, paths, artifact existence, exact size and SHA-256. Maintainers review the PR before merging.

After merge, the signing workflow signs the manifest and rebuilds the signed index. Rustite discovers the module on the next Marketplace refresh.

## 4. Publish updates

Add a new version folder, update the manifest to point to it, and retain previous release files. Keep the Android package name and signing certificate stable across updates.

## Safety

Modules are third-party software. A valid signature establishes approved provenance and file integrity, not that an app is harmless. Review requested permissions and publisher information before installing.
