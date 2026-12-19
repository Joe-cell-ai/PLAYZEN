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

### Playback and media management

- Discover and search video and audio content through the configured streaming service.
- Browse channels, playlists, albums, and service-provided discovery feeds where available.
- Stream video with the resolutions, audio tracks, subtitles, and playback controls exposed by the selected service.
- Continue audio playback in the background using the shared NewPipe-derived player service.
- Use the floating Popup Player when Android's overlay permission is granted.
- Download supported media and subtitles through the integrated NewPipe download manager.
- Manage subscriptions, feed groups, bookmarks, watch history, and local playlists.
- Import and export supported databases, settings, and subscription data using the app's backup tools.

### PLAYZEN-specific behavior

- **Home discovery ranking:** PLAYZEN's Home feed reorders the service-provided discovery results using local subscription affinity, enabled watch history, and enabled search history. This changes ranking only; the streaming service still supplies the available videos. Personalization signals are processed locally and are not uploaded by this ranking code.
- **Feed-group tab labels:** each configured feed-group tab displays its own group name.
- **PLAYZEN identity:** the app uses its own user-facing name, application ID, and release configuration while retaining required NewPipe and third-party attributions.

### Inherited functionality and service limitations

PLAYZEN is derived from NewPipe. Core extraction, playback, downloads, backup/restore, subscriptions, and feed notification mechanisms reuse upstream NewPipe components and third-party libraries. These are integrated application features, not claims that PLAYZEN independently reimplemented those subsystems.

Service compatibility is determined by the current NewPipe Extractor implementation and each service's changing website/API behavior. A service may expose only some content types or channel tabs. A channel Home tab is not guaranteed when the service/extractor does not provide a corresponding tab. Background feed notifications also depend on Android WorkManager scheduling, network constraints, user settings, and system notification permissions; Android may defer periodic work.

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

The screenshots currently in the repository are upstream NewPipe reference images, not verified PLAYZEN captures. They are retained as implementation references only. Replace this section with genuine captures from a PLAYZEN build running on a physical device before publishing a store listing or presenting the images as PLAYZEN's interface.

## Privacy

Network requests depend on the service being accessed and the features used. Review app permissions and the privacy information of the services you access. Do not assume that third-party services receive no request metadata.

## License and attribution

PLAYZEN is derived from the [NewPipe open-source project](https://github.com/TeamNewPipe/NewPipe) and includes third-party components. Preserve original copyright notices, SPDX headers, license files, and required attributions. The project is licensed under GPL-3.0-or-later where applicable; individual dependencies may have their own licenses. See [LICENSE](LICENSE).

PLAYZEN is an independent project. NewPipe and the NewPipe name belong to their respective rights holders.
