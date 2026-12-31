# Release signing

Official builds use GitHub Actions repository secrets. Do not commit the keystore or its passwords.

Configure the following secrets:

- `RELEASE_KEYSTORE_BASE64`: base64-encoded original release keystore.
- `RELEASE_STORE_PASSWORD`: original store password.
- `RELEASE_KEY_PASSWORD`: original key password.

The CI signing preparation step verifies that the keystore matches the original store and validates its alias before building.
Release builds use the existing application ID and signing certificate. Local builds without signing environment variables and untrusted PR builds use debug signing.

For a local signed build, set `RELEASE_KEYSTORE_PATH`, `RELEASE_STORE_PASSWORD` and `RELEASE_KEY_PASSWORD` in your shell without committing them, then run `./gradlew assembleDefaultRelease --no-configuration-cache`.
