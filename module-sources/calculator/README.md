# Rustite Calculator module source

A small offline Android calculator used to exercise the Rustite third-party module pipeline.

- Package: dev.rustite.modules.calculator
- Minimum Android API: 26
- Module version: supplied to the build workflow
- No network permission, account access, storage access, or analytics SDKs.
- Arithmetic supports parentheses, decimal values, unary signs, percentage, and operator precedence.

The build workflow signs the APK with a dedicated module certificate, writes the release artifact and manifest into modules/dev.rustite.calculator/, then starts the Marketplace metadata-signing workflow.

Set the repository Actions secret RUSTITE_CALCULATOR_SIGNING_JSON to the complete single-line JSON content of the maintainer-provided signing secret file. Do not commit the file or the keystore.
