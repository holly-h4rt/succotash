# Succotash [![Build](https://github.com/holly-h4rt/succotash/actions/workflows/action.yml/badge.svg)](https://github.com/holly-h4rt/succotash/actions/workflows/action.yml)

Based on [Lightning Browser](https://github.com/anthonycr/Lightning-Browser) by Anthony Restaino.

### Speed, Simplicity, Security
![](launcher_icon_small.png)

### Features
* Bookmarks

* History

* Multiple search engines (Google, Bing, Yahoo, StartPage, DuckDuckGo, etc.)

* Incognito mode

* Unique utilization of navigation drawer or bottom drawer for tabs

* Customizable search suggestions

### Supported architecture
* `arm64-v8a` (64-bit ARM) only

### Backups
Android cloud backup and device-to-device transfer include only bookmarks (`databases/bookmarkManager`) and app settings (`files/datastore/settings.preferences_pb`). Cookies, history, downloads, and WebView data are excluded by `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml`.

### Building
JDK 21 and an Android SDK with platform `android-37.2` and build-tools `37.0.0` are required.

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleRelease
```

The APK is written to `app/build/outputs/apk/release/app-release.apk`. `VERSION_NAME` and `VERSION_CODE` override the defaults (`5.1.0` / `102`). Run `python3 scripts/verify_apk.py app/build/outputs/apk/release/app-release.apk` afterwards.

### Signing
Release APKs are signed with the keystore from `SUCCOTASH_KEYSTORE`, `SUCCOTASH_KEYSTORE_PASSWORD`, `SUCCOTASH_KEY_ALIAS`, and `SUCCOTASH_KEY_PASSWORD` when those are set. Without them, they fall back to the debug key so local builds can still be installed. Add `SUCCOTASH_KEYSTORE_BASE64` (the keystore encoded with `base64 -w0`) and the same three companion secrets to the repository so CI signs with a stable key.

### Releases
Push a tag such as `v5.1.1`, or run the Release workflow manually with a tag, to publish a release. The workflow takes `VERSION_NAME` from the tag and `VERSION_CODE` from the workflow run number, builds the app, runs `scripts/verify_apk.py`, and attaches `succotash-<version>-arm64.apk` and `SHA256SUMS` to the GitHub release.

`scripts/verify_apk.py` fails the build when an `activity-alias` targets an activity that is not declared, when a component with an intent filter lacks `android:exported`, when a component still uses the `acr.browser.lightning` package, when the APK contains ABIs other than `arm64-v8a`, or when the signature or zip alignment is invalid.

### Permissions

#### Automatically granted
* `INTERNET`: necessary to access the internet.
* `ACCESS_NETWORK_STATE`: used by the browser to stop loading resources when network access is lost.
* `INSTALL_SHORTCUT`: used to add shortcuts with the "Add to home screen" option.
* `POST_NOTIFICATIONS`: used to display notifications.

#### Requested only when needed
* `WRITE_EXTERNAL_STORAGE`: needed to download files and export bookmarks.
* `READ_EXTERNAL_STORAGE`: needed to download files and import bookmarks.
* `ACCESS_FINE_LOCATION`: needed for sites like Google Maps, requires "Location access" option to be enabled (default disabled).
* `RECORD_AUDIO`: needed to support WebRTC, requires "WebRTC Support" option to be enabled (default disabled).
* `CAMERA`: needed to support WebRTC, requires "WebRTC Support" option to be enabled (default disabled).
* `MODIFY_AUDIO_SETTINGS`: needed to support WebRTC, requires "WebRTC Support" option to be enabled (default disabled).

### Contributing
* Contributions are always welcome
* Make pull requests into the `main` branch.

### License
```
Copyright 2014 Anthony Restaino

Succotash

   This Source Code Form is subject to the terms of the 
   Mozilla Public License, v. 2.0. If a copy of the MPL 
   was not distributed with this file, You can obtain one at 
   
   http://mozilla.org/MPL/2.0/
```
