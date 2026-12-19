# PLAYZEN

<p align="center"><strong>An open-source media streaming app for Android.</strong></p>

<p align="center">
  <a href="https://github.com/Joe-cell-ai/PLAYZEN/actions/workflows/android-build.yml"><img src="https://github.com/Joe-cell-ai/PLAYZEN/actions/workflows/android-build.yml/badge.svg?branch=main" alt="Android build status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg" alt="License GPL-3.0-or-later"></a>
</p>

> [!warning]
> PLAYZEN is an independent community project derived from NewPipe. It is not an official NewPipe release and is not affiliated with NewPipe e.V. Streaming services can change their websites and APIs at any time. Use the app in accordance with the terms and laws that apply to you.

## Installation

Install production builds only from the [PLAYZEN GitHub Releases](https://github.com/Joe-cell-ai/PLAYZEN/releases) page or a future trusted distribution listing linked from this README. Debug APKs from GitHub Actions are development builds and are not production releases.

PLAYZEN uses the Android application ID `com.joecellai.playzen`. Android treats it as a separate app from NewPipe (`org.schabi.newpipe`) and from older PLAYZEN builds that used NewPipe's ID. Android does not automatically transfer app data between those installations. Before uninstalling an older build, export your subscriptions, playlists, settings, and other data using the app's available export functions and keep the export file somewhere safe.

The floating Popup Player uses Android's special **Display over other apps** permission. Android controls this permission and may require additional user action depending on how the app was installed. PLAYZEN does not bypass or suppress Android's security checks. The in-app mini-player does not require overlay permission.

## Features

- Discover and search supported video and audio content.
- Browse channels, playlists, and albums where supported by the service.
- Stream video with available resolution and subtitle options.
- Background audio playback and floating-player support.
- Channel subscriptions, groups, and feed updates.
- Watch history, playback resume, bookmarks, and local playlists.
- Download supported media and subtitles.
- Import and export supported app data.

Feature availability depends on the service and the current extractor version.

## Supported services

PLAYZEN inherits extraction support from NewPipe and its extractor libraries. Supported services can change; check the app and release notes for current behavior.

## Building from source

Requirements: JDK 21, Android SDK, and the Android SDK platform/build tools required by the project.

```bash
git clone https://github.com/Joe-cell-ai/PLAYZEN.git
cd PLAYZEN
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is a development build. Do not distribute it as a production release.

## Production releases and signing

Production releases are created by pushing a version tag such as `v0.29.4`. The GitHub Actions release workflow builds and signs the APK using repository Actions secrets. Configure these secrets before creating a release tag:

- `PLAYZEN_KEYSTORE_BASE64`: base64-encoded release keystore.
- `PLAYZEN_STORE_PASSWORD`: keystore password.
- `PLAYZEN_KEY_ALIAS`: signing key alias.
- `PLAYZEN_KEY_PASSWORD`: signing key password.

Keep the keystore and passwords private and backed up securely. Never commit them to the repository. The signing key must remain stable for all future updates distributed through the same channel; losing or changing it prevents normal in-place upgrades.

The release workflow fails rather than publishing an unsigned APK if signing secrets are missing. See [release signing and distribution](distribution/RELEASES.md) for the exact setup and F-Droid preparation notes.

## Screenshots

Current repository screenshots may include upstream NewPipe reference images. They are not presented as verified captures of the current PLAYZEN interface. Replace them with genuine PLAYZEN screenshots before submitting a store listing.

## Privacy

Network requests depend on the service being accessed and the features used. Review app permissions and the privacy information of the services you access. Do not assume that third-party services receive no request metadata.

## License and attribution

PLAYZEN is derived from the [NewPipe open-source project](https://github.com/TeamNewPipe/NewPipe) and includes third-party components. Preserve original copyright notices, SPDX headers, license files, and required attributions. The project is licensed under GPL-3.0-or-later where applicable; individual dependencies may have their own licenses. See [LICENSE](LICENSE).

PLAYZEN is an independent project. NewPipe and the NewPipe name belong to their respective rights holders.
