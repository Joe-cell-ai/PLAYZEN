# PLAYZEN

<p align="center"><strong>An open-source media streaming app for Android.</strong></p>

<p align="center">
  <a href="https://github.com/Joe-cell-ai/YouTube/actions/workflows/android-build.yml"><img src="https://github.com/Joe-cell-ai/YouTube/actions/workflows/android-build.yml/badge.svg?branch=main" alt="Android build status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg" alt="License GPL-3.0-or-later"></a>
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> •
  <a href="#supported-services">Supported services</a> •
  <a href="#features">Features</a> •
  <a href="#installation">Installation</a> •
  <a href="#build-from-source">Build from source</a> •
  <a href="#updating-from-upstream-newpipe">Upstream source updates</a> •
  <a href="#moving-your-newpipe-data-to-playzen">Move your NewPipe data</a> •
  <a href="#contributing">Contributing</a> •
  <a href="#license-and-attribution">License</a>
</p>

> [!warning]
> PLAYZEN is an independent community project derived from the NewPipe codebase. It is not an official NewPipe release and is not affiliated with NewPipe e.V. Streaming services can change their websites and APIs at any time, so playback or extraction may temporarily stop working. Use the app in accordance with the terms and laws that apply to you.

## Screenshots

The screenshot files currently present in this repository were inherited from the upstream NewPipe project. They are shown here as **upstream reference screenshots**, not as a claim that they depict the current PLAYZEN interface. Replace this gallery with fresh PLAYZEN device captures before publishing a PLAYZEN release.

<p align="center">
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/00.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/00.png" alt="Upstream NewPipe reference screenshot 00" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.png" alt="Upstream NewPipe reference screenshot 01" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.png" alt="Upstream NewPipe reference screenshot 02" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03.png" alt="Upstream NewPipe reference screenshot 03" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/04.png" alt="Upstream NewPipe reference screenshot 04" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/05.png" alt="Upstream NewPipe reference screenshot 05" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/06.png" alt="Upstream NewPipe reference screenshot 06" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/07.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/07.png" alt="Upstream NewPipe reference screenshot 07" width="160"></a>
  <a href="fastlane/metadata/android/en-US/images/phoneScreenshots/08.png"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/08.png" alt="Upstream NewPipe reference screenshot 08" width="160"></a>
</p>

## Supported services

PLAYZEN inherits service extraction support from the NewPipe project and its extractor libraries. The available services depend on the extractor version bundled by the current build. The upstream project has supported services such as:

- YouTube and YouTube Music
- PeerTube and compatible instances
- Bandcamp
- SoundCloud
- media.ccc.de

This list describes upstream extractor support and is not a guarantee that every service is working in every PLAYZEN release. Check the app and the current release notes for the behavior of the version you are using.

## Features

- Discover and search supported video and audio content.
- Browse channels, playlists, and albums where supported by the service.
- Stream video with available resolution and subtitle options.
- Background audio playback and floating-player support.
- Channel subscriptions, groups, and feed updates.
- Watch history, playback resume, bookmarks, and local playlists.
- Download supported media and subtitles.
- Import and export supported app data.

Features and availability can vary by service and by build.

## Installation

Use a PLAYZEN APK produced by this repository's GitHub Actions workflow or a release published by the PLAYZEN maintainers. Only install APKs from a source you trust.

1. Open the repository's [Actions](https://github.com/Joe-cell-ai/YouTube/actions) page.
2. Select a successful Android build for the commit you want.
3. Download the APK artifact from that run.
4. Install the APK on your Android device. You may need to allow installation from the browser or file manager you used to download it.

A debug APK can also be built locally by following the instructions below. Debug builds are signed with a debug key and should not be assumed to be update-compatible with APKs signed by another key.

## Build from source

### Requirements

- Android Studio with support for the Android Gradle Plugin used by this project.
- JDK 21.
- Android SDK and the platform/build-tools versions requested by the Gradle Android plugin.
- Git.

### Clone the repository

```bash
git clone https://github.com/Joe-cell-ai/YouTube.git
cd YouTube
```

Open the repository root in Android Studio and allow Gradle to sync. Android Studio can install the required Android SDK components when prompted.

### Build and test

On Linux or macOS:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

On Windows:

```bat
gradlew.bat :app:assembleDebug
gradlew.bat :app:testDebugUnitTest
```

The debug APK is normally written to:

```
app/build/outputs/apk/debug/
```

The project uses the Gradle wrapper checked into this repository. Use the wrapper rather than installing an unrelated Gradle version globally.

## Updating from upstream NewPipe

PLAYZEN is maintained as a fork. If you want to bring upstream source-code changes into your local PLAYZEN checkout, configure NewPipe as a second Git remote. This downloads upstream Git history and lets you review changes before integrating them; it does not automatically copy upstream changes into PLAYZEN.

```bash
# Run inside your PLAYZEN checkout.
git remote add upstream https://github.com/TeamNewPipe/NewPipe.git
git fetch upstream
git remote -v
```

Review the upstream branches and commits before selecting changes:

```bash
git log --oneline --decorate HEAD..upstream/dev
git diff --stat HEAD...upstream/dev
```

To integrate a reviewed upstream commit, use its commit hash:

```bash
git cherry-pick <upstream-commit-hash>
```

For a larger upstream update, create a dedicated integration branch and merge the selected upstream branch there first:

```bash
git switch -c integration/upstream-newpipe
git merge upstream/dev
```

Resolve conflicts, run the build and tests, and review the resulting changes before merging that integration branch into PLAYZEN's main branch. Do not force-push over shared history. PLAYZEN contains its own branding and project changes, so do not blindly replace its files with upstream versions.

### Reusing upstream screenshots and other assets

The upstream repository stores its README screenshots under:

```
fastlane/metadata/android/en-US/images/phoneScreenshots/
```

For example, to inspect or retrieve an upstream screenshot from a local upstream checkout:

```bash
git show upstream/dev:fastlane/metadata/android/en-US/images/phoneScreenshots/00.png
```

To copy upstream screenshot files into your local working tree, first check their licensing and provenance, then copy the required files and retain clear attribution. Do not present upstream screenshots as screenshots of PLAYZEN. For PLAYZEN documentation or release listings, capture the current PLAYZEN build on a device and replace the reference images with those captures.

## Moving your NewPipe data to PLAYZEN

If you mean your personal subscriptions, history, bookmarks, and playlists—not the source code—use the app's database backup and restore feature where supported:

1. In NewPipe, open **Settings → Backup and Restore** and export the database.
2. Keep the exported backup file in a safe location.
3. Install PLAYZEN and open its **Settings → Backup and Restore** screen.
4. Use the import option to select the backup file.
5. Reopen the relevant screens and check that your subscriptions, history, and playlists were restored.

**Important compatibility notes:**

- Import and export compatibility depends on the database format and the versions of both apps. A backup from one build may not be compatible with another.
- Keep an untouched copy of the original backup until you have verified the imported data.
- Do not uninstall NewPipe until the backup file is safely exported and verified.
- Android may prevent a direct in-place update when two APKs use different signing keys, even if their application IDs match. In that case, export the backup first, uninstall the old app, install the other APK, and import the backup.
- PLAYZEN retains legacy internal application and database identifiers for compatibility, but that alone does not guarantee that every NewPipe backup can be imported.

## Contributing

Bug reports, fixes, documentation improvements, and tested feature contributions are welcome. Before opening a change, check the existing issues and workflows, keep changes focused, and run the relevant Gradle checks.

When contributing changes derived from upstream projects or third-party libraries, preserve their copyright notices, SPDX headers, license files, and required attribution.

## Privacy

PLAYZEN's network requests depend on the service being accessed and the features you use. Review the app's permissions and the privacy information of the services you access. Do not assume that a third-party streaming service receives no request metadata simply because PLAYZEN does not require you to sign in.

## License and attribution

PLAYZEN is derived from the [NewPipe open-source project](https://github.com/TeamNewPipe/NewPipe) and includes other third-party components. The applicable source files retain their original copyright and SPDX notices. Do not remove or rewrite those notices when modifying the code.

The project is licensed under the GNU General Public License, version 3 or (at your option) any later version, where applicable. See [LICENSE](LICENSE) and individual source-file notices for the license terms. Third-party dependencies may have their own licenses.

PLAYZEN is an independent project. NewPipe and the NewPipe name belong to their respective rights holders; this repository is not the official NewPipe project.
