# Rustite Calculator module source

A small offline Android calculator used to exercise the Rustite third-party module pipeline.

- Package: dev.rustite.modules.calculator
- Minimum Android API: 26
- Module version: supplied to the build workflow
- No network permission, account access, storage access, or analytics SDKs.
- Arithmetic supports parentheses, decimal values, unary signs, percentage, and operator precedence.

The build workflow signs the APK with the shared Rustite Android module signing identity, writes the versioned release artifact and manifest into modules/dev.rustite.calculator/, then starts the Marketplace metadata-signing workflow.

The build workflow reads the repository Actions secret `RUSTITE_ANDROID_MODULE_SIGNING_JSON`. Contributors must not request, receive, or commit the signing JSON or keystore. The Ed25519 metadata-signing key is separate and remains maintainer-controlled.
