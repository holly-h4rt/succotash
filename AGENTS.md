# AGENTS.md

## Project
Succotash is a fork of [Lightning Browser](https://github.com/anthonycr/Lightning-Browser) renamed to `com.succotash.browser`. Single `debug`/`release` build type, no product flavors, `arm64-v8a` only, `minSdk` 24, `targetSdk` 37.

## Build
- JDK 21, Android SDK platform `android-37.2`, build-tools `37.0.0`; set `sdk.dir` in `local.properties` or `ANDROID_HOME`.
- `./gradlew :app:assembleRelease` produces `app/build/outputs/apk/release/app-release.apk`.
- `VERSION_NAME` and `VERSION_CODE` override the defaults (`5.1.0` / `102`).
- Release builds always run R8 (`isMinifyEnabled` / `isShrinkResources` are true).

## Signing
- Local: `SUCCOTASH_KEYSTORE`, `SUCCOTASH_KEYSTORE_PASSWORD`, `SUCCOTASH_KEY_ALIAS`, `SUCCOTASH_KEY_PASSWORD`; falls back to the debug key when unset.
- CI: the release workflow needs `SUCCOTASH_KEYSTORE_BASE64` plus the three companion secrets and fails without them, so it never publishes a debug-signed APK.

## Checks
- `python3 scripts/verify_apk.py <apk>` validates alias targets, `android:exported`, legacy `acr.browser.lightning` components, arm64-only ABIs, version overrides, signature, and zip alignment.
- `./gradlew :app:lintRelease` and `./gradlew :app:testDebugUnitTest` run in the Build workflow.

## Releases
- Push a `vMAJOR.MINOR.PATCH` tag. `.github/workflows/release.yml` computes `VERSION_CODE = major*10000 + minor*100 + patch`, builds, verifies, writes `SHA256SUMS`, and publishes.
- Manual fallback: build, sign with `apksigner` (v1+v2+v3), then `gh release upload <tag> <files> --clobber`.

## Gotchas
- An `activity-alias` `targetActivity` must name a declared `<activity>`; otherwise Android 15 rejects the APK with `INSTALL_PARSE_FAILED_MANIFEST_MALFORMED`.
- Keep the alias `android:enabled` flags in the manifest in sync with `BrowserIconSelector`.
- Backups are limited to bookmarks and settings via `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml`.
- Mockingbird must stay at 3.6.0 or newer for Kotlin 2.5 compatibility; older versions break unit test compilation.
- Dependabot needs the repository dependency graph enabled (Settings -> Code security); it is currently off, so the Dependabot config is inert until it is turned on.
